#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

echo RELEASE_NAME=${RELEASE_NAME}
echo ${ECR_REPO}
echo "app_dir=$app_dir; app_jar=$app_jar"
echo ${app}

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make -Dbuild.number=\${RELEASE_NAME}

pwd;

ls ${app_dir}/target/;

mv ${app_dir}/target/${app}-1.0.jar ./out/${RELEASE_NAME}.jar


