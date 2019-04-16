#!/usr/bin/env bash
set -e
set -o pipefail

# external $M2_HOME

app=CFAST-Dashboard
app_dir=cfast/cfast-dashboards

$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn verify -pl ${app_dir} --also-make -P dw-1.3.9
