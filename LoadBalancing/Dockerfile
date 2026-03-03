FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /LoadBalancing/pom.xml
WORKDIR /LoadBalancing
RUN mvn dependency:go-offline
COPY ./src/ /LoadBalancing/src
WORKDIR /LoadBalancing
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /app
# JAR-ul generat de Maven/Spring Boot: LoadBalancing-0.0.1-SNAPSHOT.jar
COPY --from=build /LoadBalancing/target/LoadBalancing-0.0.1-SNAPSHOT.jar ./LoadBalancing.jar
EXPOSE 8080
CMD ["java", "-jar", "LoadBalancing.jar"]
