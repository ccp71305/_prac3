aws cloudformation deploy --template-file ./OVS3ArchiveStack.json --stack-name OVS3ArchiveStack-prod \
--parameter-overrides Account=inttra2 \
Environment=pr \
Application=optionalvalidations \
AccountId=642960533737 \
CodeS3Bucket=inttra-deployment \
CodeS3Key=LAMBDA_CODE_PATH \
S3ArchiveLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA2-LAMBDA-PR-OV-DDB-S3-Archive \
SendLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA2-LAMBDA-PR-OV-DDB-STREAM \
TableStreamArn=arn:aws:dynamodb:us-east-1:081020446316:table/inttra2_pr_network_service_optionalvalidations/stream/2025-11-17T07:48:23.953 \
TableStreamTopic=arn:aws:sns:us-east-1:081020446316:inttra2_pr_sns_optionalvalidations_TableStreamTopic \
ProcessingQueueArn=arn:aws:sqs:us-east-1:081020446316:inttra2-pr-sqs-optionalvalidations-s3 \
s3ArchiveBucket=inttra2-pr-s3-optionalvalidations-s3archive \
--no-fail-on-empty-changeset