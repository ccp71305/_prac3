#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=pr \
Application=si \
AccountId=642960533737 \
LambdaRole=INTTRA2-LAMBDA-PR-PISI-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:642960533737:table/inttra2_prod_si/stream/2019-08-08T20:43:52.209 \
--no-fail-on-empty-changeset
