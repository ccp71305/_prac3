#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=pr \
Application=partner-integration \
AccountId=642960533737 \
AuthServiceURI=https://api.inttra.com \
BookingServiceURI=https://api.inttra.com \
PartnerIntegrationLambdaRole=INTTRA2-LAMBDA-PR-BK-PI-SUBSCRIPTION \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientSecretPath=/inttra2/prod/booking/mercuryservices/authclientsecret \
PartnerIntegrationCompanyId=-100 \
--no-fail-on-empty-changeset