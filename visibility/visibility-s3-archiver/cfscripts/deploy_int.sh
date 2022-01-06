#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityS3ArchiveStack.json \
--stack-name VisibilityS3ArchiveStack-int \
--parameter-overrides Account=inttra \
Environment=int \
VisibilityS3ArchiveLambdaRole=INTTRA-LAMBDA-INT-TT-STREAM-S3 \
TableStreamSNSTopic=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_dynamodb_container_events \
SQSKeyId=alias/inttra/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
