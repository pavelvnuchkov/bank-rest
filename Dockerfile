FROM eclipse-temurin:17-jre-alpine
EXPOSE 8080
ADD target/Bank_REST-0.0.1-SNAPSHOT.jar bank_rest.jar
ENTRYPOINT ["java","-jar","/bank_rest.jar"]