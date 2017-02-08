FROM openjdk:8

ADD target/network-participant-web-service-1.0-SNAPSHOT.jar /data/network-participant-web-service-1.0-SNAPSHOT.jar

ADD sample.yaml /data/sample.yaml

CMD java -jar /data/network-participant-web-service-1.0-SNAPSHOT.jar server /data/sample.yaml

EXPOSE 8080 8081