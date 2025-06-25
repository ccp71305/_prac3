#!/usr/bin/env bash
set -e
set -o pipefail

tar -czf ./out/cfscripts.tar.gz -C ${app_dir}/cfscripts .
$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-VisibilityOutboundPoller -Dsonar.projectKey=mercury-services.visibility-visibility-outbound-poller -Dsonar.dependencyCheck.htmlReportPath=visibility/visibility-outbound-poller/target/dependency-check-report.html -Dsonar.projectVersion=${projectVersion} -pl ${app_dir} --also-make
ls ${app_dir}/target/
mv ${app_dir}/target/visibility-outbound-poller-1.0-deployment_package.zip ./out/${RELEASE_NAME}.zip
mv ${app_dir}/suppressions.xml ./out/
