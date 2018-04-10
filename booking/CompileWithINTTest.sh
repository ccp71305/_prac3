export AWS_DEFAULT_REGION=us-east-1;
export M2_HOME=$M2_HOME;
export JAVA_HOME=$JAVA_HOME;
$M2_HOME/bin/mvn -q -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -DbookingConfig=conf\\/int\\/config.yaml verify -pl booking --also-make;