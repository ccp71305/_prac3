#!/usr/bin/env bash
set -e
set -o pipefail

echo -e "RELEASE_NAME=${RELEASE_NAME}; RELEASE=${RELEASE}\napp_dir=$app_dir; app_jar=$app_jar\n${ECR_REPO}"

. git-version.sh ./git.properties

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package sonar:sonar -P jdk11-ext-commons,sonar -Dsonar.projectName=Ocean-Logistics-BookingCargoScreen -Dsonar.projectKey=mercury-services.booking-downstream-processor-booking-cargoscreen -Dsonar.dependencyCheck.htmlReportPath=booking-downstream-processor/booking-cargoscreen/target/dependency-check-report.html -Dsonar.projectVersion=${RELEASE}  -pl ${app_dir} --also-make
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

echo -e "FROM ${ECR_REPO}:$DEPLOY_IMG\n\
ADD ${RELEASE_NAME}.tar.gz /app/\n" > $docker_build/Dockerfile
