#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityErrorEmailStack.json \
--stack-name VisibilityErrorEmailStack-cvt \
--parameter-overrides Account=inttra2 \
Environment=cv \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-LAMBDA-CV-Visibility-Error-Email \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
