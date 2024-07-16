#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra Environment=int \
Application=si \
LambdaRole=INTTRA-LAMBDA-INT-PISI-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:081020446316:table/inttra_int_si/stream/2019-11-21T18:59:29.949 \
--no-fail-on-empty-changeset
