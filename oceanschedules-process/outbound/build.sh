#!/usr/bin/env bash
set -e
set -o pipefail

echo RELEASE_NAME=${RELEASE_NAME}
echo "app_dir=$app_dir; app_jar=$app_jar"

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package  -P dw-2-jdk11 -P os-current -P \!current -P \!dw-1.3.9 -P \!dw-1.3.9-jdk11-java8 -P \!dw-1.3.9-jdk11 -pl ${app_dir} --also-make 2>&1
mv ${app_dir}/emr/bootstrap.sh /build/src/out/${RELEASE_NAME}_bootstrap.sh
mv ${app_dir}/target/$app_jar /build/src/out/${RELEASE_NAME}.jar
