#!/usr/bin/env bash
aws cloudformation deploy --template-file ./OSStartPortPairReaderStack.json \
--stack-name OceanSchedulesPortPairReaderLambdaStack-int \
--parameter-overrides Account=inttra \
Environment=int \
AccountId=081020446316 \
SNSTopic=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_start_os_collector \
LambdaRoleName=INTTRA-INT-PortPairReader-Lambda-Role \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-030899623aba506b3 \
LambdaSubnet1=subnet-0cb8b277581eb3b3f \
LambdaSubnet2=subnet-025b86b7d1ee849b4 \
LambdaSubnet3=subnet-03ee10e979f83b46d \
LambdaSubnet4=subnet-0bf18d5fea7c9a5c3 \
LambdaSubnet5=subnet-c7d313ed \
LambdaSubnet6=subnet-04c47972 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://int-network-db-cluster.cluster-ro-cwn04vp6nhxu.us-east-1.rds.amazonaws.com:3306/OceanSchedules \
InttraLogLevel=DEBUG \
--no-fail-on-empty-changeset
