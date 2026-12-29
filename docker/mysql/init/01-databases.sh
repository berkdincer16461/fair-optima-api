#!/bin/bash
# Yalnizca bos veri klasorunde, ilk acilista bir kez calisir.
# Her servis kendi kullanicisiyla baglanir ve yalnizca kendi veritabanini gorur.
set -e
mysql --protocol=socket -uroot -p"$MYSQL_ROOT_PASSWORD" <<SQL
CREATE DATABASE fairoptima_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE fairoptima_identity_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'fairoptima_api'@'%' IDENTIFIED BY '$API_DB_PASSWORD';
CREATE USER 'fairoptima_identity'@'%' IDENTIFIED BY '$IDENTITY_DB_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON fairoptima_db.* TO 'fairoptima_api'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON fairoptima_identity_db.* TO 'fairoptima_identity'@'%';
SQL
