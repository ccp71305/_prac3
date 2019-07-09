#!/usr/bin/env bash
set -e
set -o pipefail

# external $RELEASE $M2_HOME

if [[ -z $RELEASE ]]; then
  echo "Please set \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi

app=OS-Staging
app_dir=oceanschedules-process/staging
app_jar=os-staging-1.0.jar

rel_name=${app}-${RELEASE}

sed -i -e s/RELEASE_NAME/${rel_name}/ commons/src/main/java/com/inttra/mercury/resources/util/AppVersion.java

# maven compile and package

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make

bld_dir=${SOURCE_DIR}/${app_dir}/target/tmp
mkdir -p ${bld_dir}

mv ${app_dir}/target/$app_jar ${bld_dir}/${rel_name}.jar

# deploy home on target machine
app_home=/app/${app}

echo -e "#!/bin/bash\n"\
"set -e; set -o pipefail\n"\
"mkdir -p ${app_home}\n"\
"mv *.jar ${app_home}/\n"\
"eval \"for f in *_\${ENV}_conf; do mv \\\$f ${app_home}/\\\${f/_\${ENV}_conf/}; done\"\n"\
"ls -l ${app_home}\n"\
"cd ${app_home}/\n"\
"exec java -Xms512m -Xmx60G -Xms128m -Xmx3072m -jar ${rel_name}.jar server ./config.yaml\n"\
> ${bld_dir}/install.sh
chmod a+x ${bld_dir}/install.sh

for i in int qa cvt stress prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then

    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf

  fi
done

cd $bld_dir
tar --owner=root --group=root -czf /app/${rel_name}.tar.gz *
