FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /device/pom.xml
WORKDIR /device
RUN mvn dependency:go-offline
COPY ./src/ /device/src
WORKDIR /device
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=build /device/target/demo-0.0.1-SNAPSHOT.jar ./device.jar
EXPOSE 8080
CMD ["java", "-jar", "device.jar"]
