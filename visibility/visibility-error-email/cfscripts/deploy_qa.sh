#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityErrorEmailStack.json \
--stack-name VisibilityErrorEmailStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
AccountId=642960533737 \
LambdaRoleName=inttra2_qa_visibility_error_email_lambda \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
