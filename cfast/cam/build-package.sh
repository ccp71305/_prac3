#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

if [[ -z $ReleaseNumber || -z $BuildNumber ]]; then
  echo "Please set env ReleaseNumber and BuildNumber"
  exit 1
fi

app=CAM
app_dir=cfast/cam


src_dir=$(pwd)
rel_name=${app}-${ReleaseNumber}.${BuildNumber}

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make -P dw-1.3.9 -Dbuild.number=${rel_name}

# maven compile and package
jar_s3_key=inttra-deployment/${app}/${ReleaseNumber}.${BuildNumber}/build/${rel_name}.jar.gz

# create release jar.gz
cd ${app_dir}/target
mv cam-1.0-fat.jar ${rel_name}.jar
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
"exec java -Xms128m -Xmx512m -XX:+UseG1GC -jar ${rel_name}.jar server ./config.yaml\n"\
> ${config_name}/install.sh

for i in int qa stress cvt cvt-rc prod prod-rc
do
  if [[ -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ]]; then
    /bin/cp -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ${config_name}/config.yaml

    if [[ $i == "int" ]]; then i=dev; fi
    tar -czf /app/${rel_name}-${i}.tar.gz ${config_name}
  fi
done

