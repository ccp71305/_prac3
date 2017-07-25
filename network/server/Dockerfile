FROM openjdk:8

ADD target/network-services-1.0.jar /app/network-services.jar

ADD conf/local/config.yaml /app/config.yaml

CMD java -jar /app/network-services.jar server /app/config.yaml

EXPOSE 8080 8081
