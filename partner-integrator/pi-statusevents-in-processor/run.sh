#!/bin/bash
set -e; set -o pipefail

if [[ -z $JVM_Xmx ]]; then
  JVM_Xmx=768m
fi

echo ${ENV} ${JVM_Xmx}

cd /app

# delete config of other ENVs
for f in *_${ENV}_conf; do mv $f ${f/_${ENV}_conf/}; done
ls -l; rm -f *_conf

# ${RELEASE_NAME} would be replaced at build time
exec java -Xms128m -Xmx${JVM_Xmx} -jar ${RELEASE_NAME}.jar server ./config.yaml

