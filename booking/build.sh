#!/usr/bin/env bash
set -e
set -o pipefail

echo -e "RELEASE_NAME=${RELEASE_NAME}; RELEASE=${RELEASE}\napp_dir=$app_dir; app_jar=$app_jar\n${ECR_REPO}"

. git-version.sh ./git.properties $app_dir

# "maven package booking jar also upload latest booking model jar to S3 repo used in partner integration"
$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -DbookingConfig=conf/int/config.yaml package sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-Booking -Dsonar.projectKey=mercury-services.booking -Dsonar.dependencyCheck.htmlReportPath=booking/target/dependency-check-report.html -Dsonar.projectVersion=${RELEASE} -pl ${app_dir} --also-make
bld_dir=./build_tmp
mkdir ${bld_dir}

mv ${app_dir}/target/$app_jar ${bld_dir}/${RELEASE_NAME}.jar
# Move the Lambda-specific shaded JAR (produced by shade-lambda execution)
#mv ${app_dir}/target/booking-lambdas-1.0.jar ${bld_dir}/${RELEASE_NAME/Booking/Booking-Lambdas}.jar
mv ${app_dir}/target/booking-lambdas-1.0.jar ${bld_dir}/Booking-Lambdas-${RELEASE}.jar
mv ${app_dir}/suppressions.xml ${bld_dir}/suppressions.xml
sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

# move swagger json to out folder
mv ${app_dir}/generated/swagger-ui/booking-2.0.json /build/src/out/booking-2.0.json
mv ${app_dir}/generated/swagger-ui/booking-customer-2.0.json /build/src/out/booking-customer-2.0.json


for i in int qa cvt prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then
    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf
  fi
done

cd $bld_dir
chmod a+x run.sh; cat run.sh

docker_build=/build/src/out/docker_build
mkdir -p $docker_build/app
if [ -z $DEPLOY_USER ]; then
  DEPLOY_USER=eoadmin
fi
mv * $docker_build/app/

if [ -z $DEPLOY_IMG ]; then
  DEPLOY_IMG=e2openjre11
fi

echo -e "FROM ${ECR_REPO}:$DEPLOY_IMG\n\
ADD --chown=$DEPLOY_USER:$DEPLOY_USER app /app/\n" > $docker_build/Dockerfile
