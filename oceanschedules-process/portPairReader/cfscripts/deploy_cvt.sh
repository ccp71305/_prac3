#!/usr/bin/env bash
aws cloudformation deploy --template-file ./OSStartPortPairReaderStack.json \
--stack-name OceanSchedulesPortPairReaderLambdaStack-cvt \
--parameter-overrides Account=inttra2 \
Environment=cv \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-CV-PortPairReader-Lambda-Role \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-0ba3e48a57475f4bc \
LambdaSubnet1=subnet-0623d0f12905473da \
LambdaSubnet2=subnet-37ff746d \
LambdaSubnet3=subnet-db70a6f7 \
LambdaSubnet4=subnet-0a6a36006e3fb8da4 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://cv-network-db-cluster.cluster-ro-cnxcksehojac.us-east-1.rds.amazonaws.com:3306/OceanSchedules \
SNSTopic=arn:aws:sns:us-east-1:642960533737:inttra2_cv_sns_start_os_collector \
InttraLogLevel=INFO \
--no-fail-on-empty-changeset
