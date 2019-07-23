#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=qa \
Application=si \
AccountId=642960533737 \
LambdaRole=INTTRA2-LAMBDA-QA-PISI-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:642960533737:table/inttra2_qa_si/stream/2019-07-18T17:08:07.085 \
--no-fail-on-empty-changeset
