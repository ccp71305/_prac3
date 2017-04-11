# Mercury Platform
This repository will house all of the new Apps & Platform Server side code. mercury-javascript-client is the client 
repo counterpart to this.  

Currently this includes:
- Network Services
- Ocean Schedules

<b>Note:</b> Appian Way resides in its own repo.

## Develop

This repository is organized around apps and feature projects (maven). The top level contains units of code that serve a 
cohesive business or technical function. Each project may be dependent on one or more other projects. Though care must be taken not to indroduce any
cyclic dependencies that could make build and change management difficult. A future todo will be introduce tools to enforce this automatically. 

Here's an example of a service:

```text
IntegrationProfile
|__src/main/java
|  |__integrationprofile
|     |__service
|     |__model
|     |__persistence
|__src/main/java
|  |__integrationprofileformat
|     |__service
|     |__model
|     |__persistence
|__src/main/java
|  |__message
|     |__service
|     |__model
|     |__persistence

```

Project Dependencies:

Currently the platform server pulls in all services and deploys as a single binary. This will change as we build our first app
Ocean Schedules which will need to pull in its own dependencies and potentially be deployed as a separate binary. 


```text
server --> integrationprofile  --> commons
       --> networkparticipant
       --> geography
```

#### Requirements

- Java 1.8 (Oracle / Open)
- Maven 3.0
- Docker (Optional)
- Intellij
- Git

#### IDE

Pull the repo from git into you local directory. 

In Intellij File -> New Project -> Import project from external model -> Maven Project

Check off `Search for projects recursively`

#### Gitflow

We're following a modified gitflow with `develop` as the forward development branch
and `master` as the most recent release. See the confluence page for more details:

## Build

Top level POM run all tests and build all projects to produce binaries as specified.

```text
mvn package 
```

Individual projects can be built during testing

```text
mvn package -pl commons,integrationprofile...
```

Note: Tests marked with @Category(IntegrationTests.class) will be skipped by default. They are enabled in Jenkins
but can be run locally with the following command:

```text
mvn verify
```
Most tests will need external resources such as AWS S3 or Aurora DB that will need to be present in order for the IntegrationTests to 
run. Please consult the tests to setup correctly. 

The network services use an embedded mysql instance by default. If you choose to run your own local instance you will need
to provide an config file located under the test/resources of each project as well as initialize the database with the appropriate structures
and data. 
    
## Run 
#### Executable Jar

An executable jar is placed in the server/target directory and can be executed without any dependencies

```text
java -jar server/target/server-1.0-shaded.jar
```
TODO: Ocean Schedules, Configuration

#### Docker
TODO

