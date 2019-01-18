aws cloudformation deploy
--template-file ./src/resources/cfscripts/AuthTokensDynamoStreamSNSLambda.json
--stack-name auth-dynamo-stream-sns
--parameter-overrides DynamoTable=inttra_int_auth_token Account=inttra Environment=int Application=auth StreamTriggerLambdaRole=INTTRA-LAMBDA-INT-AUTH-DDB-STREAM
