#!/usr/bin/env bash
aws cloudformation deploy --template-file ./OSStartPortPairReaderStack.json \
--stack-name OceanSchedulesPortPairReaderLambdaStack-prod \
--parameter-overrides Account=inttra2 \
Environment=pr \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-PR-PortPairReader-Lambda-Role \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-03801e6f7c6906fa5 \
LambdaSubnet1=subnet-20198b0c \
LambdaSubnet2=subnet-0ade171391790b5eb \
LambdaSubnet3=subnet-00d1a8fd1fd99fee4 \
LambdaSubnet4=subnet-fe1d9fb6 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://pr-network-db-cluster.cluster-ro-cnxcksehojac.us-east-1.rds.amazonaws.com:3306/OceanSchedules \
SNSTopic=arn:aws:sns:us-east-1:642960533737:inttra2_pr_sns_start_os_collector \
InttraLogLevel=INFO \
--no-fail-on-empty-changeset
