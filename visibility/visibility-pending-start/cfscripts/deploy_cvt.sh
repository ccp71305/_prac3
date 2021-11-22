#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityPendingStartStack.json \
--stack-name VisibilityPendingStartStack-cvt \
--parameter-overrides Account=inttra2 \
Environment=cv \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-LAMBDA-CV-TT-PENDING-Start \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
