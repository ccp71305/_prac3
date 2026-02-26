#!/usr/bin/env bash

set -e
set -o pipefail

echo "app_dir=$app_dir"

echo "Installing Fonts dependencies"
yum -y install freetype fontconfig dejavu-sans-fonts

#$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn test -P mercury-commons -pl ${app_dir} --also-make

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-Self-Service-Reports -Dsonar.projectKey=mercury-services.selfservicereports -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make

