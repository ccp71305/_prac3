#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=pr \
Application=reportbridge \
AccountId=642960533737 \
--no-fail-on-empty-changeset
