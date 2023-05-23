#!/usr/bin/env bash
set -e
set -o pipefail

echo -e "RELEASE_NAME=${RELEASE_NAME}; RELEASE=${RELEASE}\napp_dir=$app_dir; app_jar=$app_jar"

. git-version.sh ./git.properties

echo "Installing Fonts dependencies"
yum -y install freetype fontconfig dejavu-sans-fonts

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -P dw-2-jdk11-networks2 -pl ${app_dir} --also-make

bld_dir=./build_tmp
mkdir ${bld_dir}

mv ${app_dir}/target/$app_jar ${bld_dir}/${RELEASE_NAME}.jar


sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/install.sh > ${bld_dir}/install.sh
chmod a+x ${bld_dir}/install.sh

for i in int qa cvt stress prod
do
  if [[ -f ${app_dir}/conf/${i}/config.yaml ]]; then
    
    cp ${app_dir}/conf/${i}/config.yaml ${bld_dir}/config.yaml_${i}_conf

  fi
done

cd $bld_dir
tar --owner=root --group=root -czf /build/src/out/${RELEASE_NAME}.tar.gz *
