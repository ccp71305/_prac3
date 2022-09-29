#!/usr/bin/env bash
aws cloudformation deploy --template-file ./OSStartPortPairReaderStack.json \
--stack-name OceanSchedulesPortPairReaderLambdaStack-int \
--parameter-overrides Account=inttra \
Environment=int \
AccountId=081020446316 \
LambdaRoleName=INTTRA-INT-PortPairReader-Lambda-Role \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-030899623aba506b3 \
LambdaSubnet1=subnet-c7d313ed \
LambdaSubnet2=subnet-04c47972 \
LambdaSubnet3=subnet-0cb8b277581eb3b3f \
LambdaSubnet4=subnet-025b86b7d1ee849b4 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://int-network-db-cluster.cluster-ro-cwn04vp6nhxu.us-east-1.rds.amazonaws.com:3306/OceanSchedules \
SNSTopic=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_start_os_collector \
InttraLogLevel=DEBUG \
--no-fail-on-empty-changeset
