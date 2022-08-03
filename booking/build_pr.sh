#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

$M2_HOME/bin/mvn help:active-profiles -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -DbookingConfig=conf/pullRequest/config.yaml  verify -P dw-2-jdk11-booking -P \!dw-1.3.9-jdk11 -pl ${app_dir} --also-make 2>&1
