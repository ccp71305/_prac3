#!/bin/bash
set -e; set -o pipefail

echo ${ENV} ${JVM_Xmx}

if [[ -z $JVM_Xmx ]]; then
  JVM_Xmx=60G
fi

cd /app

# delete config of other ENVs
for f in *_${ENV}_conf; do mv $f ${f/_${ENV}_conf/}; done
ls -l; rm -f *_conf

# ${RELEASE_NAME} would be replaced at build time
exec java --add-opens java.base/sun.reflect.annotation=ALL-UNNAMED --add-opens=java.base/java.io=ALL-UNNAMED --add-exports java.base/sun.nio.ch=ALL-UNNAMED --add-opens=java.base/java.nio=ALL-UNNAMED --add-opens java.base/java.lang.invoke=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED -Xms512m -Xmx${JVM_Xmx} -jar ${RELEASE_NAME}.jar ./config.yaml