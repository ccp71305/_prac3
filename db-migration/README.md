# DB Migration

## Description
Database migration tool is dedicated to automate database changes across multiple instances.\
Solution is based on [Flyway](https://flywaydb.org/).\
All changes are attached to the codebase and their execution must be a part of the build\deploy process.\
To keep services independent we maintain several independent folders (src/main/resources/db/migration/*{service_name}*), for each of them will be created a separate tracking table 'migration_*{service_name}*''.

## How to run
There are possibilities to run it as a maven goal or as a java app using main class with arguments.

### Migration flow
1) If ```--projects``` contains ALL or NETWORK option - resolve the list of project names
2) For each project: 
    - Lookup scripts from db/migration/${project_name}/common
    - Lookup scripts from ```db/migration/${project_name}/${env}```
    - If env-specific folder was not found - lookup scripts from ```db/migration/${project_name}/fallback```
    - Execute all scripts incrementally respecting the versions

#### Directory layout

```
Directory structure:
/src/main/resources/
├── db/migration/${project_name}
|   ├── common
|   ├── ${env}
|   └── fallback
└── ${env}.connection.properties    
```

### Run using Maven:
- With real credentials:
```mvn clean compile exec:java@migrate -Dcmd="--projects all --env int"```

- With credentials from AWS param store:
```mvn clean compile exec:java@migrate -Dcmd="--projects all --env int"```

### Run main class:
Main class: com.inttra.mercury.db.migration.DbMigration

Arguments:

- With real credentials:
```--projects all --env int```

- With credentials from AWS param store:
```--projects all --env int```

## *projects* option
**projects** option can have multiple projects (services) separated by comma OR one of the aliases: 
- ALL - run migration for all available services
- NETWORK - run migration for all services

### Notes
If command line arguments are absent/incorrect - program will show usage reference for Main class execution