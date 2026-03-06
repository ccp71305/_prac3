#!/usr/bin/env bash

set -e
set -o pipefail

echo "app_dir=$app_dir"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -P mercury-commons,sonar -D sonar.projectName=Ocean-Logistics-Auth-Tokens-Archive -D sonar.projectKey=mercury-services.lambda-auth-tokens-archive -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make

