CREATE DATABASE IF NOT EXISTS escaque CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS escaque_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'escaque'@'localhost' IDENTIFIED BY 'escaque';
GRANT ALL PRIVILEGES ON escaque.* TO 'escaque'@'localhost';
GRANT ALL PRIVILEGES ON escaque_test.* TO 'escaque'@'localhost';
