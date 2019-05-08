#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra Environment=int \
Application=statusevents \
LambdaRole=INTTRA-LAMBDA-INT-PISE-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:081020446316:table/inttra_int_container_events/stream/2019-05-02T01:33:00.632 \
SecurityGroupId=sg-da85cba6 \
SubnetId1=subnet-03ee10e979f83b46d \
SubnetId2=subnet-0bf18d5fea7c9a5c3 \
--no-fail-on-empty-changeset
