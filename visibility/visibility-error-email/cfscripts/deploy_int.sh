#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityErrorEmailStack.json \
--stack-name VisibilityErrorEmailStack-int \
--parameter-overrides Account=inttra \
Environment=int \
AccountId=081020446316 \
LambdaRoleName=inttra_int_visibility_error_email_lambda \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
