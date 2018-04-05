#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

app=CFAST-Dashboard
app_dir=cfast-dashboards

src_dir=$(pwd)

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make

# maven compile and package
rel_name=${app}-${ReleaseNumber}.${BuildNumber}
jar_s3_key=inttra-deployment/${app}/${ReleaseNumber}.${BuildNumber}/build/${rel_name}.jar.gz

# create release jar.gz
cd ${app_dir}/target

echo "Generating swagger."
curl http://repo1.maven.org/maven2/com/sebastian-daschner/jaxrs-analyzer/0.15/jaxrs-analyzer-0.15.jar --output /tmp/jaxrs-analyzer.jar
if [ -f /tmp/jaxrs-analyzer.jar ];then
    echo "Analyzer is ready."
    java -jar /tmp/jaxrs-analyzer.jar -b swagger ${src_dir}/${app_dir}/target/classes/ -cp ${src_dir}/${app_dir}/target/cfast-dashboards-1.0.jar --swaggerSchemes https -n "cfast-dashboards" -v 1.0 -o ${src_dir}/${app_dir}/cfast-dashboards-1.0.json
    echo "Swagger generated."
    if [ -f ${src_dir}/${app_dir}/cfast-dashboards-1.0.json ];then
            aws s3 cp ${src_dir}/${app_dir}/cfast-dashboards-1.0.json s3://mercury-swagger-ui/spec/cfast-dashboards-1.0.json --acl public-read
            echo "Swagger uploaded."
    fi
fi

mv ${app_dir}-1.0.jar ${rel_name}.jar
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



