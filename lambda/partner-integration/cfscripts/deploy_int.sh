#!/usr/bin/env bash
aws cloudformation deploy --template-file ./PartnerIntegrationStack.json --stack-name BookingPartnerLambdaStack-dev \
--parameter-overrides Account=inttra Environment=int \
Application=partner-integration \
AuthServiceURI=https://api-alpha.inttra.com \
BookingServiceURI=https://api-alpha.inttra.com \
PartnerIntegrationLambdaRole=INTTRA-LAMBDA-INT-BK-PI-SUBSCRIPTION \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientSecretPath=/inttra/int/booking/mercuryservices/authclientsecret \
PartnerIntegrationCompanyId=-100 \
SecurityGroupId=sg-da85cba6 \
SubnetId1=subnet-03ee10e979f83b46d \
SubnetId2=subnet-0bf18d5fea7c9a5c3 \
--no-fail-on-empty-changeset
