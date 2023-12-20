#!/usr/bin/env bash
set -e; set -o pipefail

# run service in docker container

echo ${ENV} ${JVM_Xmx}

if [[ -z $JVM_Xmx ]]; then
  JVM_Xmx=12288m
fi

cd /app

# delete config of other ENVs
for f in *_${ENV}_conf; do mv $f ${f/_${ENV}_conf/}; done
ls -l; rm -f *_conf

# ${RELEASE_NAME} would be replaced at build time
exec java -Xms256m -Xmx${JVM_Xmx} -XX:+ExitOnOutOfMemoryError -jar ${RELEASE_NAME}.jar server ./config.yaml