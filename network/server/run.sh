#!/usr/bin/env bash
set -e; set -o pipefail

# run service in docker container

echo ${ENV} ${JVM_Xmx}

if [[ -z $JVM_Xmx ]]; then
  JVM_Xmx=1536m
fi

echo "Installing Fonts dependencies"
yum -y install freetype fontconfig dejavu-sans-fonts

cd /app

# delete config of other ENVs
for f in *_${ENV}_conf; do mv $f ${f/_${ENV}_conf/}; done
ls -l; rm -f *_conf

# ${RELEASE_NAME} would be replaced at build time
exec java -Xms512m -Xmx${JVM_Xmx} -jar ${RELEASE_NAME}.jar server ./config.yaml