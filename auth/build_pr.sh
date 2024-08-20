#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

$M2_HOME/bin/mvn -q -Dsurefire.printSummary=false -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -P  mercury-commons verify -pl ${app_dir} --also-make 2>&1
