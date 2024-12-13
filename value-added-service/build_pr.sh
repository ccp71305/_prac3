#!/usr/bin/env bash
set -e
set -o pipefail

# build script for PR test

echo "app_dir=$app_dir"

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn test -P mercury-commons -pl ${app_dir} --also-make

