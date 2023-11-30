#!/usr/bin/env bash
set -e
set -o pipefail

tar -czf ./out/cfscripts.tar.gz -C ${app_dir}/cfscripts .
$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -P dw-2-jdk11-visibility -P !dw-2-jdk11-networks -P !dw-2-jdk11-auth -P !dw-2-jdk11 -P !dw-1.3.9-jdk11-java8 -P !dw-1.3.9-jdk11 -P !dw-1.3.9 -P !current -pl ${app_dir} --also-make
ls ${app_dir}/target/
mv ${app_dir}/target/visibility-s3-archiver-1.0-deployment_package.zip ./out/${RELEASE_NAME}.zip

