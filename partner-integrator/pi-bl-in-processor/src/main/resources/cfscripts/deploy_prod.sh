aws cloudformation deploy --template-file TEMPLATE_NAME --stack-name pi-lambda-es-bl-pr --parameter-overrides Account=inttra2 Environment=pr AccountId=642960533737 Application=bl LambdaRole=INTTRA2-LAMBDA-PR-BL-ES-STREAM CodeS3Bucket=inttra-deployment CodeS3Key=LAMBDA_CODE_PATH DynamoDbEnvironment=inttra2_prod ElasticsearchDomainEndpoint=https://search-inttra2-pr-es-bk-search-6nhi46jgay2sgapy6yksq732jq.us-east-1.es.amazonaws.com TableStreamSNSTopic=arn:aws:sns:us-east-1:642960533737:inttra2_pr_sns_pi_bl --no-fail-on-empty-changeset


aws cloudformation deploy --template-file TEMPLATE_NAME --stack-name pi-lambda-es-si-pr --parameter-overrides Account=inttra2
Environment=pr AccountId=642960533737 Application=si LambdaRole=INTTRA2-LAMBDA-PR-SI-SEARCH CodeS3Bucket=inttra2-software
DynamoDbEnvironment=inttra2_prod
ElasticsearchDomainEndpoint=https://search-inttra2-pr-es-bk-search-6nhi46jgay2sgapy6yksq732jq.us-east-1.es.amazonaws.com
TableStreamSNSTopic=arn:aws:sns:us-east-1:642960533737:inttra2_pr_sns_pi_si --no-fail-on-empty-changeset