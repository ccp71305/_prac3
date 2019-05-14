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

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make -Dbuild.number=${rel_name}

#copy cfscripts
cp ${app_dir}/cfscripts/statusevents/deploy_int.sh /app/cfscripts/statusevents/deploy_int.sh
cp ${app_dir}/cfscripts/statusevents/deploy_qa.sh /app/cfscripts/statusevents/deploy_qa.sh
cp ${app_dir}/cfscripts/statusevents/deploy_cvt.sh /app/cfscripts/statusevents/deploy_cvt.sh
cp ${app_dir}/cfscripts/statusevents/deploy_prod.sh /app/cfscripts/statusevents/deploy_prod.sh
cp ${app_dir}/cfscripts/statusevents/PartnerIntegrationStack.json /app/cfscripts/statusevents/PartnerIntegrationStack.json

# create release jar.gz
cd ${app_dir}/target
echo -e \ "release info: ${rel_name}" > releaseinfo.txt
mv ${app}-1.0.0-deployment_package.zip /app/${rel_name}.zip
mv releaseinfo.txt /app/${app}-latest.txt