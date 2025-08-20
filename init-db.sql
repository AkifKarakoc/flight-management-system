-- Create databases for both services
CREATE DATABASE IF NOT EXISTS fms_reference CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS fms_flight CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Grant privileges
GRANT ALL PRIVILEGES ON fms_reference.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON fms_flight.* TO 'root'@'%';

-- Flush privileges
FLUSH PRIVILEGES;