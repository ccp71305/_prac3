#!/bin/bash

alias osbuild='mvn package -pl oceanschedules --also-make'
alias netbuild='mvn package -pl server --also-make'
alias oscleanbuild='mvn clean package -pl oceanschedules --also-make'
alias netcleanbuild='mvn clean package -pl server --also-make'
alias osrun='java -jar server/target/network-services-1.0.jar server server/src/conf/local/local.yaml'
alias netrun='java -jar oceanschedules/target/oceanschedules-1.0.jar oceanschedules/src/conf/local/local.yaml'
