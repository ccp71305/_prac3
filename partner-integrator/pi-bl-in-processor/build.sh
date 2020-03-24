#!/usr/bin/env bash

set -e
set -o pipefail

echo RELEASE_NAME=${RELEASE_NAME}

app_dir=partner-integrator/pi-bl-in-processor

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make -Dbuild.number=\${RELEASE_NAME}

bld_dir=./build_tmp
mkdir -p ${bld_dir}

mv ${app_dir}/target/pi-bl-in-processor-1.0.jar ${bld_dir}/${RELEASE_NAME}.jar

sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/run.sh > ${bld_dir}/run.sh

mv run.sh ${bld_dir}/

for i in int qa cvt stress prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then

    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf

  fi
done

cd $bld_dir
chmod a+x run.sh; cat run.sh
tar --owner=root --group=root -czf /src/out/${RELEASE_NAME}.tar.gz *
