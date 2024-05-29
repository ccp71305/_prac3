#!/usr/bin/env bash
set -e
set -o pipefail

echo RELEASE_NAME=${RELEASE_NAME}
echo "app_dir=$app_dir; app_jar=$app_jar"

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -Dsnakeyaml.version=2.0 package sonar:sonar -P dw-2-jdk11,sonar  -P \!current -P \!dw-1.3.9 -P \!dw-1.3.9-jdk11-java8 -P \!dw-1.3.9-jdk11 -Dsonar.projectName=Ocean-Logistics-OS-Outbound -Dsonar.projectKey=mercury-services.oceanschedules-process-outbound -Dsonar.dependencyCheck.htmlReportPath=oceanschedules-process/outbound/target/dependency-check-report.html -Dsonar.projectVersion=${RELEASE} -pl ${app_dir} --also-make 2>&1
bld_dir=./build_tmp
mkdir ${bld_dir}

mv ${app_dir}/target/$app_jar ${bld_dir}/${RELEASE_NAME}.jar
sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

cd $bld_dir
chmod a+x run.sh; cat run.sh

docker_build=/build/src/out/docker_build
mkdir -p $docker_build/app
if [ -z $DEPLOY_USER ]; then
  DEPLOY_USER=eoadmin
fi
mv * $docker_build/app/

if [ -z $DEPLOY_IMG ]; then
  DEPLOY_IMG=e2openjre11
fi

echo -e "FROM ${ECR_REPO}:$DEPLOY_IMG\n\
ADD --chown=$DEPLOY_USER:$DEPLOY_USER app /app/\n" > $docker_build/Dockerfile