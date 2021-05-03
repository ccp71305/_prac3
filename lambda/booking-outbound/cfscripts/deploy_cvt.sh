#!/usr/bin/env bash
aws cloudformation deploy --template-file ./BookingOutboundStackNOVPC.json --stack-name BookingOutboundReprocessStack \
--parameter-overrides Account=inttra2 Environment=cv \
Application=booking-outbound \
AccountId=642960533737 \
AuthServiceURI=https://api-test.inttra.com \
BookingServiceURI=https://api-test.inttra.com \
BookingOutboundLambdaRole=INTTRA2-LAMBDA-CV-BK-OB-REPROCESS \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientSecretPath=/inttra2/cvt/booking/mercuryservices/authclientsecret \
--no-fail-on-empty-changeset
