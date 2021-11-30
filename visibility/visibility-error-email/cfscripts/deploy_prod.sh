#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityPendingStartStack.json \
--stack-name VisibilityPendingStartStack-prod \
--parameter-overrides Account=inttra2 \
Environment=pr \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-LAMBDA-PR-TT-PENDING-Start \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
