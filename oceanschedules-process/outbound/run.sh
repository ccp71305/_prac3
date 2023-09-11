#!/bin/bash
set -e; set -o pipefail

echo ${ENV} ${JVM_Xmx}

if [[ -z $JVM_Xmx ]]; then
  JVM_Xmx=60G
fi

# temp dir
mkdir /app01

# yaml config is resources folder by ENV
ls -l /app
cd /app
# ${RELEASE_NAME} would be replaced at build time
exec java -Xms512m -Xmx${JVM_Xmx} -jar ${RELEASE_NAME}.jar ${ENV}
