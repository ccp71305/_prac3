#!/usr/bin/env bash
aws cloudformation deploy --template-file ShippingInstructionESStack.json --stack-name pi-lambda-es-si-dev \
--parameter-overrides Account=inttra Environment=int \
Application=si \
LambdaRole=INTTRA-LAMBDA-INT-SI-SEARCH \
CodeS3Bucket=inttra-sw-test \
DynamoDbEnvironment=inttra_int \
ElasticsearchDomainEndpoint=https://search-inttra-int-es-bk-search-nbigubh4436bqk67srjemj25uu.us-east-1.es.amazonaws.com/
--no-fail-on-empty-changeset
