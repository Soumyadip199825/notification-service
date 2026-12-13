package com.soumyadip.notificationservice.repository;

import com.soumyadip.notificationservice.entity.UserNotificationStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.*;

public interface UserNotificationStatsRepository extends JpaRepository<UserNotificationStats, Long>{
    @Modifying
    @Query("""
    UPDATE UserNotificationStats s
    SET s.unreadCount = s.unreadCount + 1
    WHERE s.userId = :userId
    """)
    void incrementUnreadCount(Long userId);

    @Modifying
    @Query("""
    UPDATE UserNotificationStats s
    SET s.unreadCount = s.unreadCount - 1
    WHERE s.userId = :userId
    """)
    void decrementUnreadCount(Long userId);

    @Modifying
    @Query("""
    UPDATE UserNotificationStats s
    SET s.unreadCount = 0
    WHERE s.userId = :userId
    """)
    void resetUnreadCount(Long userId);

}
