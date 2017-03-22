FROM openjdk:8

ADD target/network-participant-web-service-1.0-SNAPSHOT.jar /app/network-participant-web-service-1.0-SNAPSHOT.jar

ADD sample.yaml /app/sample.yaml

CMD java -jar /app/network-participant-web-service-1.0-SNAPSHOT.jar server /app/sample.yaml

EXPOSE 8080 8081