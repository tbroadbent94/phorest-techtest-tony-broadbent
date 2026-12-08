FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

COPY src/ src/
RUN ./mvnw verify

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S fruitmachine && adduser -S fruitmachine -G fruitmachine

WORKDIR /app
COPY --from=build /workspace/target/fruitmachine-*.jar app.jar

USER fruitmachine:fruitmachine

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
