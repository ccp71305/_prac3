#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

$M2_HOME/bin/mvn -q -Dsurefire.printSummary=false -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify -P mercury-commons -pl ${app_dir} --also-make
