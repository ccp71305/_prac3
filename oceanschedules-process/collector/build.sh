#!/usr/bin/env bash
set -e
set -o pipefail

echo -e "RELEASE_NAME=${RELEASE_NAME}; RELEASE=${RELEASE}\napp_dir=$app_dir; app_jar=$app_jar\n${ECR_REPO}"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -P dw-2-jdk11-networks -P !dw-2-jdk11 -P !dw-1.3.9-jdk11-java8 -P !dw-1.3.9-jdk11 -pl ${app_dir} --also-make 2>&1

bld_dir=./build_tmp
mkdir ${bld_dir}


mv ${app_dir}/target/$app_jar ${bld_dir}/${RELEASE_NAME}.jar
sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

for i in int qa cvt prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then
    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf
  fi
  if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-mearsk.yaml ]]; then
    cp ${app_dir}/conf/${i}/externalserviceconfig-mearsk.yaml ${bld_dir}/externalserviceconfig-mearsk.yaml_${i}_conf
  fi
done

cd $bld_dir
chmod a+x run.sh; cat run.sh

docker_build=/build/src/out/docker_build
mkdir $docker_build
tar --owner=root --group=root -czf $docker_build/${RELEASE_NAME}.tar.gz *

echo -e "FROM ${ECR_REPO}:openjre11\n\
ADD ${RELEASE_NAME}.tar.gz /app/\n" > $docker_build/Dockerfile
