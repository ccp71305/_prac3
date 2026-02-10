#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

if [[ -z $ReleaseNumber || -z $BuildNumber ]]; then
  echo "Please set env ReleaseNumber and BuildNumber"
  exit 1
fi

app=auth-tokens-archive
app_dir=lambda/auth-tokens-archive

src_dir=$(pwd)
rel_name=${app}-${ReleaseNumber}.${BuildNumber}

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn clean compile package sonar:sonar -P mercury-commons,sonar -D sonar.projectName=Ocean-Logistics-Auth-Tokens-Archive -D sonar.projectKey=mercury-services.lambda-auth-tokens-archive -D sonar.projectVersion=${RELEASE} -P mercury-commons -pl ${app_dir} --also-make -Dbuild.number=${rel_name}

# maven compile and package
# jar_s3_key=inttra-deployment/lambda/${app}/${ReleaseNumber}.${BuildNumber}/build/${rel_name}.jar.gz

# copy cfscripts
cp ${app_dir}/src/resources/cfscripts/AuthTokenArchiveStack.json /app/AuthTokenArchiveStack.json
cp ${app_dir}/src/resources/cfscripts/deploy_int.sh /app/deploy_int.sh
cp ${app_dir}/src/resources/cfscripts/deploy_qa.sh /app/deploy_qa.sh
cp ${app_dir}/src/resources/cfscripts/deploy_st.sh /app/deploy_st.sh
cp ${app_dir}/src/resources/cfscripts/deploy_test.sh /app/deploy_test.sh
cp ${app_dir}/src/resources/cfscripts/deploy_prod.sh /app/deploy_prod.sh

# create release jar.gz
cd ${app_dir}/target
echo -e \ "release info: ${rel_name}" > releaseinfo.txt
mv ${app}-1.0.0-deployment_package.zip /app/${rel_name}.zip
mv releaseinfo.txt /app/${app}-latest.txt