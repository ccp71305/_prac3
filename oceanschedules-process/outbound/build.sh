#!/usr/bin/env bash
set -e
set -o pipefail

echo RELEASE_NAME=${RELEASE_NAME}
echo "app_dir=$app_dir; app_jar=$app_jar"

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package  -P dw-1.3.9-jdk11-java8 -P os-current -P \!current -P \!os-jdk11 -P \!dw-1.3.9-jdk11 -P \!dw-1.3.9 -pl ${app_dir} --also-make -Dbuild.number=${RELEASE_NAME} 2>&1

mv ${app_dir}/target/$app_jar /build/src/out/${RELEASE_NAME}.jar
