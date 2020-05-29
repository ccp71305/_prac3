#!/usr/bin/env bash
set -e
set -o pipefail

# shipment build script for PR test
echo app_dir=${app_dir}

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify -pl ${app_dir} --also-make

