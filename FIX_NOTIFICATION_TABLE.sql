-- Run this SQL in your MySQL database to fix the notification table columns
-- This fixes the "Data truncated for column 'type'" error

ALTER TABLE notifications MODIFY COLUMN type VARCHAR(50) NOT NULL DEFAULT 'SYSTEM';
ALTER TABLE notifications MODIFY COLUMN request_status VARCHAR(20);
