#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityOutboundPollerStack.json \
--stack-name VisibilityOutboundPollerStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
AccountId=642960533737 \
VisibilityOutboundPollerLambdaRole=INTTRA2-QA-Visibility-Outbound-Lambda \
SQSKeyId=alias/inttra2/qa/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-06dfafa098beca90e \
LambdaSubnet1=subnet-77d9f42c \
LambdaSubnet2=subnet-4f76132a \
LambdaSubnet3=subnet-07e27823a1be690e9 \
LambdaSubnet4=subnet-0c883d7c124ec75f0 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://qa-network-db-cluster.cluster-ro-cnxcksehojac.us-east-1.rds.amazonaws.com:3306/ContainerEvent \
InttraLogLevel=DEBUG \
prefix=qa \
--no-fail-on-empty-changeset
