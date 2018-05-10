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
$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn install -pl oceanschedules-process/common --also-make;
$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make

# maven compile and package
rel_name=${app}-${RELEASE}
jar_s3_key=inttra-deployment/${app}/${RELEASE}/build/${rel_name}.jar.gz

# create release jar.gz
cd ${app_dir}/target
mv os-inbound-processor-1.0.jar ${rel_name}.jar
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
"java -Xms128m -Xmx192m -jar ${rel_name}.jar server ./config.yaml\n"\
> ${config_name}/install.sh

for i in int qa stress cvt prod
do
  if [[ -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ]]; then
    /bin/cp -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ${config_name}/config.yaml

    if [[ $i == "int" ]]; then i=dev; fi
    tar -czf /app/${rel_name}-${i}.tar.gz ${config_name}
  fi
done





