#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=pr \
Application=statusevents \
AccountId=642960533737 \
LambdaRole=INTTRA2-LAMBDA-PR-PISE-DDB-STREAM \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoTableArn=arn:aws:dynamodb:us-east-1:642960533737:table/inttra2_prod_container_events/stream/2019-06-14T20:32:07.747 \
--no-fail-on-empty-changeset
