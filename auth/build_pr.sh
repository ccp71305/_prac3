#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

$M2_HOME/bin/mvn -q -Dsurefire.printSummary=false -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -P dw-2-jdk11-auth verify -pl ${app_dir} --also-make 2>&1
