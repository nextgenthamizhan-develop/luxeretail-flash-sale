FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml pom.xml
COPY inventory-service/pom.xml inventory-service/pom.xml
COPY order-service/pom.xml order-service/pom.xml
COPY inventory-service/src inventory-service/src
RUN mvn -B -pl inventory-service -am package -DskipTests

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /build/inventory-service/target/inventory-service-1.0.0.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
