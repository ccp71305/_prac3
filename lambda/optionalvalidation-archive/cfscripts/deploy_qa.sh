aws cloudformation deploy --template-file ./OVS3ArchiveStack.json --stack-name OVS3ArchiveStack-qa \
--parameter-overrides Account=inttra2 \
Environment=qa \
Application=optionalvalidations \
AccountId=642960533737 \
CodeS3Bucket=inttra-deployment \
CodeS3Key=LAMBDA_CODE_PATH \
S3ArchiveLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA2-LAMBDA-QA-OV-DDB-S3-Archive \
SendLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA2-LAMBDA-QA-OV-DDB-STREAM \
TableStreamArn=arn:aws:dynamodb:us-east-1:081020446316:table/inttra2_qa_network_service_optionalvalidations/stream/2025-11-17T07:48:23.953 \
TableStreamTopic=arn:aws:sns:us-east-1:081020446316:inttra2_qa_sns_optionalvalidations_TableStreamTopic \
ProcessingQueueArn=arn:aws:sqs:us-east-1:081020446316:inttra2-qa-sqs-optionalvalidations-s3 \
s3ArchiveBucket=inttra2-qa-s3-optionalvalidations-s3archive \
SecurityGroupId=sg-8514e6fa \
SubnetId1=subnet-07e27823a1be690e9 \
SubnetId2=subnet-0c883d7c124ec75f0 \
--no-fail-on-empty-changeset
