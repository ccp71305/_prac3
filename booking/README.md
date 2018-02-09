# Local Mercury Services Setup

Do this first. Run all commands from the root of the `mercury-services` checkout. Presumes you have Docker installed.

## MySQL Setup

From the network-services directory:

1. `docker pull mysql/mysql-server:5.6`

2. `docker run --name mysql-5.6 -e MYSQL_ROOT_HOST=172.17.0.1 -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -v $PWD/local/mysql:/var/lib/mysql -d mysql/mysql-server:5.6`

3. `docker exec -it mysql-5.6 bash`

4. `mysql -u root -p`

5. `create database Network character set UTF8`

6. (exit mysql and container shell)

7. Edit db-migration/src/main/resources/int.connection.properties and change the values of db.user and db.password to "root" and "yes"

8. `mvn -pl db-migration -am clean package` (necessary because the properties file is compiled into and read from the JAR)

9. `java -jar db-migration/target/db-migration-1.0.jar --env int --projects all`

10. Connect to MySQL again (`docker exec -it mysql-5.6 bash` then `mysql -u root -p`) and run the following statement:

```
use Network;

insert into Token values ('devtest@inttra.com', null, 100000, 'password', 'FixedTimeout', 2147483647, '2018-01-01 00:00:00', '2018-01-01 00:00:00', '{"userId":100000, "firstName":"Dev", "surName":"Test", "companyName":"INTTRA", "companyId":1000, "loginName":"CU2000","roles":["BOOKING_ADMIN", "NETWORK_USER"]}');
```

This will add booking admin rights to user 100000 for testing the API. This user is part of the data set loaded in step 9.

At this point you have a MySQL container that is reachable from the host machine via jdbc:mysql://localhost:3306/Network?characterEncoding=UTF-8
and that contains the "int" test data set.

## Network Services Setup

From the network-services directory:

1. Create network/server/conf/local.yaml as a copy of sample.yaml

2. Edit the database URL, user and password to match the MySQL setup above

3. `. alias.sh`

4. `netbuild`

5. `netrun`

At this point you have a running Jetty instance hosting network services that listening on port 8095.

# Booking Setup

## Basic

From the network-services directory:

1. mkdir local (this will be .gitignored). You can put files of local use there such as MySQL and DynamoDB data files

2. `mvn -pl booking -am clean package`

## DynamoDB Setup

0. Get the Dynamo container. 

- `aws ecr get-login`
- `docker pull 944131843519.dkr.ecr.us-west-2.amazonaws.com/d20tech/dynamodb-local`

1. `docker run --name dynamodb-local -p 8000:8000 -v $PWD/local/dynamodb:/var/lib/dynamodb -d  944131843519.dkr.ecr.us-west-2.amazonaws.com/d20tech/dynamodb-local`

2. `mvn -pl booking -am clean package`

3. Create a configuration file named `conf/local.yaml` as `cp conf/sample.yaml conf/local.yaml`

4. Edit this file and uncomment the regionEndpoint and signingRegion properties. Change the environment string to "local"

5. `java -jar java -cp booking/target/booking-1.0.jar create-tables conf/local.yaml`

At any time you can drop your DynamoDB tables via `java -jar java -cp booking/target/booking-1.0.jar delete-tables conf/local.yaml`

## Running the server

`java -jar booking/target/booking-1.0.jar server booking/conf/local.yaml`

## Integration Tests

The integration tests can be run with the command:

`mvn -DbookingConfig=conf/local.yaml -pl booking -am clean verify`
