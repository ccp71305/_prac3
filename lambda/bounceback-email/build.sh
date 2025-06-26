#!/usr/bin/env bash
set -e
set -o pipefail

echo RELEASE_NAME=${RELEASE_NAME}
echo "app_dir=$app_dir; app_jar=$app_jar"

# maven compile and package
$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn package -P mercury-commons -pl ${app_dir} --also-make -Dbuild.number=\${RELEASE_NAME}

mv ${app_dir}/target/${app_jar} ./out/${RELEASE_NAME}.zip
mv ${app_dir}/suppressions.xml ./out/