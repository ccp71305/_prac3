#!/bin/bash

docker network create --driver bridge mercury_net
docker run --network mercury_net --name=db \
-e MYSQL_ROOT_PASSWORD=password \
-e MYSQL_DATABASE=Network \
-e MYSQL_USER=network_user \
-e MYSQL_PASSWORD=network_pwd \
-p3306:3306 -d mysql:5.7
sleep 10
docker build -t network server/
docker run --network mercury_net --name network_1 -p8080:8080 -p8081:8081 -d network 
