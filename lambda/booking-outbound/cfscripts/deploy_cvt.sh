#!/usr/bin/env bash
aws cloudformation deploy --template-file ./BookingOutboundStackNOVPC.json --stack-name BookingOutboundReprocessStack-cvt \
--parameter-overrides Account=inttra2 Environment=cv \
Application=booking-outbound \
AccountId=642960533737 \
AuthServiceURI=https://api-test.inttra.com \
BookingServiceURI=https://api-test.inttra.com \
BookingOutboundLambdaRole=INTTRA2-LAMBDA-CV-BK-OB-REPROCESS \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientId=1000-94505 \
BookingClientSecretPath=/inttra2/cvt/booking/mercuryservices/reprocess/clientsecret \
--no-fail-on-empty-changeset
