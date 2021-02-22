#aws s3 cp /Users/sgo001/IdeaProjects/mercury-services/lambda/registration-archive/target/registration-archive-1.0-deployment_package.zip s3://inttra-deployment/registration/registration-archive-1.0-deployment_package.zip

dynamotableStreamARN=$(aws dynamodbstreams list-streams --table-name inttra_int_registration_RegistrationDetail --output text | awk -F "\t" '{print $2}')
echo ${dynamotableStreamARN}


aws cloudformation deploy --template-file ./registrationarchive.json --stack-name INTTRA-INT-REGISTRATION-ARCHIVE --parameter-overrides Account=inttra Environment=int Application=registrationdetail-S3Archive AccountId=081020446316 LambdaCodePath=registration/registration-archive-1.0-deployment_package.zip LambdaRole=INTTRA-LAMBDA-INT-Registration-DDB-Stream AWSRegion=us-east-1 DynamoDBTableName=inttra_int_registration_RegistrationDetail  S3BucketName=inttra-int-s3-registrationdetail-s3archive DynamoDBStreamARN=${dynamotableStreamARN} --no-fail-on-empty-changeset
