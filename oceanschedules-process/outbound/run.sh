#!/bin/bash
set -e; set -o pipefail

echo ${ENV} ${JVM_Xmx}

if [[ -z $JVM_Xmx ]]; then
  JVM_Xmx=60G
fi

# yaml config is resources folder by ENV
ls -l /app
cd /app
mkdir /app/data
# ${RELEASE_NAME} would be replaced at build time
exec java --add-opens=java.base/java.io=ALL-UNNAMED --add-exports java.base/sun.nio.ch=ALL-UNNAMED --add-opens=java.base/java.nio=ALL-UNNAMED --add-opens java.base/java.lang.invoke=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED -Xms512m -Xmx${JVM_Xmx} -jar ${RELEASE_NAME}.jar ${ENV}
