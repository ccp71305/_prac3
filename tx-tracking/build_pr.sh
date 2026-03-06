#!/usr/bin/env bash

set -e
set -o pipefail

echo "app_dir=$app_dir"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-Tx-Tracking -Dsonar.projectKey=mercury-services.tx-tracking -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make

