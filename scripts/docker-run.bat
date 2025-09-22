docker pull mariadb:10.11
docker run -d --name mariadb -p 3306:3306 --env MARIADB_USER=sos --env MARIADB_PASSWORD=sos --env MARIADB_ROOT_PASSWORD=sos mariadb:10.11
REM docker rm -f mariadb
REM docker exec -it mariadb bash
REM mysql -u root --password=sos
