#!/usr/bin/env bash
set -e
set -o pipefail

# build script for CI to create artifacts deployed in docker container

echo -e "RELEASE_NAME=${RELEASE_NAME}; RELEASE=${RELEASE}\napp_dir=$app_dir; app_jar=$app_jar\n${ECR_REPO}"

. git-version.sh ./git.properties

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make
# add deploy:deploy for jfrog publish - allow failure
$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -Dmaven.test.skip=true -DskipTests package deploy:deploy -pl ${app_dir} --also-make \
 -DbuildName=inttra-mercury-${app_dir} -DbuildNumber=${RELEASE} -DbuildUrl=${buildUrl} -Djfrog_inttra_user=${jfrog_inttra_user} -Djfrog_inttra_pass=${jfrog_inttra_pass} || true

bld_dir=./build_tmp
mkdir -p ${bld_dir}

mv ${app_dir}/target/${app_jar} ${bld_dir}/${RELEASE_NAME}.jar

sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

for i in int qa cvt stress prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then

    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf

  fi
done

cd $bld_dir
chmod a+x run.sh; cat run.sh

docker_build=/build/src/out/docker_build
mkdir $docker_build
tar --owner=root --group=root -czf $docker_build/${RELEASE_NAME}.tar.gz *

echo -e "FROM ${ECR_REPO}:openjre11\n\
ADD ${RELEASE_NAME}.tar.gz /app/\n" > $docker_build/Dockerfile
