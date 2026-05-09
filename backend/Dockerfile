FROM m.daocloud.io/docker.io/library/maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml ./
COPY settings.xml /usr/share/maven/ref/settings.xml
COPY src ./src
RUN mvn -q -s /usr/share/maven/ref/settings.xml -DskipTests package

FROM m.daocloud.io/docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
