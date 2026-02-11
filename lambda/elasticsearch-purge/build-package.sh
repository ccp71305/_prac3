#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

if [[ -z $ReleaseNumber || -z $BuildNumber ]]; then
  echo "Please setEnv ReleaseNumber and BuildNumber"
  exit 1
fi

app=elasticsearch-purge
app_dir=lambda/elasticsearch-purge

src_dir=$(pwd)
rel_name=${app}-${ReleaseNumber}.${BuildNumber}

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn clean compile package sonar:sonar -P mercury-commons, sonar -Dsonar.projectName=Ocean-Logistics-ElasticSearch-Purge -Dsonar.projectKey=mercury-services.lambda-elasticsearch-purge -Dsonar.projectVersion=${RELEASE} -pl ${app_dir} --also-make -Dbuild.number=${rel_name}

cd ${app_dir}/target
echo -e \ "release info: ${rel_name}" > releaseinfo.txt
mv ${app}-1.0-deployment_package.zip /app/${rel_name}.zip
mv ${app_dir}/suppressions.xml /app/suppressions.xml
mv releaseinfo.txt /app/${app}-latest.txt
