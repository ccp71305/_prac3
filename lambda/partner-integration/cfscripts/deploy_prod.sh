#!/usr/bin/env bash
aws cloudformation deploy --template-file ./PartnerIntegrationStackNOVPC.json --stack-name partner-integration-prod-f5309d9a-3ba3-11e9-add7-0acfef70f0c6 \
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