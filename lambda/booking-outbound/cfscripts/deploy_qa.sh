#!/usr/bin/env bash
aws cloudformation deploy --template-file ./BookingOutboundStack.json --stack-name BookingOutboundReprocessStack-qa \
--parameter-overrides Account=inttra2 Environment=qa \
Application=booking-outbound \
AccountId=642960533737 \
AuthServiceURI=https://api-beta.inttra.com \
BookingServiceURI=https://api-beta.inttra.com \
BookingOutboundLambdaRole=INTTRA2-LAMBDA-QA-BK-OB-REPROCESS \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientId=1000-57210 \
BookingClientSecretPath=/inttra2/qa/booking/mercuryservices/reprocess/clientsecret \
SecurityGroupId=sg-8514e6fa \
SubnetId1=subnet-07e27823a1be690e9 \
SubnetId2=subnet-0c883d7c124ec75f0 \
--no-fail-on-empty-changeset
