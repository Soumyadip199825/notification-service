CREATE TABLE user_sequence (

                               user_id BIGINT PRIMARY KEY,

                               next_sequence BIGINT NOT NULL
);
CREATE TABLE notifications (

                               id BIGSERIAL PRIMARY KEY,

                               user_id BIGINT NOT NULL,

                               sequence_number BIGINT NOT NULL,

                               event_type VARCHAR(50) NOT NULL,

                               title VARCHAR(255) NOT NULL,

                               message VARCHAR(500) NOT NULL,

                               status VARCHAR(50) NOT NULL,

                               created_at TIMESTAMP NOT NULL
);
CREATE INDEX idx_user_created
    ON notifications(user_id, created_at);
CREATE INDEX idx_user_status
    ON notifications(user_id, status);