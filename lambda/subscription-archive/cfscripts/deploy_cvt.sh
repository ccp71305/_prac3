aws dynamodb update-table --table-name inttra2_test_network_service_subscriptions --stream-specification StreamEnabled=true,StreamViewType=NEW_AND_OLD_IMAGES

aws cloudformation deploy --template-file ./SubscriptionS3ArchiveStackNOVPC.json --stack-name SubscriptionS3ArchiveStack-cv \
--parameter-overrides Account=inttra2 \
Environment=cv \
Application=subscriptions \
AccountId=642960533737 \
CodeS3Bucket=inttra-deployment \
CodeS3Key=LAMBDA_CODE_PATH \
S3ArchiveLambdaRoleArn=arn:aws:iam::642960533737:role/INTTRA2-LAMBDA-CV-SUB-DDB-S3-Archive \
SendLambdaRoleArn=arn:aws:iam::642960533737:role/INTTRA2-LAMBDA-CV-SUB-DDB-STREAM \
TableStreamArn=$(aws dynamodb describe-table --table-name inttra2_test_network_service_subscriptions --query "Table.LatestStreamArn" --output text) \
TableStreamTopic=arn:aws:sns:us-east-1:642960533737:inttra2_cv_sns_subscriptions_TableStreamTopic \
ProcessingQueueArn=arn:aws:sqs:us-east-1:642960533737:inttra2-cv-sqs-subscriptions-s3 \
s3ArchiveBucket=inttra2-cv-s3-subscriptions-s3archive \
--no-fail-on-empty-changeset