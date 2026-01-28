#!/usr/bin/env bash
set -e
set -o pipefail

# external $RELEASE $M2_HOME

if [[ -z $RELEASE ]]; then
  echo "Please set \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi
if [[ -z $app ]]; then
  echo "Please define \$app"
  exit 1;
fi
if [[ -z $app_dir ]]; then
  echo "Please define \$app_dir"
  exit 1;
fi



rel_name=${app}-${RELEASE}

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-PI-Lambda-StreamToSNS -Dsonar.projectKey=mercury-services.partner-integrator-pi-lambda-streamToSns -Dsonar.dependencyCheck.htmlReportPath=partner-integrator/pi-lambda-streamToSns/target/dependency-check-report.html -Dsonar.projectVersion=${RELEASE} -pl ${app_dir} --also-make -Dbuild.number=${rel_name}


#copy cfscripts
echo "create directories"
mkdir -p /app/cfscripts/

cp -r ${app_dir}/cfscripts/* /app/cfscripts/

# create release jar.gz
cd ${app_dir}/target
echo -e \ "release info: ${rel_name}" > releaseinfo.txt
mv ${app}-1.0.0-deployment_package.zip /app/${rel_name}.zip
mv releaseinfo.txt /app/${app}-latest.txt