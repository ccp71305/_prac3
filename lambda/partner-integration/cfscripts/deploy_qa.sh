#!/usr/bin/env bash
aws cloudformation deploy --template-file ./PartnerIntegrationStack.json --stack-name partner-integration-qa-824efda0-352a-11e9-839d-0acfef70f0c6 \
--parameter-overrides Account=inttra2 Environment=qa \
Application=partner-integration \
AccountId=642960533737 \
AuthServiceURI=https://api-beta.inttra.com \
BookingServiceURI=https://api-beta.inttra.com \
PartnerIntegrationLambdaRole=INTTRA2-LAMBDA-QA-BK-PI-SUBSCRIPTION \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientSecretPath=/inttra2/qa/booking/mercuryservices/authclientsecret \
PartnerIntegrationCompanyId=-100 \
SecurityGroupId=sg-8514e6fa \
SubnetId1=subnet-07e27823a1be690e9 \
SubnetId2=subnet-0c883d7c124ec75f0 \
--no-fail-on-empty-changeset