#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityOutboundPollerStack.json \
--stack-name VisibilityOutboundPollerStack-prod \
--parameter-overrides Account=inttra2 \
Environment=pr \
AccountId=642960533737 \
VisibilityOutboundPollerLambdaRole=INTTRA2-PR-Visibility-Outbound-Lambda \
SQSKeyId=alias/inttra2/pr/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
LambdaSecurityGroup1=sg-0e21af769ae8a788a \
LambdaSubnet1=subnet-0ade171391790b5eb \
LambdaSubnet2=subnet-00d1a8fd1fd99fee4 \
LambdaSubnet3=subnet-20198b0c \
LambdaSubnet4=subnet-fe1d9fb6 \
DbUser=mercuryservices/db/user \
DbPassword=mercuryservices/db/password \
DbUrl=jdbc:mysql:aws://pr-network-db-cluster.cluster-ro-cnxcksehojac.us-east-1.rds.amazonaws.com:3306/ContainerEvent \
InttraLogLevel=INFO \
prefix=prod \
--no-fail-on-empty-changeset
