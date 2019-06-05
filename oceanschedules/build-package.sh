#!/usr/bin/env bash
set -e
set -o pipefail

# external $RELEASE $M2_HOME

if [[ -z $RELEASE ]]; then
  echo "Please set \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi

if [[ -z $RELEASE || -z $M2_HOME ]]; then
  echo "Please set \$M2_HOME and \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi

app=CAM
app_dir=cfast/cam

# maven compile and package
rel_name=${app}-${RELEASE}

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make -P dw-1.3.9 -Dbuild.number=${rel_name}

bld_dir=$(pwd)/${app_dir}/bld
mkdir -p ${bld_dir}

mv ${app_dir}/target/cam-1.0-fat.jar ${bld_dir}/${rel_name}.jar

# deploy home on target machine
app_home=/app/${app}

echo -e "#!/bin/bash\n"\
"set -e; set -o pipefail\n"\
"mkdir -p ${app_home}\n"\
"mv *.jar ${app_home}/\n"\
"eval \"for f in *_\${ENV}_conf; do mv \\\$f ${app_home}/\\\${f/_\${ENV}_conf/}; done\"\n"\
"ls -l ${app_home}\n"\
"cd ${app_home}/\n"\
"exec java -Xms128m -Xmx512m -XX:+UseG1GC -jar ${rel_name}.jar server ./config.yaml\n"\
> ${bld_dir}/install.sh
chmod a+x ${bld_dir}/install.sh

for i in int qa stress cvt prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then

    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf

  fi
done

cd $bld_dir
tar --owner=root --group=root -czf /app/${rel_name}.tar.gz *







app=OSNG
app_dir=oceanschedules

src_dir=$(pwd)

# maven compile and package
rel_name=${app}-${RELEASE}
jar_s3_key=inttra-deployment/${app}/${RELEASE}/build/${rel_name}.jar.gz

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify package -pl ${app_dir} --also-make -Dbuild.number=${rel_name}

# create release jar.gz
cd ${app_dir}/target
mv ocean-schedules-1.0.jar ${rel_name}.jar
gzip -c ${rel_name}.jar > /app/${rel_name}.jar.gz

# create deployment config in target dir
config_name=${app}-latest
mkdir -p ${config_name}

# deploy home
app_home=/app/${app}

echo -e \
"mkdir -p ${app_home}\n"\
"aws s3 cp --quiet s3://${jar_s3_key} ${app_home}/\n"\
"gzip -d ${app_home}/${rel_name}.jar.gz\n"\
"cp /tmp/${config_name}/config.yaml ${app_home}/\n"\
"rm -rf /tmp/${config_name}*\n"\
"cd ${app_home}/\n"\
"java -Xms128m -Xmx512m -jar ${rel_name}.jar server ./config.yaml\n"\
> ${config_name}/install.sh

for i in int qa stress cvt prod
do
  if [[ -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ]]; then
    /bin/cp -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ${config_name}/config.yaml

    if [[ $i == "int" ]]; then i=dev; fi
    tar -czf /app/${rel_name}-${i}.tar.gz ${config_name}
  fi
done
