CREATE USER IF NOT EXISTS 'nanoguard'@'%' IDENTIFIED BY 'nanoguard';
GRANT ALL PRIVILEGES ON nanoguard.* TO 'nanoguard'@'%';
FLUSH PRIVILEGES;
