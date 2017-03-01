# network-participant-service


Use Postman:

GET

http://localhost:8080/network-participant/fd171e1a-0a61-4b07-ae9f-74856024cd7c


You must run a local [Mongo DB instance](https://docs.mongodb.com/manual/tutorial/install-mongodb-enterprise-on-windows/).
 1. Get the zip version.
 2. Create the directory `c:/data/db`.
 3. Go to the location of the installed bin (`C:\Program Files\MongoDB\Server\3.4\bin` on my computer),
    and run `mongod.exe`.



`cd <project directory>`

`mvn compile`

`mvn package`


`cd <project directory>\target`

`java -jar integration-profile-web-service-1.0-SNAPSHOT.jar server`


`cd <project directory>`

`docker build -t getzinj .`


`docker run -p 8080:8080 getzinj`


`docker-machine ip`

example result: "192.168.99.100"

http://192.168.99.100:8080/network-participant/fd171e1a-0a61-4b07-ae9f-74856024cd9a