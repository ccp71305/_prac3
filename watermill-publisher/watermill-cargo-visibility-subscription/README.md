# Watermill Cargo Visibility Subscription Publisher

A microservice that publishes cargo visibility subscription events to the e2open Watermill platform via gRPC. This service processes booking-related messages from SQS queues and manages cargo visibility subscriptions for carriers and shippers.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Building the Application](#building-the-application)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API & Integration](#api--integration)
- [Deployment](#deployment)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [Support & Contact](#support--contact)
- [License](#license)
- [Version History](#version-history)

---

## Overview

The **Watermill Cargo Visibility Subscription Publisher** is a Dropwizard-based microservice that:
- Listens to SQS queues for booking-related messages from the Watermill workspace
- Transforms booking data into cargo visibility subscription requests
- Publishes subscription events to the e2open Watermill platform using gRPC
- Manages subscription lifecycle (create, update, cancel) in DynamoDB
- Handles carrier and shipper subscriptions with appropriate routing

### Key Responsibilities

1. **Message Processing**: Consume messages from SQS queues containing booking updates
2. **Data Transformation**: Convert booking details into Watermill subscription request format
3. **gRPC Publishing**: Send subscription requests to Watermill via secure gRPC channels
4. **State Management**: Track subscription state in DynamoDB
5. **Participant Resolution**: Resolve carrier and shipper information via network services
6. **Error Handling**: Manage retries, failures, and event logging

---

## Architecture

```
┌─────────────────┐
│   SQS Queue     │
│  (Workspace)    │
└────────┬────────┘
         │
         ▼
┌────────────────────────────────────┐
│  Watermill CVS Publisher Service   │
│                                    │
│  ┌──────────────────────────────┐ │
│  │  SQS Listener Manager        │ │
│  └──────────┬───────────────────┘ │
│             │                      │
│  ┌──────────▼───────────────────┐ │
│  │  Publisher Task              │ │
│  │  - Parse booking messages    │ │
│  │  - Enrich with participants  │ │
│  │  - Transform to proto        │ │
│  └──────────┬───────────────────┘ │
│             │                      │
│  ┌──────────▼───────────────────┐ │
│  │  gRPC Client                 │ │
│  │  - Auth via credentials      │ │
│  │  - Stream to Watermill       │ │
│  └──────────┬───────────────────┘ │
└─────────────┼────────────────────┘
              │
              ▼
     ┌────────────────┐
     │   Watermill    │
     │  (e2open CW)   │
     └────────────────┘
              │
     ┌────────▼────────┐
     │   DynamoDB      │
     │  Subscriptions  │
     └─────────────────┘
```

---

## Features

### Core Features

- ✅ **SQS Message Processing**: Asynchronous consumption of booking messages
- ✅ **gRPC Streaming**: Bidirectional streaming with Watermill platform
- ✅ **DynamoDB Integration**: Persistent storage of subscription state
- ✅ **AWS SSM Parameter Store**: Secure credential management
- ✅ **Network Service Integration**: Participant/carrier information resolution
- ✅ **Multi-Environment Support**: INT, QA, CVT, PROD configurations
- ✅ **Event Logging**: Comprehensive audit trail via EventLogHandler
- ✅ **Health Checks**: Dropwizard health monitoring
- ✅ **Metrics & Monitoring**: Built-in observability

### Subscription Management

- Create new cargo visibility subscriptions
- Update existing subscriptions (recipients, references)
- Cancel subscriptions
- Handle both INTTRA and CUSTOMER subscription sources
- Support for multiple transport legs and locations

---

## Technology Stack

### Core Technologies

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Java | 17 |
| **Framework** | Dropwizard | Latest |
| **Build Tool** | Maven | 3.x |
| **Messaging** | gRPC | (via protobuf) |
| **Queue** | AWS SQS | |
| **Database** | AWS DynamoDB | |
| **Object Storage** | AWS S3 | |
| **Config Management** | AWS SSM Parameter Store | |

### Key Dependencies

```xml
- com.google.inject (Dependency Injection)
- protobuf (gRPC protocol)
- aws-java-sdk (AWS services)
- lombok (Code generation)
- jackson (JSON processing)
- junit 5 (Testing)
- mockito (Mocking)
- assertj (Fluent assertions)
```

---

## Prerequisites

### Required Software

- **Java JDK 17** or higher
- **Maven 3.6+**
- **Docker** (optional, for local DynamoDB)
- **AWS CLI** (configured with appropriate credentials)

### AWS Resources

- SQS Queue for incoming messages
- SQS Queue for outgoing responses (pickup)
- DynamoDB table for subscriptions
- S3 bucket for workspace files
- SSM Parameter Store for secrets
- IAM role with appropriate permissions

---

## Building the Application

### Clean Build

```bash
mvn clean package -P mercury-commons -pl watermill-publisher/watermill-cargo-visibility-subscription -am
```

## Configuration

### Configuration Files

Configuration files are located in `conf/<env>/config.yaml`:

- `conf/int/config.yaml` - Integration environment
- `conf/qa/config.yaml` - QA environment
- `conf/cvt/config.yaml` - CVT environment
- `conf/prod/config.yaml` - Production environment

### Key Configuration Sections

#### Server Configuration

```yaml
server:
  type: default
  rootPath: /watermill-cargo-visibility-subscription
  applicationConnectors:
    - type: http
      port: 8090
  adminConnectors:
    - type: http
      port: 8091
```

#### Watermill Service Configuration

```yaml
watermillServiceConfig:
  host: watermill.staging.e2open.com
  port: 443
  tenant: INTTRA_INT
  ssmApiKeyPath: /inttra/int/watermill/api-key
  usePlainText: false
```

#### SQS Configuration

```yaml
sqsPickupConfig:
  queueUrl: https://sqs.us-east-1.amazonaws.com/123456789/watermill-cvs-pickup-int
  maxNumberOfMessages: 1
  waitTimeSeconds: 10
  visibilityTimeoutSeconds: 300
  deleteAfterProcessing: true

sqsInboundConfig:
  queueUrl: https://sqs.us-east-1.amazonaws.com/123456789/watermill-cvs-inbound-int
  maxNumberOfMessages: 1
  waitTimeSeconds: 20
  visibilityTimeoutSeconds: 900
  deleteAfterProcessing: true
```

#### DynamoDB Configuration

```yaml
dynamoDBConfig:
  environment: int
  regionEndpoint: https://dynamodb.us-east-1.amazonaws.com
  signingRegion: us-east-1
```

#### Network Services

```yaml
serviceDefinitions:
  - name: auth
    uri: https://api-alpha.inttra.com/auth
    clientId: 1000-85165
    clientSecret: ${awsps:/inttra/int/mercuryservices/partner-integration/authclientsecret}
  - name: network-participants
    uri: https://api-alpha.inttra.com/network/reference/participants
```

---

## Running the Application

### Local Development

#### 1. Start Local DynamoDB (Optional)

```bash
docker run -p 8000:8000 amazon/dynamodb-local
```

#### 2. Create DynamoDB Table

```bash
java -jar target/watermill-cargo-visibility-subscription-1.0.jar \
  create-table conf/int/config.yaml
```

#### 3. Run the Service

```bash
java -jar target/watermill-cargo-visibility-subscription-1.0.jar \
  server conf/int/config.yaml
```

#### 4. Verify Service is Running

```bash
curl http://localhost:8091/healthcheck
```

### IDE Configuration (IntelliJ IDEA)

**Main Class**: `com.inttra.mercury.cargo.visibility.WatermillCargoVisibilitySubscriptionPublisherApplication`

**Program Arguments**: `server conf/int/config.yaml`

**VM Options**: 
```
-Xmx2g -Xms512m
-Dfile.encoding=UTF-8
```

---

### Key Packages

- **config**: Application configuration and Guice dependency injection
- **dao**: Data access layer for DynamoDB operations
- **grpc**: gRPC client and authentication for Watermill communication
- **model**: Domain models and DTOs
- **networkservices**: Integration with INTTRA network services
- **task**: Core business logic for processing messages
- **util**: Utility classes for data transformation

---

## API & Integration

### gRPC API

The service publishes to the Watermill platform using gRPC:

**Service**: `PublisherService`
**Method**: `publishInboundMessages` (bidirectional streaming)

#### Request Message

```protobuf
message INTTRACWSubscriptionRequestChangeEvent {
  string messageId = 1;
  repeated CargowiseSubscription upserts = 2;
  repeated string deletes = 3;
}
```

#### Response Message

```protobuf
message INTTRACWSubscriptionResponseChangeEvent {
  string messageId = 1;
  repeated CargowiseSubscription subscriptions = 2;
}
```

### SQS Message Format

Input messages from SQS (workspace):

```json
{
  "messageId": "97b9a7bf-649e-4261-bc96-b2b24737cf4a",
  "workflowId": "e8210281-6865-4c12-9d00-fc2ad1690cb6",
  "rootWorkflowId": "b1b7539e-7406-486c-aced-06522e440350",
  "bucket": "inttra-int-workspace",
  "fileName": "b1b7539e-7406-486c-aced-06522e440350/e8210281-6865-4c12-9d00-fc2ad1690cb6",
  "component": "cargo-visibility-subscription-consumer",
  "projections": {
    "messageType": "CargoVisibilitySubscription"
  }
}
```

## Deployment

### AWS Deployment

The service is deployed on AWS ECS/Fargate:

1. **Build Docker Image**:
   ```bash
   docker build -t watermill-cvs-publisher:latest .
   ```

2. **Push to ECR**:
   ```bash
   aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <account>.dkr.ecr.us-east-1.amazonaws.com
   docker tag watermill-cvs-publisher:latest <account>.dkr.ecr.us-east-1.amazonaws.com/watermill-cvs-publisher:latest
   docker push <account>.dkr.ecr.us-east-1.amazonaws.com/watermill-cvs-publisher:latest
   ```

3. **Update ECS Service**:
   ```bash
   aws ecs update-service --cluster mercury-services --service watermill-cvs-publisher --force-new-deployment
   ```

### CI/CD Pipeline

The project uses:
- **Build**: `build.sh` or `build_pr.sh` for PR builds
- **Test**: Maven Surefire
- **Code Quality**: SonarQube analysis
- **Artifact**: JAR packaged with Maven Shade plugin
- **Deployment**: ECS task definition update
- Build Job : https://inttra-ci.dev.e2open.com/job/WatermillPublisherCargoVisibilitySubscription_Build/
- Deployment Job : https://inttra-ci.dev.e2open.com/job/CargoVisibilitySubscriptionProcessor_Deploy/

### Environment Promotion

```
INT → QA → CVT → PROD
```

Each environment has its own:
- SQS queues
- DynamoDB tables
- Watermill endpoints
- Configuration files

---

## Troubleshooting

### Common Issues

#### 1. gRPC Connection Failures

**Symptom**: `UNAVAILABLE: io exception` or `First received frame was not SETTINGS`

**Solution**:
- Verify Watermill endpoint is reachable
- Check API key in SSM Parameter Store
- Ensure port 443 is open for gRPC
- Validate TLS/SSL configuration

```bash
# Test connectivity
telnet watermill.staging.e2open.com 443
```

#### 2. SQS Message Processing Errors

**Symptom**: Messages remain in queue, not being consumed

**Solution**:
- Check SQS queue permissions
- Verify visibility timeout is sufficient
- Review CloudWatch logs for exceptions
- Check listener thread count

#### 3. DynamoDB Mapping Exceptions

**Symptom**: `DynamoDBMappingException: not supported; requires @DynamoDBTyped or @DynamoDBTypeConverted`

**Solution**:
- Ensure all model classes have proper DynamoDB annotations
- Add `@DynamoDBTypeConverted` for complex types
- Check nested objects have converters

#### 4. Authentication Failures

**Symptom**: `UNAUTHENTICATED` gRPC status

**Solution**:
- Verify API key in Parameter Store: `/inttra/{env}/watermill/api-key`
- Check API key expiration
- Ensure credentials are refreshed properly

#### 5. Out of Memory Errors

**Symptom**: `java.lang.OutOfMemoryError: Java heap space`

**Solution**:
- Increase JVM heap: `-Xmx2g`
- Review message size and processing
- Check for memory leaks in custom code

## Contributing

### Code Style

- Follow Java code conventions
- Use Lombok for boilerplate reduction
- Write comprehensive JavaDocs for public APIs
- Keep methods focused and testable
- No wildcard imports (use specific imports)

### Pull Request Process

1. Create feature branch from `develop`
2. Write/update tests for new functionality
3. Ensure all tests pass: `mvn clean test`
4. Run code quality checks: `mvn sonar:sonar`
5. Update documentation if needed
6. Submit PR with clear description

### Testing Requirements

- Unit test coverage > 80%
- All new code must have tests
- Integration tests for external dependencies
- Mock external services appropriately

---

## Support & Contact

For issues, questions, or contributions:

- **Team**: Mercury Services / Ocean Logistics
- **Repository**: mercury-services
- **Module**: watermill-publisher/watermill-cargo-visibility-subscription
- **Issue Tracker**: JIRA (ION project)

---

## License

Copyright © 2026 E2open. All rights reserved.

This software is proprietary and confidential. Unauthorized copying, distribution, or use is strictly prohibited.

---

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | 2026-01 | Initial release with gRPC integration |

---

**Last Updated**: January 16, 2026

