#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityOutboundPollerStack.json \
--stack-name VisibilityOutboundPollerStack-prod \
--parameter-overrides Account=inttra2 \
Environment=pr \
AccountId=642960533737 \
VisibilityOutboundPollerLambdaRole=INTTRA-LAMBDA-PR-TT-OOUTBOUND-POLLER \
SQSKeyId=alias/inttra2/pr/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
