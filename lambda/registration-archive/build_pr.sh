#!/usr/bin/env bash

set -e
set -o pipefail

echo "app_dir=$app_dir"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-Registration-Archive -Dsonar.projectKey=mercury-services.lambda-registration-archive -Dsonar.qualitygate.wait=true -Dsonar.projectVersion=${RELEASE} -pl ${app_dir} --also-make

