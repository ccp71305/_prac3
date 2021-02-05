#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra Environment=int \
Application=bl \
LambdaRole=INTTRA-LAMBDA-INT-PIBL-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:081020446316:table/inttra_int_bill_of_lading/stream/2021-02-03T23:22:45.639 \
--no-fail-on-empty-changeset
