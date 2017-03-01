FROM openjdk:8

ADD target/integration-profile-web-service-1.0-SNAPSHOT.jar /data/integration-profile-web-service-1.0-SNAPSHOT.jar

ADD sample.yaml /data/sample.yaml

CMD java -jar /data/integration-profile-web-service-1.0-SNAPSHOT.jar server /data/sample.yaml

EXPOSE 8080