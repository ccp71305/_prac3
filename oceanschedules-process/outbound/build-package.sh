#!/usr/bin/env bash
set -e
set -o pipefail

# external $RELEASE $M2_HOME

if [[ -z $RELEASE ]]; then
  echo "Please set \$RELEASE=ReleaseNumber.BuildNumber"
  exit 1
fi

app=OS-Outbound
app_dir=oceanschedules-process/outbound

# remove the lines below, after testing
echo Default Profiles:
$M2_HOME/bin/mvn help:active-profiles -pl  ${app_dir}
echo "\n"

echo Build with:
echo $M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn clean package -P dw-1.3.9,os-current -P \!current -P \!os-jdk11 -P \!dw-1.3.9-jdk11 -P \!dw-1.3.9-jdk11-java8 -pl ${app_dir} --also-make
# remove the lines above, after testing

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn clean package -P dw-1.3.9,os-current -P \!current -P \!os-jdk11 -P \!dw-1.3.9-jdk11 -P \!dw-1.3.9-jdk11-java8 -pl ${app_dir} --also-make

# maven compile and package
rel_name=${app}-${RELEASE}

mv ${app_dir}/target/os-outbound-processor-1.0.jar /app/${rel_name}.jar

