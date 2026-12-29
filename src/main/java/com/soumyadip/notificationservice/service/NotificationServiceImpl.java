package com.soumyadip.notificationservice.service;

import com.soumyadip.notificationservice.dto.CreateNotificationRequest;
import com.soumyadip.notificationservice.dto.NotificationEvent;
import com.soumyadip.notificationservice.dto.NotificationResponse;
import com.soumyadip.notificationservice.dto.UnreadCountResponse;
import com.soumyadip.notificationservice.entity.Notification;
import com.soumyadip.notificationservice.entity.ProcessedEvent;
import com.soumyadip.notificationservice.entity.UserNotificationStats;
import com.soumyadip.notificationservice.entity.UserSequence;
import com.soumyadip.notificationservice.enums.NotificationStatus;
import com.soumyadip.notificationservice.exception.InvalidNotificationException;
import com.soumyadip.notificationservice.exception.NotificationNotFoundException;
import com.soumyadip.notificationservice.exception.RetryableNotificationException;
import com.soumyadip.notificationservice.mapper.NotificationMapper;
import com.soumyadip.notificationservice.repository.NotificationRepository;
import com.soumyadip.notificationservice.repository.ProcessedEventRepository;
import com.soumyadip.notificationservice.repository.UserNotificationStatsRepository;
import com.soumyadip.notificationservice.repository.UserSequenceRepository;
import com.zaxxer.hikari.util.FastList;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor

public class NotificationServiceImpl
        implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final UserSequenceRepository userSequenceRepository;

    private final UserNotificationStatsRepository statsRepository;

    private final NotificationMapper notificationMapper;

    private final RedisService redisService;

    @PersistenceContext
    private EntityManager entityManager;

    private final ProcessedEventRepository processedEventRepository;

    @Override
    @Transactional
    public void processNotificationEvent(NotificationEvent event) {

        int inserted = processedEventRepository
                .insertIfAbsent(event.eventId());

        if (inserted == 0) {
            log.info("Skipping duplicate event: {}", event.eventId());
            return;
        }

        // Test 1: Retryable exception
        if ("E_RETRY_001".equals(event.eventId())) {

            log.error("Retryable failure for event {}", event.eventId());

            throw new RetryableNotificationException(
                    "Simulated temporary failure"
            );
        }

        // Test 2: Non-retryable exception
        if ("E_INVALID_001".equals(event.eventId())) {

            log.error("Non-retryable failure for event {}", event.eventId());

            throw new InvalidNotificationException(
                    "Simulated permanent failure"
            );
        }

        CreateNotificationRequest request =
                CreateNotificationRequest.builder()
                        .userId(event.userId())
                        .eventType(event.eventType())
                        .title(event.title())
                        .message(event.message())
                        .build();

        createNotification(request);
    }

    @Override
    public UnreadCountResponse getUnreadCount(
            Long userId) {

//        long unreadCount =
//                notificationRepository
//                        .countByUserIdAndStatus(
//                                userId,
//                                NotificationStatus.UNREAD
//                        );
//        If present in cache return from cache.
        Long cachedCount =
                redisService.getValue(userId);
        if(cachedCount!=null){
            return new UnreadCountResponse(
                    cachedCount
            );
        }
//        Store unread count separately in a table. If redis is absent take from db
        long unreadCount = statsRepository.findById(userId)
                .map(UserNotificationStats::getUnreadCount)
                .orElse(0L);
//        After retrieving from db, store it in cache.
        redisService.saveValue(userId, unreadCount);

        return new UnreadCountResponse(
                unreadCount
        );
    }

    @Transactional
    @Override
    public NotificationResponse createNotification(
            CreateNotificationRequest request) {
        log.info(
                "Creating notification for userId={}",
                request.getUserId()
        );
        long currentSequence = generateSequenceNumber(request.getUserId());
        log.info(
                "Generated sequenceNumber={} for userId={}",
                currentSequence,
                request.getUserId()
        );

        Notification notification =
                Notification.builder()
                        .userId(request.getUserId())
                        .sequenceNumber(currentSequence)
                        .eventType(request.getEventType())
                        .title(request.getTitle())
                        .message(request.getMessage())
                        .status(NotificationStatus.UNREAD)
                        .createdAt(LocalDateTime.now())
                        .build();

//        Notification object is not in persisted context since a new object is created, hence save().
        Notification savedNotification =
                notificationRepository.save(
                        notification
                );


//        If userId is new then make a record and build or else increase.
        UserNotificationStats userNotificationStats = statsRepository.findById(savedNotification.getUserId())
                .orElseGet(()->{
                    UserNotificationStats newuserNotificationStats = UserNotificationStats.builder()
                            .userId(savedNotification.getUserId())
                            .unreadCount(0L).build();
                    return statsRepository.save(newuserNotificationStats);
                });
        userNotificationStats.setUnreadCount(userNotificationStats.getUnreadCount()+1);
        log.info(
                "Notification created successfully. id={}, sequenceNumber={}",
                savedNotification.getId(),
                savedNotification.getSequenceNumber()
        );

//        delete on update for redis
        invalidateUnreadCountCache(savedNotification.getUserId());
        return notificationMapper.toResponse(savedNotification);
    }
    @Override
    public Page<NotificationResponse> getNotifications(
            Long userId,
            NotificationStatus status,
            Pageable pageable) {
        if(status == null){
            return notificationRepository
                    .findByUserId(
                            userId,
                            pageable
                    )
                    .map(
                            notificationMapper::toResponse
                    );
        }
        else{
            return notificationRepository
                    .findByUserIdAndStatus(
                            userId,
                            status,
                            pageable
                    )
                    .map(
                            notificationMapper::toResponse
                    );
        }
    }

//  here transactional is required since we are using dirty checking facility of Hibernate. If we explicitly
//  do notificationRepository.save(notification), then there was no need.
    @Transactional
    @Override
    public void markAsRead(
            Long notificationId){
        log.info(
                "Marking notification as read. notificationId={}",
                notificationId
        );
        Notification notification = notificationRepository
                .findById(notificationId)
//                .orElse(null);
        .orElseThrow(() -> new NotificationNotFoundException(
                notificationId
        ));

//        If the notification is already READ, and user is again trying to read a particular notification,
//        there is no need to update the db neither decrease unread count, because then for multiple reads
//        of a single notification the unread counter will decrease every time.
        if(notification.getStatus().equals(NotificationStatus.READ)){
            return;
        }
//      @Transactional applies dirty checking and hence persisted entity is updated without .save().
        notification.setStatus(NotificationStatus.READ);
//      Decrease unread count by 1.
        statsRepository.decrementUnreadCount(notification.getUserId());
        log.info(
                "Notification marked as read. notificationId={}",
                notificationId
        );
//        delete on update
        invalidateUnreadCountCache(notification.getUserId());
    }

//   Though it is only one bulk update query therefore no two db updates unlike marAsRead(), where findById, and
//   then .save() inside transactional but still @Transactional because bulk update needs this.
    @Transactional
    @Override
    public void markAllAsRead(
            Long userId) {

         int updatedRows = notificationRepository
                .markAllAsRead(
                        userId,
                        NotificationStatus.READ
                );
//       Making unread count reset to 0.
         statsRepository.resetUnreadCount(userId);
         log.info(
                "Marked {} notifications as read for userId={}",
                updatedRows,
                userId
        );
//         delete on update
        invalidateUnreadCountCache(userId);
    }
    Long generateSequenceNumber(Long userId){
        UserSequence userSequence =
                userSequenceRepository
                        .findForUpdate(
                                userId
                        )
                        .orElseGet(()->{
                            UserSequence newUserSequence = UserSequence.builder()
                                    .userId(userId)
                                    .nextSequence(1L)
                                    .build();
                            return userSequenceRepository.save(newUserSequence);
//                            this below return statement is returning a detached object and hence this ambiguity.
//                            return newUserSequence;
                        });

        System.out.println(
                entityManager.contains(userSequence)
        );

        Long currentSequence =
                userSequence.getNextSequence();


//        Due to dirty checking inside @Transactional, and userSequence already in persisted context hence no need of
//        save().
        userSequence.setNextSequence(
                currentSequence + 1
        );
        return currentSequence;
    }

    private void invalidateUnreadCountCache(
            Long userId) {

        redisService.delete(userId);
    }

}
