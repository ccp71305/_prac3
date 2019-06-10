#!/usr/bin/env bash
set -e
set -o pipefail

# external $RELEASE $M2_HOME

if [[ -z $RELEASE || -z $M2_HOME ]]; then
  echo "Please set \$M2_HOME and \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi

app=CFAST-Batch
app_dir=cfast/cfast-batch

rel_name=${app}-${RELEASE}

sed -i -e s/RELEASE_NAME/${rel_name}/ commons/src/main/java/com/inttra/mercury/resources/util/AppVersion.java
$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -pl ${app_dir} --also-make -P dw-1.3.9 -Dbuild.number=${rel_name}

# maven compile and package

bld_dir=$(pwd)/${app_dir}/bld
mkdir -p ${bld_dir}

mv ${app_dir}/target/cfast-batch-1.0.jar ${bld_dir}/${rel_name}.jar

# deploy home on target machine
app_home=/app/${app}

echo -e "#!/bin/bash\n"\
"set -e; set -o pipefail\n"\
"mkdir -p ${app_home}\n"\
"mv *.jar ${app_home}/\n"\
"eval \"for f in *_\${ENV}_conf; do mv \\\$f ${app_home}/\\\${f/_\${ENV}_conf/}; done\"\n"\
"ls -l ${app_home}\n"\
"cd ${app_home}/\n"\
"exec java -Xms64m -Xmx192m -XX:+UseG1GC -jar ${rel_name}.jar server ./config.yaml\n"\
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

