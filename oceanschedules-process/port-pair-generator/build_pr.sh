#!/usr/bin/env bash

set -e
set -o pipefail

echo app_dir=${app_dir}

#$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn test -P mercury-commons -pl ${app_dir} --also-make 2>&1

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-OS-PortPairGenerator -Dsonar.projectKey=mercury-services.oceanschedules-portpairgenerator -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make 2>&1