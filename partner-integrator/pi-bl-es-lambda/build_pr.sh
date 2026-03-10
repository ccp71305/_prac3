#!/usr/bin/env bash

set -e
set -o pipefail

echo "app_dir=$app_dir"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-PIBL_ES_Lambda -Dsonar.projectKey=mercury-services.partner-integrator-pi-bl-es-lambda -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make

