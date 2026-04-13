-- Extra schemas for KidneyLand (runs only on first MySQL container init).
-- If your volume already existed before this file, run these statements in phpMyAdmin or mysql client.

CREATE DATABASE IF NOT EXISTS collaboration_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS rendezvous_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS kidney_patient_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS kidney_hospitalization_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS kidney_treatment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON `collaboration_db`.* TO 'admin'@'%';
GRANT ALL PRIVILEGES ON `rendezvous_db`.* TO 'admin'@'%';
GRANT ALL PRIVILEGES ON `kidney_patient_db`.* TO 'admin'@'%';
GRANT ALL PRIVILEGES ON `kidney_hospitalization_db`.* TO 'admin'@'%';
GRANT ALL PRIVILEGES ON `kidney_treatment_db`.* TO 'admin'@'%';

-- Explicit grants for root (used by patient-service, hospitalization-service, treatment-service)
GRANT ALL PRIVILEGES ON `kidney_patient_db`.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON `kidney_hospitalization_db`.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON `kidney_treatment_db`.* TO 'root'@'%';
FLUSH PRIVILEGES;
