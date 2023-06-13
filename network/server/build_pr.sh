#!/usr/bin/env bash
set -e
set -o pipefail
 
echo app_dir=${app_dir}

echo "Installing Fonts dependencies"
yum -y install freetype fontconfig dejavu-sans-fonts

$M2_HOME/bin/mvn help:active-profiles verify  -P dw-2-jdk11-networks2 -pl ${app_dir} --also-make -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn 2>&1
 

