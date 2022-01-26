#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityOutboundPollerStack.json \
--stack-name VisibilityOutboundPollerStack-prod \
--parameter-overrides Account=inttra2 \
Environment=pr \
AccountId=642960533737 \
VisibilityOutboundPollerLambdaRole=INTTRA-PR-Visibility-Outbound-Lambda \
SQSKeyId=alias/inttra2/pr/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-0feb094a503be5b3c \
LambdaSubnet1=subnet-0cb8b277581eb3b3f \
LambdaSubnet2=subnet-025b86b7d1ee849b4 \
LambdaSubnet3=subnet-03ee10e979f83b46d \
LambdaSubnet4=subnet-0bf18d5fea7c9a5c3 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aurora://pr-network-db-cluster.cluster-cnxcksehojac.us-east-1.rds.amazonaws.com:3306/ContainerEvent
InttraLogLevel=INFO \
--no-fail-on-empty-changeset
