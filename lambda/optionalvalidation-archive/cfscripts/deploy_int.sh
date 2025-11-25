aws dynamodb update-table --table-name inttra_int_network_service_optionalvalidations --stream-specification StreamEnabled=true,StreamViewType=NEW_AND_OLD_IMAGES

aws cloudformation deploy --template-file ./OVS3ArchiveStack.json --stack-name OVS3ArchiveStack-int \
--parameter-overrides Account=inttra \
Environment=int \
Application=optionalvalidations \
CodeS3Bucket=inttra-deployment \
CodeS3Key=LAMBDA_CODE_PATH \
S3ArchiveLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA-LAMBDA-INT-OV-DDB-S3-Archive \
SendLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA-LAMBDA-INT-OV-DDB-STREAM \
TableStreamArn=$(aws dynamodb describe-table --table-name inttra_int_network_service_optionalvalidations --query "Table.LatestStreamArn" --output text) \
TableStreamTopic=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_optionalvalidations_TableStreamTopic \
ProcessingQueueArn=arn:aws:sqs:us-east-1:081020446316:inttra-int-sqs-optionalvalidations-s3 \
s3ArchiveBucket=inttra-int-s3-optionalvalidations-s3archive \
SecurityGroupId=sg-da85cba6 \
SubnetId1=subnet-03ee10e979f83b46d \
SubnetId2=subnet-0bf18d5fea7c9a5c3 \
--no-fail-on-empty-changeset