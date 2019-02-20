#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra2 Environment=stress \
Application=partner-integration \
AccountId=642960533737 \
AuthServiceURI=https://api-beta.inttra.com \
BookingServiceURI=https://api-beta.inttra.com \
PartnerIntegrationLambdaRole=INTTRA2-LAMBDA-QA-BK-PI-SUBSCRIPTION \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientSecretPath=/inttra2/qa/booking/mercuryservices/authclientsecret \
PartnerIntegrationCompanyId=-100 \
--no-fail-on-empty-changeset