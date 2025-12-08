# Visibility Watermill Inbound Processor

A Dropwizard-based microservice that processes inbound messages from the e2open Watermill platform. This service handles container visibility events, cargo visibility subscription responses, and Shippeo premium tracking events from SQS queues.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Building the Application](#building-the-application)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [Message Processors](#message-processors)
- [API & Integration](#api--integration)
- [Deployment](#deployment)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [Support & Contact](#support--contact)
- [License](#license)

---

## Overview

The **Visibility Watermill Inbound Processor** is a multi-tenant, event-driven microservice that:
- Consumes messages from AWS SQS queues containing Watermill events
- Processes multiple message types using a pluggable processor architecture
- Validates and persists container tracking events to DynamoDB
- Manages cargo visibility subscription lifecycle updates
- Integrates with premium visibility providers (Shippeo)
- Provides comprehensive event logging and monitoring

### Key Responsibilities

1. **Message Consumption**: Read messages from SQS queues based on message type
2. **S3 Integration**: Retrieve message payloads from S3 workspace buckets
3. **Message Routing**: Route messages to appropriate processors based on type
4. **Data Validation**: Validate container events and subscriptions
5. **Persistence**: Store processed data in DynamoDB
6. **Participant Resolution**: Resolve network participant information
7. **Event Logging**: Track processing status and errors

---

## Architecture

```
┌─────────────────┐
│   SQS Queues    │
│  (Per Message   │
│   Type)         │
└────────┬────────┘
         │
         ▼
┌────────────────────────────────────────┐
│  Visibility WM Inbound Processor       │
│                                        │
│  ┌──────────────────────────────────┐ │
│  │  WMEventProcessor (Orchestrator) │ │
│  └──────────┬───────────────────────┘ │
│             │                          │
│  ┌──────────▼───────────────────────┐ │
│  │  MessageTypeProcessor (Route)    │ │
│  └──────────┬───────────────────────┘ │
│             │                          │
│  ┌──────────▼───────────────────────┐ │
│  │  Specific Processors:            │ │
│  │  - ShippeoContainerEvent         │ │
│  │  - CargoVisibilitySubscription   │ │
│  │  - CargoVisibilityEvent          │ │
│  └──────────┬───────────────────────┘ │
│             │                          │
│  ┌──────────▼───────────────────────┐ │
│  │  Validators & DAOs               │ │
│  └──────────┬───────────────────────┘ │
└─────────────┼────────────────────────┘
              │
     ┌────────▼────────┐
     │   DynamoDB      │
     │  - ContainerEvent│
     │  - Subscriptions│
     └─────────────────┘
```

---

## Features

### Core Features

- ✅ **Multi-Message Type Processing**: Pluggable architecture for different message types
- ✅ **SQS Integration**: Configurable queue consumption with retry mechanisms
- ✅ **S3 Workspace**: Retrieve large payloads from S3 buckets
- ✅ **DynamoDB Persistence**: Store container events and subscriptions
- ✅ **Participant Resolution**: Network service integration for participant mapping
- ✅ **Event Validation**: Schema validation for container events
- ✅ **Premium Provider Support**: Shippeo and other premium tracking providers
- ✅ **Multi-Environment**: INT, QA, CVT, PROD configurations
- ✅ **Health Checks**: Dropwizard admin endpoints
- ✅ **Comprehensive Logging**: Event tracking and error handling

### Supported Message Types

1. **ShippeoContainerEvent** - Premium container tracking events from Shippeo
2. **CargoVisibilitySubscription** - Subscription approval/rejection responses
3. **CargoVisibilityEvent** - Container visibility event updates (placeholder)

---

## Technology Stack

### Core Technologies

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Java | 17 |
| **Framework** | Dropwizard | Latest |
| **Build Tool** | Maven | 3.x |
| **Queue** | AWS SQS | |
| **Database** | AWS DynamoDB | |
| **Object Storage** | AWS S3 | |
| **Dependency Injection** | Google Guice | |

### Key Dependencies

```xml
- dropwizard-core (Web framework)
- aws-java-sdk (AWS services)
- jackson (JSON processing)
- lombok (Code generation)
- guice (Dependency injection)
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

- SQS queues (one per message type processor)
- DynamoDB tables:
  - Container Events table
  - Cargo Visibility Subscriptions table
- S3 bucket for workspace files
- IAM role with permissions for SQS, DynamoDB, S3

### Module Dependencies

- `visibility-inbound` - Core visibility processing module
- `visibility-commons` - Shared utilities and models
- `commons` - INTTRA Mercury commons library

---

## Building the Application

### Standard Build

```bash
mvn clean package -P mercury-commons -pl visibility/visibility-wm-inbound-processor -am
```

## Configuration

### Configuration Files

Three separate configuration files for different processor types:

- `conf/<env>/shippeo-events-processor.yaml` - Shippeo container events
- `conf/<env>/cargo-visibility-subscription-processor.yaml` - Subscription responses
- `conf/<env>/cargo-visibility-events-processor.yaml` - Cargo visibility events

### IDE Configuration (IntelliJ IDEA)

**Main Class**: `com.inttra.mercury.visibility.wm.VisibilityWMEventApplication`

**Program Arguments**: `server conf/int/shippeo-events-processor.yaml`

**VM Options**: 
```
-Xmx2g -Xms512m
-Dfile.encoding=UTF-8
```

---

## Message Processors

### 1. ShippeoContainerEventProcessor

Processes container tracking events from Shippeo premium provider.

**Features**:
- Resolves Shippeo agency ID to INTTRA company ID
- Validates container event schema
- Persists to DynamoDB container events table
- Maps recipients using network participant service

**Message Type**: `SHIPPEO_CONTAINER_EVENT`

**Input**: `ContainerEventSubmission` JSON

**Example**:
```json
{
  "provider": "SHIPPEO",
  "recipients": ["agency123"],
  "containerNumber": "ABCD1234567",
  "events": [
    {
      "eventType": "GATE_IN",
      "location": "USNYC",
      "timestamp": "2026-01-16T10:00:00Z"
    }
  ]
}
```

### 2. CargoVisibilitySubscriptionProcessor

Processes subscription approval/rejection responses from Watermill.

**Features**:
- Updates subscription state (APPROVED/REJECTED)
- Records response reasons
- Updates subscription reference
- Tracks modification timestamps

**Message Type**: `CARGO_VISIBILITY_SUBSCRIPTION`

**Input**: `CargoVisibilitySubscriptionResponse` JSON

**Example**:
```json
{
  "clientReference": "carrier123#booking456",
  "subscriptionReference": "sub-789",
  "type": "MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED",
  "responseReason": "",
  "references": [
    {
      "referenceType": "REFERENCE_TYPE_CARRIER_BOOKING_NUMBER",
      "referenceValue": "booking456"
    }
  ]
}
```

### 3. CargoVisibilityEventProcessor

Placeholder processor for cargo visibility events (not yet implemented).

**Message Type**: `CARGO_VISIBILITY_EVENT`

---

## API & Integration

### SQS Message Format

All SQS messages follow this metadata structure:

```json
{
  "messageId": "uuid",
  "workflowId": "uuid",
  "rootWorkflowId": "uuid",
  "bucket": "workspace-bucket-name",
  "fileName": "path/to/payload.json",
  "component": "processor-component-name",
  "projections": {
    "messageType": "SHIPPEO_CONTAINER_EVENT"
  }
}
```

The actual payload is stored in S3 at `bucket/fileName`.

### DynamoDB Schema

#### CargoVisibilitySubscription Table

**Table Name**: `{environment}_CargoVisibilitySubscription`

**Keys**:
- `hashKey` (String) - Partition key: `{carrierIntttraId}#{carrierBookingNumber}`
- `primaryKey` (String) - Sort key: Subscription reference

**Attributes**:
- `messageId`: Message identifier
- `subscriptionReference`: Watermill subscription ID
- `state`: SUBMITTED, APPROVED, REJECTED, CANCELLED
- `responseReason`: Rejection reason if applicable
- `modifiedOn`: Last update timestamp

#### Container Events Table

Managed by `visibility-inbound` module.

---

## Deployment

### Deployment Configurations

The service can be deployed with different configurations:

1. **Shippeo Events Processor** - Processes Shippeo container events
2. **Cargo Visibility Subscription Processor** - Processes subscription responses
3. **Cargo Visibility Events Processor** - Processes cargo visibility events

Each configuration runs as a separate ECS service with its own SQS queue.

### AWS Deployment

```bash
# Build Docker image
docker build -t visibility-wm-inbound:latest .

# Push to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <account>.dkr.ecr.us-east-1.amazonaws.com
docker tag visibility-wm-inbound:latest <account>.dkr.ecr.us-east-1.amazonaws.com/visibility-wm-inbound:latest
docker push <account>.dkr.ecr.us-east-1.amazonaws.com/visibility-wm-inbound:latest

# Update ECS service
aws ecs update-service --cluster mercury-services --service visibility-wm-inbound-shippeo --force-new-deployment
```

### CI/CD Pipeline

- **Build**: `build.sh` or `build_pr.sh`
- **Test**: Maven Surefire
- **Code Quality**: SonarQube analysis
- **Artifact**: Shaded JAR with all dependencies
- **Deployment**: ECS task definition update
- **Build Job**: https://inttra-ci.dev.e2open.com/job/VisibilityWMInboundProcessor_Build/
- **Deployment Job Shippeo Processor**: https://inttra-ci.dev.e2open.com/job/CargoVisibilityEventsProcessor_Deploy/
- **Deployment Job Cargo Visibility Subscription Processor**: https://inttra-ci.dev.e2open.com/job/CargoVisibilitySubscriptionProcessor_Deploy/
- **Deployment Job Cargo Visibility Events Processor**:	https://inttra-ci.dev.e2open.com/job/VisibilityWMInboundProcessor_Deploy/
                       
### Environment Promotion

```
INT → QA → CVT → PROD
```

---

## Troubleshooting

### Common Issues

#### 1. SQS Message Not Processing

**Symptom**: Messages remain in SQS queue

**Solution**:
- Check if processor is enabled in configuration
- Verify SQS queue URL is correct
- Check visibility timeout is sufficient
- Review CloudWatch logs for exceptions
- Verify IAM permissions for SQS

#### 2. S3 Access Errors

**Symptom**: `AccessDenied` when reading from S3

**Solution**:
- Verify IAM role has S3 read permissions
- Check bucket name in message metadata
- Ensure file exists at specified path
- Verify region configuration

#### 3. DynamoDB Mapping Errors

**Symptom**: `DynamoDBMappingException` during save/load

**Solution**:
- Check DynamoDB table exists
- Verify table name matches environment
- Ensure model annotations are correct
- Check for unsupported data types

#### 4. Participant Resolution Failures

**Symptom**: Cannot resolve Shippeo agency to company ID

**Solution**:
- Verify network participant service is accessible
- Check premium event provider configuration
- Ensure owner network participant ID is correct
- Verify authentication credentials

#### 5. Message Processing Timeout

**Symptom**: SQS visibility timeout expiring before processing completes

**Solution**:
- Increase visibility timeout in configuration
- Check for slow external service calls
- Review thread pool configuration
- Optimize database queries

## Contributing

### Code Style

- Follow Java code conventions
- Use Lombok for boilerplate reduction
- Write comprehensive JavaDocs for public APIs
- Keep methods focused and testable
- Use specific imports (no wildcard imports)

### Pull Request Process

1. Create feature branch from `develop`
2. Write/update tests for new functionality
3. Ensure all tests pass: `mvn clean test`
4. Run code quality checks
5. Update documentation if needed
6. Submit PR with clear description

### Adding New Message Processors

To add support for a new message type:

1. Create enum entry in `WatermillMessageType`
2. Implement `MessageTypeProcessor` interface
3. Register processor in Guice module
4. Add configuration for new processor
5. Create corresponding SQS queue
6. Write unit tests

**Example**:
```java
@Slf4j
public class NewMessageProcessor implements MessageTypeProcessor {
    
    @Inject
    public NewMessageProcessor(/* dependencies */) {
        // Initialize
    }
    
    @Override
    public Map<String, String> transformAndProcess(String payload, MetaData metaData) throws Exception {
        // Process message
        Map<String, String> tokens = new HashMap<>();
        // ... processing logic ...
        return tokens;
    }
    
    @Override
    public WatermillMessageType getMessageType() {
        return WatermillMessageType.NEW_MESSAGE_TYPE;
    }
}
```

---

## Support & Contact

For issues, questions, or contributions:

- **Team**: Mercury Services / Ocean Logistics Visibility
- **Repository**: mercury-services
- **Module**: visibility/visibility-wm-inbound-processor
- **Issue Tracker**: JIRA (ION project)

---

## License

Copyright © 2026 E2open. All rights reserved.

This software is proprietary and confidential. Unauthorized copying, distribution, or use is strictly prohibited.

---

---

**Last Updated**: January 16, 2026

