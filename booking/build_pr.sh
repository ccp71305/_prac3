#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

$M2_HOME/bin/mvn help:active-profiles -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -DbookingConfig=conf/pullRequest/config.yaml  verify -P mercury-commons -pl ${app_dir} --also-make 2>&1
