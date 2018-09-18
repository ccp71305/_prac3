#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

if [[ -z $ReleaseNumber || -z $BuildNumber ]]; then
  echo "Please set env ReleaseNumber and BuildNumber"
  exit 1
fi

app=Booking
app_dir=booking

curl 169.254.170.2$AWS_CONTAINER_CREDENTIALS_RELATIVE_URI
printenv | more

src_dir=$(pwd)
rel_name=${app}-${ReleaseNumber}.${BuildNumber}

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -DbookingConfig=conf/int/config.yaml package -pl ${app_dir} --also-make -Dbuild.number=${rel_name}

# maven compile and package
jar_s3_key=inttra-deployment/${app}/${ReleaseNumber}.${BuildNumber}/build/${rel_name}.jar.gz

# copy swagger json
cp ${app_dir}/generated/swagger-ui/booking-2.0.json /app/booking-2.0.json

# create release jar.gz
cd ${app_dir}/target
mv ${app_dir}-1.0.jar ${rel_name}.jar
gzip -c ${rel_name}.jar > /app/${rel_name}.jar.gz

# create deployment config in target dir
config_name=${app}-latest
mkdir -p ${config_name}

# deploy home
app_home=/app/${app}

echo -e \
"mkdir -p ${app_home}\n"\
"aws s3 cp s3://${jar_s3_key} ${app_home}/\n"\
"gzip -d ${app_home}/${rel_name}.jar.gz\n"\
"cp /tmp/${config_name}/config.yaml ${app_home}/\n"\
"rm -rf /tmp/${config_name}*\n"\
"cd ${app_home}/\n"\
"exec java -Xms128m -Xmx512m -jar ${rel_name}.jar server ./config.yaml\n"\
> ${config_name}/install.sh

for i in int qa stress cvt prod
do
  if [[ -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ]]; then
    /bin/cp -f ${src_dir}/${app_dir}/conf/${i}/config.yaml ${config_name}/config.yaml

    if [[ $i == "int" ]]; then i=dev; fi
    tar -czf /app/${rel_name}-${i}.tar.gz ${config_name}
  fi
done

