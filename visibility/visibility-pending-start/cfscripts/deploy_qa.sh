#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityPendingStartStack.json \
--stack-name VisibilityPendingStartStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-LAMBDA-QA-TT-PENDING-Start \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
