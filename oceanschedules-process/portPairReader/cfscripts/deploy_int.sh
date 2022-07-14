#!/usr/bin/env bash
aws cloudformation deploy --template-file ./OSStartPortPairReaderStack.json \
--stack-name OSStartPortPairReaderStack-int \
--parameter-overrides Account=inttra \
Environment=int \
AccountId=081020446316 \
LambdaRoleName=INTTRA-INT-PortPairReader-Lambda-Role \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-030899623aba506b3 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://int-network-db-cluster.cluster-ro-cwn04vp6nhxu.us-east-1.rds.amazonaws.com:3306/OceanSchedules \
InttraLogLevel=DEBUG \
--no-fail-on-empty-changeset
