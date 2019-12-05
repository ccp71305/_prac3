#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=cv \
Application=si \
AccountId=642960533737 \
LambdaRole=INTTRA2-LAMBDA-CV-PISI-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:642960533737:table/inttra2_test_si/stream/2019-12-05T19:19:14.339 \
--no-fail-on-empty-changeset
