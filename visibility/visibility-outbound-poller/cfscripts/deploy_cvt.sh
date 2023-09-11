#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityOutboundPollerStack.json \
--stack-name VisibilityOutboundPollerStack-cvt \
--parameter-overrides Account=inttra2 \
Environment=cv \
AccountId=642960533737 \
VisibilityOutboundPollerLambdaRole=INTTRA2-CV-Visibility-Outbound-Lambda \
SQSKeyId=alias/inttra2/cv/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-00d26a1400062cfb5 \
LambdaSubnet1=subnet-37ff746d \
LambdaSubnet2=subnet-0623d0f12905473da \
LambdaSubnet3=subnet-db70a6f7 \
LambdaSubnet4=subnet-0a6a36006e3fb8da4 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://cv-network-db-cluster.cluster-ro-cnxcksehojac.us-east-1.rds.amazonaws.com:3306/ContainerEvent \
InttraLogLevel=INFO \
prefix=cvt \
--no-fail-on-empty-changeset
