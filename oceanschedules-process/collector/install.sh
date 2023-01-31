#!/bin/bash
set -e;
set -o pipefail

echo ${ENV} ${JVM_Xmx}

if [[ -z $JVM_Xmx ]]; then
  JVM_Xmx=384m
fi

mkdir /app

mv ${RELEASE_NAME}.jar /app
for f in *_${ENV}_conf; do mv $f /app/${f/_${ENV}_conf/}; done

ls -l /app
cd /app
exec java -Xms256m -Xmx${JVM_Xmx} -jar ${RELEASE_NAME}.jar server ./config.yaml ./externalserviceconfig-mearsk.yaml


