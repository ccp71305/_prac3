#!/bin/bash

alias osbuild='mvn package -pl oceanschedules --also-make'
alias netbuild='mvn package -pl network/server --also-make'
alias cambuild='mvn package -pl cam --also-make'
alias oscleanbuild='mvn clean package -pl oceanschedules --also-make'
alias netcleanbuild='mvn clean package -pl network/server --also-make'
alias camcleanbuild='mvn package -pl cam --also-make'
alias netrun='java -jar network/server/target/network-services-1.0.jar server network/server/conf/local.yaml'
alias osrun='java -jar oceanschedules/target/ocean-schedules-1.0.jar server oceanschedules/conf/int/config.yaml'
alias camrun='java -jar cam/target/cam-1.0.jar server cam/conf/local.yaml'

