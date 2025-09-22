docker pull mariadb:10.11
docker run -d --name mariadb -p 3306:3306 --env MARIADB_USER=phonebook --env MARIADB_PASSWORD=bookphone --env MARIADB_ROOT_PASSWORD=swe4-2025 mariadb:10.11
# docker rm -f mariadb
# docker exec -it mariadb bash
# mysql -u root --password=swe4-2025
