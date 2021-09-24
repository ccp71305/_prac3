#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityS3ArchiveStack.json \
--stack-name VisibilityS3ArchiveStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
AccountId=642960533737 \
VisibilityS3ArchiveLambdaRole=INTTRA2-LAMBDA-QA-TT-STREAM-S3 \
TableStreamSNSTopic=arn:aws:sns:us-east-1:642960533737:inttra2_qa_sns_pi_statusevents \
SQSKeyId=alias/inttra2/qa/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
LogLevel=INFO \
--no-fail-on-empty-changeset
