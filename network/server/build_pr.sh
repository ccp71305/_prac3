#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

echo "Installing Fonts dependencies"
yum -y install freetype fontconfig dejavu-sans-fonts

$M2_HOME/bin/mvn --version

#$M2_HOME/bin/mvn help:active-profiles clean compile verify  -P mercury-commons -pl ${app_dir} --also-make -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn 2>&1
$M2_HOME/bin/mvn help:active-profiles clean compile verify sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-Network-Services -Dsonar.exclusions=**/db-migration/**,**/libs/** -Dsonar.projectKey=mercury-services.network-server -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn 2>&1

