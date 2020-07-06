#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra Environment=int \
Application=reportbridge \
AccountId=081020446316 \
--no-fail-on-empty-changeset
