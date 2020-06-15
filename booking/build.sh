#!/usr/bin/env bash
set -e
set -o pipefail

echo RELEASE_NAME=${RELEASE_NAME}
echo "app_dir=$app_dir; app_jar=$app_jar"

. git-version.sh ./git.properties

echo "maven package to upload the latest booking jar to S3 repo (used in partner integration"
$M2_HOME/bin/mvn -q package -P booking-model -pl ${app_dir} --also-make -Dbuild.number=${RELEASE_NAME}

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -DbookingConfig=conf/int/config.yaml package -P dw-1.3.9-jdk11-java8 -P \!dw-1.3.9-jdk11 -pl ${app_dir} --also-make -Dbuild.number=${RELEASE_NAME}

# move swagger json to out folder
mv ${app_dir}/generated/swagger-ui/booking-2.0.json /build/src/out/booking-2.0.json
mv ${app_dir}/generated/swagger-ui/booking-customer-2.0.json /build/src/out/booking-customer-2.0.json

bld_dir=./build_tmp
mkdir ${bld_dir}

mv ${app_dir}/target/$app_jar ${bld_dir}/${RELEASE_NAME}.jar

sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/install.sh > ${bld_dir}/install.sh
chmod a+x ${bld_dir}/install.sh

for i in int qa cvt stress prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then
    
    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf

  fi
done

cd $bld_dir
tar --owner=root --group=root -czf /build/src/out/${RELEASE_NAME}.tar.gz *
