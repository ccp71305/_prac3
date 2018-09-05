#!/usr/bin/env bash
set -e
set -o pipefail

# external $RELEASE $M2_HOME

if [[ -z $RELEASE ]]; then
  echo "Please set \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi

app=OS-Inbound
app_dir=oceanschedules-process/inbound

src_dir=$(pwd)
$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make

# maven compile and package
rel_name=${app}-${RELEASE}
jar_s3_key=inttra-deployment/${app}/${RELEASE}/build/${rel_name}.jar.gz

# create release jar.gz
cd ${app_dir}/target
mv os-inbound-processor-1.0.jar ${rel_name}.jar
gzip -c ${rel_name}.jar > /app/${rel_name}.jar.gz

# create temp dir for config file
mkdir -p config_temp
cd config_temp

# deploy home on target machine
app_home=/app/${app}

echo -e \
"mkdir -p ${app_home}\n"\
"s3_download.py ${jar_s3_key} ${app_home}/\n"\
"gzip -d ${app_home}/${rel_name}.jar.gz\n"\
"cp config.yaml ${app_home}/\n"\
"cd ${app_home}/\n"\
"exec java -Xms128m -Xmx3072m -jar ${rel_name}.jar server ./config.yaml\n"\
>  install.sh

for i in int qa stress cvt prod
do
  if [[ -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ]]; then
    /bin/cp -f ${src_dir}/${app_dir}/conf/${i}/config.yaml config.yaml

    if [[ $i == "int" ]]; then i=dev; fi
    tar -czf /app/${rel_name}-${i}.tar.gz *
  fi
done





