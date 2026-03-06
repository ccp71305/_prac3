#!/usr/bin/env bash
set -e
set -o pipefail

# build script for PR test

echo "app_dir=$app_dir"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-Value-Added-Service -Dsonar.projectKey=mercury-services.value-added-service -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make

