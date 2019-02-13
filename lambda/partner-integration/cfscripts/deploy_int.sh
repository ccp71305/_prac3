#!/usr/bin/env bash
aws cloudformation deploy --template-file PartnerIntegrationStack.json --stack-name PIINTSTACK --parameter-overrides \
Account=inttra Environment=int \
Application=partner-integration \
AuthServiceURI=https://api-alpha.inttra.com \
BookingServiceURI=https://api-alpha.inttra.com \
PartnerIntegrationLambdaRole=INTTRA-LAMBDA-INT-BK-PI-SUBSCRIPTION \
LambdaCodePath=partner-integration/19-02-12.3/build/partner-integration-19-02-12.3.zip \
BookingClientSecretPath=/inttra/int/booking/mercuryservices/authclientsecret \
PartnerIntegrationCompanyId=-100
--no-fail-on-empty-changeset
