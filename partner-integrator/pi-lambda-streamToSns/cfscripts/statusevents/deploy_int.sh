#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra Environment=int \
Application=statusevents \
LambdaRole=INTTRA-LAMBDA-INT-PISE-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn= arn:aws:dynamodb:us-east-1:081020446316:table/inttra_int_container_events/stream/2022-10-24T23:39:39.605 \
--no-fail-on-empty-changeset
