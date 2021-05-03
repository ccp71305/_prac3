#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name BookingOutboundReprocessStack \
--parameter-overrides Account=inttra2 Environment=stress \
Application=booking-outbound \
AccountId=642960533737 \
AuthServiceURI=https://api-beta.inttra.com \
BookingServiceURI=https://api-beta.inttra.com \
BookingOutboundLambdaRole=INTTRA2-LAMBDA-QA-BK-OB-REPROCESS \
LambdaCodePath=LAMBDA_CODE_PATH \
BookingClientSecretPath=/inttra2/qa/booking/mercuryservices/authclientsecret \
--no-fail-on-empty-changeset
