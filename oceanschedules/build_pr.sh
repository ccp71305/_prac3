#!/usr/bin/env bash

set -e
set -o pipefail

echo app_dir=${app_dir}

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify -P dw-2-jdk11-oceanschedules  -P !dw-2-jdk11 -P !dw-2-jdk11-auth -P !dw-2-jdk11-networks -P !dw-1.3.9-jdk11-java8 -P !dw-1.3.9-jdk11 -pl ${app_dir} --also-make 2>&1

