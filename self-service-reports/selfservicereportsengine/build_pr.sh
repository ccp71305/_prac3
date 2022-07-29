#!/usr/bin/env bash

set -e
set -o pipefail

echo "app_dir=$app_dir"

sudo yum -y install freetype fontconfig dejavu-sans-fonts
$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn test -P dw-2-jdk11 -pl ${app_dir} --also-make

