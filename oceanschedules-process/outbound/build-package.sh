#!/usr/bin/env bash
set -e
set -o pipefail

# external $RELEASE $M2_HOME

if [[ -z $RELEASE ]]; then
  echo "Please set \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi

app=OS-Outbound-Processor
app_dir=oceanschedules-process/outbound

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make

# maven compile and package
rel_name=${app}-${RELEASE}

bld_dir=/tmp/${app}_tmp
mkdir -p ${bld_dir}

cp ${app_dir}/target/os-outbound-processor-1.0.jar ${bld_dir}/${rel_name}.jar

