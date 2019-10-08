#!/usr/bin/env bash
set -e
set -o pipefail

# external $RELEASE $M2_HOME

if [[ -z $RELEASE ]]; then
  echo "Please set \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi
if [[ -z $app ]]; then
  echo "Please define \$app"
  exit 1;
fi
if [[ -z $app_dir || -z $app_jar ]]; then
  echo "Please define \$app_dir and \$app_jar"
  exit 1;
fi



rel_name=${app}-${RELEASE}

echo ${app_dir}
echo "----------------------------"
$M2_HOME/bin/mvn -X package -pl ${app_dir} --also-make -Dbuild.number=${rel_name}

# maven compile and package

bld_dir=/tmp/${app}_tmp
mkdir -p ${bld_dir}

cp ${app_dir}/target/$app_jar ${bld_dir}/${rel_name}.jar

# deploy home on target machine
app_home=/app/${app}

echo -e "#!/bin/bash\n"\
"set -e; set -o pipefail\n"\
"mkdir -p ${app_home}\n"\
"mv *.jar ${app_home}/\n"\
"eval \"for f in *_\${ENV}_conf; do mv \\\$f ${app_home}/\\\${f/_\${ENV}_conf/}; done\"\n"\
"ls -l ${app_home}\n"\
"cd ${app_home}/\n"\
"exec java -Xms64m -Xmx192m -jar ${rel_name}.jar server ./config.yaml\n"\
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