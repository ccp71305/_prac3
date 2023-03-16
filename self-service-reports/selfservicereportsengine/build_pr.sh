#!/usr/bin/env bash

set -e
set -o pipefail

echo "app_dir=$app_dir"

echo "Installing Fonts dependencies"
yum -y install freetype fontconfig dejavu-sans-fonts

$M2_HOME/bin/mvn -Dorg.slf4j.simpleLogger.defaultLogLevel=warn test -P jdk11-ext-commons -pl ${app_dir} --also-make

