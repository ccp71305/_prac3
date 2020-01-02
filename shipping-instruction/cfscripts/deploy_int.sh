#!/usr/bin/env bash
aws cloudformation deploy --template-file FILE_NAME --stack-name STACK_NAME \
--parameter-overrides Account=inttra Environment=int \
Application=si \
LambdaRole=INTTRA-LAMBDA-INT-SI-SEARCH \
LambdaCodePath=LAMBDA_CODE_PATH \
DynamoDbEnvironment=inttra_int \
ElasticsearchDomainEndpoint=https://search-inttra-int-es-bk-search-nbigubh4436bqk67srjemj25uu.us-east-1.es.amazonaws.com/
--no-fail-on-empty-changeset
