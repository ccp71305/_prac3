
-- add display column to role table.
ALTER TABLE Network.`Role` ADD COLUMN display TINYINT DEFAULT 1;

-- disable the display for NetworkAdmin and Booking Admin
UPDATE Network.`Role` SET display = 0 WHERE `role` = 'NETWORK_ADMIN';
UPDATE Network.`Role` SET display = 0 WHERE `role` = 'BOOKING_ADMIN';
