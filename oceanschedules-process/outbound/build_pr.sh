#!/usr/bin/env bash

set -e
set -o pipefail

echo app_dir=${app_dir}

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn test -P dw-1.3.9-jdk11 -P os-current -P \!current -P \!os-jdk11 -P \!dw-1.3.9-jdk11 -P \!dw-1.3.9 -P \!dw-1.3.9-jdk11-java8 -pl ${app_dir} --also-make 2>&1

