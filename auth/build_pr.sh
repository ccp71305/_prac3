#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

$M2_HOME/bin/mvn -q -Dsurefire.printSummary=false -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -P  mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-Auth -Dsonar.projectKey=mercury-services.auth -Dsonar.exclusions=**/db-migration/**,**/libs/** -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make 2>&1
