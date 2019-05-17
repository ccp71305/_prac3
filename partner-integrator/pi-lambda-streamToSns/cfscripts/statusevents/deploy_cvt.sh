#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=cv \
Application=statusevents \
AccountId=642960533737 \
LambdaRole=INTTRA2-LAMBDA-CV-PISE-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:642960533737:table/inttra2_test_container_events/stream/2019-05-17T19:18:59.622 \
--no-fail-on-empty-changeset
