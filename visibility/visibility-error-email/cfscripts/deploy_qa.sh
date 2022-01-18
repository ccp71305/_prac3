#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityErrorEmailStack.json \
--stack-name VisibilityErrorEmailStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-LAMBDA-QA-Visibility-Error-Email \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
