aws cloudformation deploy --template-file ./template.json --stack-name cv-si-ddb-to-s3-lambda --parameter-overrides Account=inttra2 Environment=cv AccountId=642960533737 Application=si LambdaRole=arn:aws:iam::642960533737:role/INTTRA2-LAMBDA-CV-SI-S3-ARCHIVE CodeS3Bucket=inttra-deployment CodeS3Key=LAMBDA_CODE_PATH DynamoDbEnvironment=inttra2_test TableStreamSNSTopic=arn:aws:sns:us-east-1:642960533737:inttra2_cv_sns_pi_si --no-fail-on-empty-changeset


