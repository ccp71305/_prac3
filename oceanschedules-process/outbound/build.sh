#!/usr/bin/env bash
set -e
set -o pipefail

echo RELEASE_NAME=${RELEASE_NAME}
echo "app_dir=$app_dir; app_jar=$app_jar"

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -Dsnakeyaml.version=2.0 package -P dw-2-jdk11  -P \!current -P \!dw-1.3.9 -P \!dw-1.3.9-jdk11-java8 -P \!dw-1.3.9-jdk11 -pl ${app_dir} --also-make 2>&1

bld_dir=./build_tmp
mkdir ${bld_dir}

mv ${app_dir}/target/$app_jar ${bld_dir}/${RELEASE_NAME}.jar
sed -e "s/\${RELEASE_NAME}/$RELEASE_NAME/g" ${app_dir}/install.sh > ${bld_dir}/install.sh
chmod a+x ${bld_dir}/install.sh

cd $bld_dir
tar --owner=root --group=root -czf /build/src/out/${RELEASE_NAME}.tar.gz *
