#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityOutboundPollerStack.json \
--stack-name VisibilityOutboundPollerStack-cvt \
--parameter-overrides Account=inttra2 \
Environment=cv \
AccountId=642960533737 \
VisibilityOutboundPollerLambdaRole=INTTRA-LAMBDA-CV-TT-OOUTBOUND-POLLER \
SQSKeyId=alias/inttra2/cv/sqs \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
