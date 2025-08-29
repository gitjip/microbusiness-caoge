CREATE DATABASE micro_business;
CREATE USER 'micro_user'@'localhost' IDENTIFIED BY 'micro_password';
GRANT ALL PRIVILEGES ON micro_business.* TO 'micro_user'@'localhost';
FLUSH PRIVILEGES;