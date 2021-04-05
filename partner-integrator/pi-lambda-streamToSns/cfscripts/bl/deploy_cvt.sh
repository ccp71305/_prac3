#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=cv \
Application=bl \
AccountId=642960533737 \
LambdaRole=INTTRA2-LAMBDA-CV-PIBL-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:642960533737:table/inttra2_test_bill_of_lading/stream/2021-03-05T18:49:01.284 \
--no-fail-on-empty-changeset