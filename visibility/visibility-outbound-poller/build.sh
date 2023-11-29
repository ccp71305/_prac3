#!/usr/bin/env bash
set -e
set -o pipefail

tar -czf ./out/cfscripts.tar.gz -C ${app_dir}/cfscripts .
$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -P dw-2-jdk11-visibility -P !dw-2-jdk11-networks -P !dw-2-jdk11 -P !dw-1.3.9-jdk11 -pl ${app_dir} --also-make
ls ${app_dir}/target/
mv ${app_dir}/target/visibility-outbound-poller-1.0-deployment_package.zip ./out/${RELEASE_NAME}.zip

