#!/usr/bin/env bash
aws cloudformation deploy --template-file ./BookingOutboundStack.json --stack-name BookingOutboundReprocessStack-int \
--parameter-overrides Account=inttra Environment=int \
Application=booking-outbound \
AuthServiceURI=https://api-alpha.inttra.com \
BookingServiceURI=https://api-alpha.inttra.com \
BookingOutboundLambdaRole=INTTRA-LAMBDA-INT-BK-OB-REPROCESS \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientId=1000-62516 \
BookingClientSecretPath=/inttra/int/booking/mercuryservices/reprocess/clientsecret \
SecurityGroupId=sg-da85cba6 \
SubnetId1=subnet-03ee10e979f83b46d \
SubnetId2=subnet-0bf18d5fea7c9a5c3 \
--no-fail-on-empty-changeset
