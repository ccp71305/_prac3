#!/usr/bin/env bash
aws cloudformation deploy --template-file ./VisibilityErrorEmailStack.json \
--stack-name VisibilityErrorEmailStack-prod \
--parameter-overrides Account=inttra2 \
Environment=pr \
AccountId=642960533737 \
LambdaRoleName=INTTRA2-LAMBDA-PR-Visibility-Error-Email \
LambdaCodePath=LAMBDA_CODE_PATH \
--no-fail-on-empty-changeset
