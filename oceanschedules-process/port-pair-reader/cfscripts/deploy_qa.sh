#!/usr/bin/env bash
aws cloudformation deploy --template-file ./OSStartPortPairReaderStack.json \
--stack-name OceanSchedulesPortPairReaderLambdaStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-QA-PortPairReader-Lambda-Role \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-0bd345da8b81833a5 \
LambdaSubnet1=subnet-0c883d7c124ec75f0 \
LambdaSubnet2=subnet-4f76132a \
LambdaSubnet3=subnet-77d9f42c \
LambdaSubnet4=subnet-07e27823a1be690e9 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://qa-network-db-cluster.cluster-ro-cnxcksehojac.us-east-1.rds.amazonaws.com:3306/OceanSchedules \
SNSTopic=arn:aws:sns:us-east-1:642960533737:inttra2_qa_sns_start_os_collector \
InttraLogLevel=DEBUG \
--no-fail-on-empty-changeset
