#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityPendingStartStack.json \
--stack-name VisibilityPendingStartStack-int \
--parameter-overrides Account=inttra \
Environment=int \
AccountId=081020446316 \
LambdaRoleName=INTTRA-LAMBDA-INT-TT-PENDING-Start \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
