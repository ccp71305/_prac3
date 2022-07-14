#!/usr/bin/env bash
aws cloudformation deploy --template-file ./OSStartPortPairReaderStack.json \
--stack-name OSStartPortPairReaderStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-QA-PortPairReader-Lambda-Role \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-030899623aba506b3 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://qa-network-db-cluster.cluster-ro-cnxcksehojac.us-east-1.rds.amazonaws.com:3306/OceanSchedules \
InttraLogLevel=DEBUG \
--no-fail-on-empty-changeset
