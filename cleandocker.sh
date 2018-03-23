#!/bin/bash

docker stop network_1
docker stop db
docker rm network_1
docker rm db
docker network rm mercury_net
