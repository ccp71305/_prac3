aws dynamodb update-table --table-name inttra2_test_network_service_optionalvalidations --stream-specification StreamEnabled=true,StreamViewType=NEW_AND_OLD_IMAGES

aws cloudformation deploy --template-file ./OVS3ArchiveStackNOVPC.json --stack-name OVS3ArchiveStack-cv \
--parameter-overrides Account=inttra2 \
Environment=cv \
Application=optionalvalidations \
AccountId=642960533737 \
CodeS3Bucket=inttra-deployment \
CodeS3Key=LAMBDA_CODE_PATH \
S3ArchiveLambdaRoleArn=arn:aws:iam::642960533737:role/INTTRA2-LAMBDA-CV-OV-DDB-S3-Archive \
SendLambdaRoleArn=arn:aws:iam::642960533737:role/INTTRA2-LAMBDA-CV-OV-DDB-STREAM \
TableStreamArn=$(aws dynamodb describe-table --table-name inttra2_test_network_service_optionalvalidations --query "Table.LatestStreamArn" --output text) \
TableStreamTopic=arn:aws:sns:us-east-1:642960533737:inttra2_cv_sns_optionalvalidations_TableStreamTopic \
ProcessingQueueArn=arn:aws:sqs:us-east-1:642960533737:inttra2-cv-sqs-optionalvalidations-s3 \
s3ArchiveBucket=inttra2-cv-s3-optionalvalidations-s3archive \
--no-fail-on-empty-changeset