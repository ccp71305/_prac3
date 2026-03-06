#!/usr/bin/env bash

set -e
set -o pipefail

echo "app_dir=$app_dir"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify sonar:sonar -U -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-WatermillPublisherBooking -Dsonar.projectKey=mercury-services.watermill-publisher-watermill-booking -Dsonar.qualitygate.wait=true -pl ${app_dir} --also-make
