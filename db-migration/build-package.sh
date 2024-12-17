#!/usr/bin/env bash
set -e
set -o pipefail

# external $ReleaseNumber, $BuildNumber $M2_HOME

app=db-migration

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package verify -P mercury-commons -pl ${app} -DskipTests=false --also-make

# maven compile and package
rel_name=${app}-${ReleaseNumber}.${BuildNumber}
jar_s3_key=inttra-deployment/${app}/${ReleaseNumber}.${BuildNumber}/build/${rel_name}.jar.gz

# create release jar.gz
cd ${app}/target
mv ${app}-1.0.jar ${rel_name}.jar
gzip -c ${rel_name}.jar > /app/${rel_name}.jar.gz
