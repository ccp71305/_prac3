#!/usr/bin/env bash
set -e
set -o pipefail

echo RELEASE_NAME=${RELEASE_NAME}
echo "app_dir=$app_dir; app_jar=$app_jar"
DEPLOY_IMG=e2openjre17
$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify -pl ${app_dir}  -P mercury-commons --also-make

# create release jar.gz
cd ${app_dir}/target
mv ${app_jar} ${RELEASE_NAME}.jar
gzip -c ${RELEASE_NAME}.jar > /build/src/out/${RELEASE_NAME}.jar.gz
