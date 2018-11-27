# SQS Client

This libary contains some classes to easily interface with AWS SQS.
* AWSEndpointConfig - AWS configuration only to be used in case a non-default endpoint is used (tests)
* SQSClientModule - Guice module to init AWS SQS Client


* QueueMessagesHandler - Interface to handle incoming messages
* QueueReactor - Polls messages from the queue
* QueueReactorFactory - Instantiates a QueueReactor when given a QueueConfig
* QueueConfig - Configuration for the QueueReactor (in commons)


* SQSPickUpQueue - Polls messages from SQS
* SQSDropOffQueue - Pushes messages onto SQS
