FROM mysql:3.4

ENV MYSQL_ROOT_PASSWORD="password"
ENV MYSQL_DATABASE="accounts"
#dont expose passwords here
ADD db_backup.sql docker-entrypoint-initdb.d/schema.sql
