# network-participant-service

##Example:

Use Postman:

GET

http://localhost:8080/network-participant/fd171e1a-0a61-4b07-ae9f-74856024cd7c

##Installing MongoDB (Note: Unit tests will fail without MongoDB installed)

You must run a local [Mongo DB instance](https://docs.mongodb.com/manual/tutorial/install-mongodb-enterprise-on-windows/).
 1. Get the zip version.
 2. Create the directory `c:/data/db`.
 3. Go to the location of the installed bin (`C:\Program Files\MongoDB\Server\3.4\bin` on my computer),
    and run `mongod.exe`.


##Building (or modify buildit.bat for your environment)

`cd C:\Users\jge001\Documents\GitHub\Network-Participant-Web-Service`

`mvn compile`

`mvn package`

##Running (or modify runit.bat for your environment)

`cd C:\Users\jge001\Documents\GitHub\Network-Participant-Web-Service\target`

`java -jar network-participant-web-service-1.0-SNAPSHOT.jar server`

##Creating a Docker Image and Deploying

`cd C:\Users\jge001\Documents\GitHub\Network-Participant-Web-Service`

`docker build -t getzinj .`

##Running Docker Image

`docker run -p 8080:8080 getzinj`

## Running Postman to Docker Image

`docker-machine ip`

example result: "192.168.99.100"

http://192.168.99.100:8080/network-participant/fd171e1a-0a61-4b07-ae9f-74856024cd9a