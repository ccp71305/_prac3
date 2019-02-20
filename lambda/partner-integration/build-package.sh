#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

if [[ -z $ReleaseNumber || -z $BuildNumber ]]; then
  echo "Please set env ReleaseNumber and BuildNumber"
  exit 1
fi

app=partner-integration
app_dir=lambda/partner-integration

src_dir=$(pwd)
rel_name=${app}-${ReleaseNumber}.${BuildNumber}

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn clean compile package -pl ${app_dir} --also-make -Dbuild.number=${rel_name}

# maven compile and package
# jar_s3_key=inttra-deployment/lambda/${app}/${ReleaseNumber}.${BuildNumber}/build/${rel_name}.jar.gz

# copy cfscripts
cp ${app_dir}/cfscripts/PartnerIntegrationStack.json /app/PartnerIntegrationStack.json
cp ${app_dir}/cfscripts/PartnerIntegrationStackNOVPC.json /app/PartnerIntegrationStackNOVPC.json
cp ${app_dir}/cfscripts/deploy_int.sh /app/deploy_int.sh
cp ${app_dir}/cfscripts/deploy_qa.sh /app/deploy_qa.sh
cp ${app_dir}/cfscripts/deploy_stress.sh /app/deploy_stress.sh
cp ${app_dir}/cfscripts/deploy_cvt.sh /app/deploy_cvt.sh
cp ${app_dir}/cfscripts/deploy_prod.sh /app/deploy_prod.sh

# create release jar.gz
cd ${app_dir}/target
echo -e \ "release info: ${rel_name}" > releaseinfo.txt
mv ${app}-1.0.0-deployment_package.zip /app/${rel_name}.zip
mv releaseinfo.txt /app/${app}-latest.txt