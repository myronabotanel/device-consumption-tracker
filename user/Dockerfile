FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /user/pom.xml
WORKDIR /user
RUN mvn dependency:go-offline
COPY ./src/ /user/src
WORKDIR /user
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=build /user/target/demo-0.0.1-SNAPSHOT.jar ./user.jar
EXPOSE 8080
CMD ["java", "-jar", "user.jar"]