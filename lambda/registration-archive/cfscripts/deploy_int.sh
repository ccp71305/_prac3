dynamodbtablename=inttra_int_registration_RegistrationDetail
dynamotableStreamARN=$(aws dynamodbstreams list-streams --table-name ${dynamodbtablename} --output text | awk -F "\t" '{print $2}')
echo ${dynamotableStreamARN}

aws cloudformation deploy --template-file FILE_NAME --stack-name INTTRA-INT-REGISTRATION-ARCHIVE --parameter-overrides Account=inttra Environment=int Application=registrationdetail-S3Archive AccountId=081020446316 LambdaCodePath=LAMBDA_CODE_PATH LambdaRole=INTTRA-LAMBDA-INT-Registration-DDB-Stream AWSRegion=us-east-1 DynamoDBTableName=${dynamodbtablename} S3BucketName=inttra-int-s3-registrationdetail-s3archive DynamoDBStreamARN=${dynamotableStreamARN} --no-fail-on-empty-changeset
