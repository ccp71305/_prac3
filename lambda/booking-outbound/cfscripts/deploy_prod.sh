#!/usr/bin/env bash
aws cloudformation deploy --template-file ./BookingOutboundStackNOVPC.json --stack-name BookingOutboundReprocessStack-prod \
--parameter-overrides Account=inttra2 Environment=pr \
Application=booking-outbound \
AccountId=642960533737 \
AuthServiceURI=https://api.inttra.com \
BookingServiceURI=https://api.inttra.com \
BookingOutboundLambdaRole=INTTRA2-LAMBDA-PR-BK-OB-REPROCESS \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientId=1000-43846 \
BookingClientSecretPath=/inttra2/prod/booking/mercuryservices/reprocess/clientsecret \
--no-fail-on-empty-changeset
