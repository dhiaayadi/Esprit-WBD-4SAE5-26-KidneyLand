-- Extra schemas for KidneyLand (runs only on first MySQL container init).
-- If your volume already existed before this file, run these statements in phpMyAdmin or mysql client.

CREATE DATABASE IF NOT EXISTS collaboration_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS rendezvous_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON `collaboration_db`.* TO 'admin'@'%';
GRANT ALL PRIVILEGES ON `rendezvous_db`.* TO 'admin'@'%';
FLUSH PRIVILEGES;
