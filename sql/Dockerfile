FROM mysql:3.4

ENV MYSQL_ROOT_PASSWORD="password"
ENV MYSQL_DATABASE="accounts"
#dont expose passwords here
ADD schema.sql docker-entrypoint-initdb.d/schema.sql
