#!/usr/bin/env bash

set -e
set -o pipefail

echo app_dir=${app_dir}

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify -P jdk11-ext-commons -pl ${app_dir} --also-make 2>&1

