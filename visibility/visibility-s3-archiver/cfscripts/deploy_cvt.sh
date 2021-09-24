#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityS3ArchiveStack.json \
--stack-name VisibilityS3ArchiveStack-cvt \
--parameter-overrides Account=inttra2 \
Environment=cv \
AccountId=642960533737 \
VisibilityS3ArchiveLambdaRole=INTTRA2-LAMBDA-CV-TT-STREAM-S3 \
TableStreamSNSTopic=arn:aws:sns:us-east-1:642960533737:inttra2_cv_sns_pi_statusevents \
SQSKeyId=alias/inttra/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
LogLevel=INFO \
--no-fail-on-empty-changeset
