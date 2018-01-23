# Mercury Services Setup

## Basic

From the network-services directory:

1. mkdir local (this will be .gitignored). You can put files of local use there such as MySQL and DynamoDB data files

## MySQL Setup

From the network-services directory:

1. `docker pull mysql/mysql-server:5.6`

2. `docker run --name mysql-5.6 -e MYSQL_ROOT_HOST=172.17.0.1 -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -v $PWD/local/mysql:/var/lib/mysql -d mysql/mysql-server:5.6`

3. `docker exec -it mysql-5.6 bash`

4. `mysql -u root -p`

5. `create database Network character set UTF8`

6. (exit shell)

7. Edit db-migration/src/main/resources/int.connection.properties and change the values of db.user and db.password to "root" and "yes"

8. `mvn -pl db-migration -am clean package` (necessary because the properties file is compiled into and read from the JAR)

9. `java -jar db-migration/target/db-migration-1.0.jar --env int --projects all`

This will create a MySQL container that is reachable from the host machine via jdbc:mysql://localhost:3306/Network?characterEncoding=UTF-8
and that contains the "int" test data set

## Network Services Setup

From the network-services directory:

1. Create network/server/conf/local.yaml as a copy of sample.yaml

2. Edit the database URL, user and password to match the MySQL setup

3. `. alias.sh`

4. `netrun`

5. Connect to MySQL (`docker exec -it mysql-5.6 bash` then `mysql -u root -p`) and run the following statements:

```
INSERT INTO Network.Token
(accessToken, clientId, userId, grantType, tokenExpiryType, tokenTTL, tokenGeneratedUtc, tokenLastAccessUtc, userDetails)
VALUES('CAM_APP:4fc8f457fd7fc0f6', 'CAM_APP', 0, 'password', 'InactivityTimeout', 1200, '2017-10-12 21:05:30.000', '2017-10-12 21:17:22.000', '{"userId":802287,"firstName":"Dev","surName":"Test","companyName":"INTTRA","companyId":1000,"loginName":"CU2000","roles":["CARRIER_WEB_BL_RECALL_USER_ROLE","SHARE_USER_ROLE","CUSTOMER_WEB_BL_SHARE_USER","VGM_VIEWER","PLATINUM_BOOKING_USER","EINVOICE_TRANSACION_HISTORY_VIEWER_USER","BUSINESS_RULE_VIEWER_USER","CUSTOMER_PARENT_CHILD_ADMIN","CONTAINER_MGT_ADMIN_ROLE","CARRIER_WEB_BL_INTERACTIVE_USER_ROLE","CUSTOMER_WEB_BL_APPROVAL_USER","BILLING_FINANCE_ROLE","EINVOICE_DISPUTE_SUBMISSION_USER","BUSINESS_RULE_MANAGER_USER","OS_PREMIUM_USER","CARRIER_SUPER_USER","CUSTOMER_WEB_BL_EDIT_USER","SHIPPING_INSTRUCTIONS_USER","CUSTOMER_WEB_BL_VIEW_USER","CUSTOMER_SECURITY_ADMINISTRATOR","REPORTS_USER","EINVOICE_AUTOMATCH_MANUAL_PROCESS_USER","CONTAINER_MGT_VIEW_ROLE","EINVOICE_DISPUTE_RESPONSE_USER","BOOKING_USER","EINVOICE_DISPUTE_VIEWER_USER","CARRIER_STAFF","EINVOICE_VIEWER_USER","TRACK_AND_TRACE_USER","VGM_CREATOR","CONTAINER_MGT_UPDATE_ROLE","CARRIER_SECURITY_ADMINISTRATOR","CARRIER_WEB_BL_UPLOAD_USER_ROLE"]}');

update Token set tokenExpiryType = 'FixedTimeout';

update Token set tokenTTL = 1234123412341234;

update Token set grantType = 'client_credentials';
```

# DynamoDB Setup

0. Get the Dynamo container. 

- `aws ecr get-login`
- `docker pull 944131843519.dkr.ecr.us-west-2.amazonaws.com/d20tech/dynamodb-local`

1. `docker run --name dynamodb-local -p 8000:8000 -v $PWD/local/dynamodb:/var/lib/dynamodb -d  944131843519.dkr.ecr.us-west-2.amazonaws.com/d20tech/dynamodb-local`

2. `mvn -pl booking -am clean package`

3. Create a configuration file named `conf/local.yaml` as `cp conf/sample.yaml conf/local.yaml`

4. Edit this file and uncomment the regionEndpoint and signingRegion properties. Change the environment string to "local"

5. `java -jar java -cp booking/target/booking-1.0.jar create-tables conf/local.yaml`

At any time you can drop your DynamoDB tables via `java -jar java -cp booking/target/booking-1.0.jar delete-tables conf/local.yaml`

# Integration Test Configuration

If the system properties `regionEndpoint`, `signingRegion` and `environment` are set, the integration tests will use these to talk to a local Dynamo. Otherwise the AWS client will configure itself using its default behaviors.

The integration tests can be run with the command:

`mvn -DregionEndpoint=http://localhost:8000 -DsigningRegion=us-west-2 -Denvironment=local -pl booking -am clean verify`

