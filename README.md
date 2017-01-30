# network-participant-service

##Example:

Use Postman:

GET

http://localhost:8080/network-participant/fd171e1a-0a61-4b07-ae9f-74856024cd7c

##Building (or modify buildit.bat for your environment)

cd C:\Users\jge001\Documents\GitHub\Network-Participant-Web-Service

mvn compile

mvn package

##Running (or modify runit.bat for your environment)

cd C:\Users\jge001\Documents\GitHub\Network-Participant-Web-Service\target

java -jar network-participant-web-service-1.0-SNAPSHOT.jar server

