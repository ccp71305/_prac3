#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityOutboundPollerStack.json \
--stack-name VisibilityOutboundPollerStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
AccountId=642960533737 \
VisibilityOutboundPollerLambdaRole=INTTRA-LAMBDA-QA-TT-OOUTBOUND-POLLER \
SQSKeyId=alias/inttra2/qa/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
