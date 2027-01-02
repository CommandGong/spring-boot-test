FROM maven:3-eclipse-temurin-17-noble AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /build/target/springboot-login-1.0.0.jar app.jar
ENV LOGGING_FILE_NAME=/tmp/springboot-login.log
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
