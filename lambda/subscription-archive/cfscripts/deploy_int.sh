aws dynamodb update-table --table-name inttra_int_network_service_subscriptions --stream-specification StreamEnabled=true,StreamViewType=NEW_AND_OLD_IMAGES

aws cloudformation deploy --template-file ./SubscriptionS3ArchiveStack.json --stack-name SubscriptionS3ArchiveStack-int \
--parameter-overrides Account=inttra \
Environment=int \
Application=subscriptions \
CodeS3Bucket=inttra-deployment \
CodeS3Key=LAMBDA_CODE_PATH \
S3ArchiveLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA-LAMBDA-INT-SUB-DDB-S3-Archive \
SendLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA-LAMBDA-INT-SUB-DDB-STREAM \
TableStreamArn=$(aws dynamodb describe-table --table-name inttra_int_network_service_subscriptions --query "Table.LatestStreamArn" --output text) \
TableStreamTopic=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_subscriptions_TableStreamTopic \
ProcessingQueueArn=arn:aws:sqs:us-east-1:081020446316:inttra-int-sqs-subscriptions-s3 \
s3ArchiveBucket=inttra-int-s3-subscriptions-s3archive \
SecurityGroupId=sg-da85cba6 \
SubnetId1=subnet-03ee10e979f83b46d \
SubnetId2=subnet-0bf18d5fea7c9a5c3 \
--no-fail-on-empty-changeset

aws cloudformation deploy --template-file ./SubscriptionS3ArchiveStack.json --stack-name SubscriptionS3ArchiveStack-int --parameter-overrides Account=inttra Environment=int Application=subscriptions CodeS3Bucket=inttra-deployment CodeS3Key=95/25.11/030/SubscriptionsS3ArchiveLambda-25.11.030.zip S3ArchiveLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA-LAMBDA-INT-SUB-DDB-S3-Archive SendLambdaRoleArn=arn:aws:iam::081020446316:role/INTTRA-LAMBDA-INT-SUB-DDB-STREAM TableStreamArn=$(aws dynamodb describe-table --table-name inttra_int_network_service_subscriptions --query "Table.LatestStreamArn" --output text) TableStreamTopic=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_subscriptions_TableStreamTopic ProcessingQueueArn=arn:aws:sqs:us-east-1:081020446316:inttra-int-sqs-subscriptions-s3 s3ArchiveBucket=inttra-int-s3-subscriptions-s3archive SecurityGroupId=sg-da85cba6 SubnetId1=subnet-03ee10e979f83b46d SubnetId2=subnet-0bf18d5fea7c9a5c3 --no-fail-on-empty-changeset