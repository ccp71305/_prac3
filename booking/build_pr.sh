#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

$M2_HOME/bin/mvn help:active-profiles -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -DbookingConfig=conf/pullRequest/config.yaml  verify sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-Booking -Dsonar.projectKey=mercury-services.booking -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make 2>&1
