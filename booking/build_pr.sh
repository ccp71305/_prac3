#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -DbookingConfig=conf/pullRequest/config.yaml  verify -P dw-1.3.9-jdk11-java8 -P \!dw-1.3.9-jdk11 -pl ${app_dir} --also-make 2>&1
