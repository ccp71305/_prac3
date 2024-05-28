#!/usr/bin/env bash
set -e
set -o pipefail

tar -czf ./out/cfscripts.tar.gz -C ${app_dir}/cfscripts .
$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -P mercury-commons -pl ${app_dir} --also-make
ls ${app_dir}/target/
mv ${app_dir}/target/visibility-outbound-poller-1.0-deployment_package.zip ./out/${RELEASE_NAME}.zip

