#!/usr/bin/env bash
set -e
set -o pipefail

echo -e "RELEASE_NAME=${RELEASE_NAME}; RELEASE=${RELEASE}\napp_dir=$app_dir; app_jar=$app_jar\n${ECR_REPO}"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package sonar:sonar -P mercury-commons,sonar -Dsonar.projectName=Ocean-Logistics-OS-Collector -Dsonar.projectKey=mercury-services.oceanschedules-process-collector -Dsonar.dependencyCheck.htmlReportPath=oceanschedules-process/collector/target/dependency-check-report.html -Dsonar.projectVersion=${RELEASE} -pl ${app_dir} --also-make 2>&1
bld_dir=./build_tmp
mkdir ${bld_dir}


mv ${app_dir}/target/$app_jar ${bld_dir}/${RELEASE_NAME}.jar
mv ${app_dir}/suppressions.xml ${bld_dir}/suppressions.xml
sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

for i in int qa cvt prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then
    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf
  fi
  if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-maersk.yaml ]]; then
    cp ${app_dir}/conf/${i}/externalserviceconfig-maersk.yaml ${bld_dir}/externalserviceconfig-maersk.yaml_${i}_conf
  fi
  if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-msc.yaml ]]; then
      cp ${app_dir}/conf/${i}/externalserviceconfig-msc.yaml ${bld_dir}/externalserviceconfig-msc.yaml_${i}_conf
  fi
   if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-cma.yaml ]]; then
        cp ${app_dir}/conf/${i}/externalserviceconfig-cma.yaml ${bld_dir}/externalserviceconfig-cma.yaml_${i}_conf
    fi
   if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-zim.yaml ]]; then
        cp ${app_dir}/conf/${i}/externalserviceconfig-zim.yaml ${bld_dir}/externalserviceconfig-zim.yaml_${i}_conf
    fi
    if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-marfret.yaml ]]; then
        cp ${app_dir}/conf/${i}/externalserviceconfig-marfret.yaml ${bld_dir}/externalserviceconfig-marfret.yaml_${i}_conf
    fi
    if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-swire.yaml ]]; then
        cp ${app_dir}/conf/${i}/externalserviceconfig-swire.yaml ${bld_dir}/externalserviceconfig-swire.yaml_${i}_conf
    fi
    if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-hapaglloyd.yaml ]]; then
         cp ${app_dir}/conf/${i}/externalserviceconfig-hapaglloyd.yaml ${bld_dir}/externalserviceconfig-hapaglloyd.yaml_${i}_conf
    fi
    if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-sealead.yaml ]]; then
          cp ${app_dir}/conf/${i}/externalserviceconfig-sealead.yaml ${bld_dir}/externalserviceconfig-sealead.yaml_${i}_conf
    fi
   if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-neptune.yaml ]]; then
            cp ${app_dir}/conf/${i}/externalserviceconfig-neptune.yaml ${bld_dir}/externalserviceconfig-neptune.yaml_${i}_conf
   fi
   if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-hmm.yaml ]]; then
            cp ${app_dir}/conf/${i}/externalserviceconfig-hmm.yaml ${bld_dir}/externalserviceconfig-hmm.yaml_${i}_conf
   fi
   if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-evergreen.yaml ]]; then
            cp ${app_dir}/conf/${i}/externalserviceconfig-evergreen.yaml ${bld_dir}/externalserviceconfig-evergreen.yaml_${i}_conf
   fi
   if [[ -f ${app_dir}/conf/${i}/externalserviceconfig-wisetech.yaml ]]; then
            cp ${app_dir}/conf/${i}/externalserviceconfig-wisetech.yaml ${bld_dir}/externalserviceconfig-wisetech.yaml_${i}_conf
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
