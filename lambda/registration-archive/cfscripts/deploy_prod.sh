dynamodbtablename=inttra2_prod_registration_RegistrationDetail
dynamotableStreamARN=$(aws dynamodbstreams list-streams --table-name ${dynamodbtablename} --output text | awk -F "\t" '{print $2}')
echo ${dynamotableStreamARN}

aws cloudformation deploy --template-file FILE_NAME --stack-name INTTRA2-PR-REGISTRATION-ARCHIVE --parameter-overrides Account=inttra2 Environment=pr Application=registrationdetail-S3Archive AccountId=642960533737 LambdaCodePath=LAMBDA_CODE_PATH LambdaRole=INTTRA2-LAMBDA-PR-Registration-DDB-Stream AWSRegion=us-east-1 DynamoDBTableName=${dynamodbtablename} S3BucketName=inttra2-pr-s3-registrationdetail-s3archive DynamoDBStreamARN=${dynamotableStreamARN} --no-fail-on-empty-changeset
