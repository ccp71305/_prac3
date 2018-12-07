#!/bin/bash

alias osbuild='mvn package -pl oceanschedules --also-make'
alias authbuild='mvn package -pl auth/ --also-make'
alias netbuild='mvn package -pl network/server --also-make'
alias netbuildverify='mvn verify -pl network/server -am'
alias cambuild='mvn package -pl cfast/cam --also-make'
alias bookbuild='mvn package -pl booking --also-make'
alias bookbuildverify='mvn package -pl booking --also-make -DbookingConfig=booking/conf/int/config.yaml'
alias oscleanbuild='mvn clean package -pl oceanschedules --also-make'
alias netcleanbuild='mvn clean package -pl network/server --also-make'
alias camcleanbuild='mvn clean package -pl cfast/cam --also-make'
alias bookcleanbuild='mvn clean package -pl booking --also-make'
alias authrun='java -jar auth/target/auth-1.0.jar  server auth/conf/local.yaml'
alias netrun='java -jar network/server/target/network-services-1.0.jar server network/server/conf/local.yaml'
alias osrun='java -jar oceanschedules/target/ocean-schedules-1.0.jar server oceanschedules/conf/int/config.yaml'
alias camrun='java -jar cam/target/cam-1.0.jar server cam/conf/local.yaml'
alias bookrun='java -jar booking/target/booking-1.0.jar server booking/conf/local.yaml'

