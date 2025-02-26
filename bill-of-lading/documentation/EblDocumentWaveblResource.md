# EblDocumentWaveblResource

The `EblDocumentWaveblResource` class is a RESTful resource that handles incoming and outgoing EBL (Electronic Bill of Lading) documents for the WaveBL provider. It provides endpoints for retrieving a LightWave URL and processing incoming and outgoing title documents.

## Endpoints

### Get LightWave URL

**GET** `/ebl/wavebl/actionpage/{id}`

- **Roles Allowed**: `EBL_ACTION_USER`, `NETWORK_ADMIN`, `COMPANY_USER_ADMIN`, `800020`
- **Path Parameters**:
    - `id` (String): The ID of the action page.
- **Response**: Returns the LightWave URL for the specified action page ID.

### Incoming Title Document

**POST** `/ebl/wavebl/incomingTitleDocument`

- **Roles Allowed**: `EBL_TRANSACT`, `NETWORK_ADMIN`
- **Request Body**: JSON representation of `TitleDocumentSummaryADto`.
- **Response**: Saves the incoming title document and returns an HTTP 200 OK response.

### Outgoing Title Document

**POST** `/ebl/wavebl/outgoingTitleDocument`

- **Roles Allowed**: `EBL_TRANSACT`, `NETWORK_ADMIN`
- **Request Body**: JSON representation of `TitleDocumentSummaryADto`.
- **Response**: Saves the outgoing title document and returns an HTTP 200 OK response.

## Methods

### Constructor

```java
public EblDocumentWaveblResource(WaveblDocumentService waveblDocumentService)
```

- **Parameters**:
    - `waveblDocumentService` (WaveblDocumentService): The service used to handle EBL document operations.

### getLightWaveUrl

```java
public String getLightWaveUrl(@Context SecurityContext sc, @PathParam("id") String id)
```

- **Parameters**:
    - `sc` (SecurityContext): The security context of the request.
    - `id` (String): The ID of the action page.
- **Returns**: The LightWave URL for the specified action page ID.

### incomingTitleDocument

```java
public Response incomingTitleDocument(@Context SecurityContext sc, String titleDocumentSummaryADtoJson)
```

- **Parameters**:
    - `sc` (SecurityContext): The security context of the request.
    - `titleDocumentSummaryADtoJson` (String): JSON representation of `TitleDocumentSummaryADto`.
- **Returns**: An HTTP 200 OK response.

### outgoingTitleDocument

```java
public Response outgoingTitleDocument(@Context SecurityContext sc, String titleDocumentSummaryADtoStr)
```

- **Parameters**:
    - `sc` (SecurityContext): The security context of the request.
    - `titleDocumentSummaryADtoStr` (String): JSON representation of `TitleDocumentSummaryADto`.
- **Returns**: An HTTP 200 OK response.

### validateDocument

```java
private void validateDocument(TitleDocumentSummaryADto titleDocumentSummaryADto)
```

- **Parameters**:
    - `titleDocumentSummaryADto` (TitleDocumentSummaryADto): The DTO containing the title document summary.
- **Throws**: `BadRequestException` if validation fails.

## Dependencies

- `WaveblDocumentService`: Service for handling EBL document operations.
- `JsonSupport`: Utility for JSON operations.
- `Audit`: Model for audit information.
- `TitleDocumentSummaryADto`: DTO for title document summary.
- `InttraPrincipal`: Model for authenticated user information.
- `User`: Model for user information.
- `SecurityContext`: Provides access to security-related information.

## Annotations

- `@Singleton`: Indicates that the resource is a singleton.
- `@Path`: Defines the base URI for the resource.
- `@Produces`: Specifies the media types that the resource can produce.
- `@Consumes`: Specifies the media types that the resource can consume.
- `@Slf4j`: Provides logging capabilities.
- `@RolesAllowed`: Specifies the roles allowed to access the resource or method.
- `@Context`: Injects context information.
- `@PathParam`: Binds a method parameter to a path parameter.

## Diagram

```plantuml
@startuml 
title " incomingTitleDocument/outgoingTitleDocument Endpoint"
start

group "Create New EblDocument"
    note right
        This section handles the creation of a new EblDocument instance
        and sets various fields such as user data, transaction metadata,
        references data, and status fields.
    end note
    :Create a new EblDocument instance;
    :Set user data, transaction metadata, references data, and status fields;

    group "Populating EBL Transaction Detail"
        note right
            This section populates the EBL transaction details by checking
            the Carrier SCAC and retrieving relevant information.
        end note
        :Populate EBL transaction details;
        if (Carrier SCAC is not null) then (yes)
            :Retrieve carrier network participant by SCAC code;
            :Get SI information by BL number;
            if (SI information found?) then (yes)
                :Populate EBL document from SI details;
            else (no)
                :Search for booking in Elasticsearch;
                if (Booking found?) then (yes)
                    :Populate EBL document from indexed booking;
                endif
            endif
        endif
    end group
end group

:Populate DynamoDB file fields;
:Save the document as a JSON file into S3;
:Save the document in the database;
:Attempt to save the document for ETL job in S3;

if (ETL job save successful?) then (yes)
    :Return the saved EblDocument;
else (no)
    :Log ETL Json S3 saving failed;
    :Return the saved EblDocument;
endif

stop
@enduml
```

## Explanation
