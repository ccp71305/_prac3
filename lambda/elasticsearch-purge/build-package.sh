#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

pwd

if [[ -z $ReleaseNumber || -z $BuildNumber ]]; then
  echo "Please setEnv ReleaseNumber and BuildNumber"
  exit 1
fi

app=elasticsearch-purge
app_dir=lambda/elasticsearch-purge

src_dir=$(pwd)
rel_name=${app}-${ReleaseNumber}.${BuildNumber}

$M2_HOME/bin/mvn clean compile package -pl ${app_dir} --also-make -Dbuild.number=${rel_name}


# create release jar.gz
cd ${app_dir}/target
pwd
ls

