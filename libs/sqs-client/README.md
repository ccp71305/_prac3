# SQS Client

This libary contains some classes to easily interface with AWS SQS.
* AWSConfig - AWS configuration only to be used in case a non-default endpoint is used
* SQSClientModule - Guice module


* MessagesHanlder - Interface to handle incoming messages
* QueueReactor - Polls messages from the queue
* QueueReactorFactory - Instantiates a QueueReactor when given a QueueConfig
* QueueConfig - Configuration for the QueueReactor


* SQSPickUpQueue - Polls messages from SQS manually
* SQSDropOffQueue - Pushes messages onto SQS
