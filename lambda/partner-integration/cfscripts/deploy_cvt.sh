#!/usr/bin/env bash
aws cloudformation deploy --template-file ./PartnerIntegrationStackNOVPC.json --stack-name BookingPartnerLambdaStack-cvt \
--parameter-overrides Account=inttra2 Environment=cv \
Application=partner-integration \
AccountId=642960533737 \
AuthServiceURI=https://api-test.inttra.com \
BookingServiceURI=https://api-test.inttra.com \
PartnerIntegrationLambdaRole=INTTRA2-LAMBDA-CV-BK-PI-SUBSCRIPTION \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientSecretPath=/inttra2/cvt/booking/mercuryservices/authclientsecret \
PartnerIntegrationCompanyId=-100 \
--no-fail-on-empty-changeset