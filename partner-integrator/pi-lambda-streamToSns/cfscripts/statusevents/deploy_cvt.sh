#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=test \
Application=statusevents \
AccountId=642960533737 \
LambdaRole=INTTRA2-LAMBDA-TEST-PISE-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:642960533737:table/inttra2_qa_container_events/stream/2019-05-13T19:44:30.141 \
--no-fail-on-empty-changeset
