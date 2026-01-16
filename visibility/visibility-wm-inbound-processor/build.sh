#!/usr/bin/env bash
set -e
set -o pipefail

echo -e "RELEASE_NAME=${RELEASE_NAME}; RELEASE=${RELEASE}\napp_dir=$app_dir; app_jar=$app_jar\n${ECR_REPO}"

. git-version.sh ./git.properties $app_dir

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-VisibilityWatermillInboundProcessor -Dsonar.projectKey=mercury-services.visibility-visibility-wm-inbound-processor -Dsonar.dependencyCheck.htmlReportPath=visibility/visibility-wm-inbound-processor/target/dependency-check-report.html -Dsonar.projectVersion=${RELEASE} -pl ${app_dir} --also-make
bld_dir=./build_tmp
mkdir -p ${bld_dir}

cp ${app_dir}/target/${app_jar} ${bld_dir}/${RELEASE_NAME}.jar
cp ${app_dir}/suppressions.xml ${bld_dir}/suppressions.xml
confname="shippeo-events-processor"
sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" -e "s/\${confname}/$confname/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

for i in int qa cvt prod
do
  if [[ -f ${app_dir}/conf/${i}/shippeo-events-processor.yaml ]]; then
    cp ${app_dir}/conf/${i}/shippeo-events-processor.yaml ${bld_dir}/shippeo-events-processor.yaml_${i}_conf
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

app2="cargo-visibility-events-processor"

RELEASE_NAME=${RELEASE_NAME/VisibilityWMInboundProcessor/CargoVisibilityEventsProcessor}
echo "#### Build $RELEASE_NAME package ####"

cd /build/src/
mkdir -p ${bld_dir}
cp ${app_dir}/target/${app_jar} ${bld_dir}/${RELEASE_NAME}.jar
cp ${app_dir}/suppressions.xml ${bld_dir}/suppressions.xml
confname="cargo-visibility-events-processor"
sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" -e "s/\${confname}/$confname/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

for i in int qa cvt prod
do
  if [[ -f ${app_dir}/conf/${i}/cargo-visibility-events-processor.yaml ]]; then
    cp ${app_dir}/conf/${i}/cargo-visibility-events-processor.yaml ${bld_dir}/cargo-visibility-events-processor.yaml_${i}_conf
  fi
done

cd $bld_dir
chmod a+x run.sh; cat run.sh

docker_build=/build/src/out/docker_build2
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

app3="cargo-visibility-subscription-processor"

RELEASE_NAME=${RELEASE_NAME/CargoVisibilityEventsProcessor/CargoVisibilitySubscriptionProcessor}
echo "#### Build $RELEASE_NAME package ####"

cd /build/src/
mkdir -p ${bld_dir}
cp ${app_dir}/target/${app_jar} ${bld_dir}/${RELEASE_NAME}.jar
cp ${app_dir}/suppressions.xml ${bld_dir}/suppressions.xml
confname="cargo-visibility-subscription-processor"
sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" -e "s/\${confname}/$confname/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

for i in int qa cvt prod
do
  if [[ -f ${app_dir}/conf/${i}/cargo-visibility-subscription-processor.yaml ]]; then
    cp ${app_dir}/conf/${i}/cargo-visibility-subscription-processor.yaml ${bld_dir}/cargo-visibility-subscription-processor.yaml_${i}_conf
  fi
done

cd $bld_dir
chmod a+x run.sh; cat run.sh

docker_build=/build/src/out/docker_build3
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
