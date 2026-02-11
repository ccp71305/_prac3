#!/usr/bin/env bash
set -e
set -o pipefail

tar -czf ./out/cfscripts.tar.gz -C ${app_dir}/cfscripts .
$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package sonar:sonar -P mercury-commons, sonar -Dsonar.projectName=Ocean-Logistics-OptionalValidation-Archive -Dsonar.projectKey=mercury-services.lambda-optionalvalidation-archive -Dsonar.projectVersion=${RELEASE}  -pl ${app_dir} --also-make
ls ${app_dir}/target/
mv ${app_dir}/target/optionalvalidation-archive-1.0-deployment_package.zip ./out/${RELEASE_NAME}.zip
mv ${app_dir}/suppressions.xml ./out/
