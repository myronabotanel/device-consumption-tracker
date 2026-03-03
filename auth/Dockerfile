FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /auth/pom.xml
WORKDIR /auth
RUN mvn dependency:go-offline
COPY ./src/ /auth/src
WORKDIR /auth
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=build /auth/target/*.jar ./auth.jar
EXPOSE 8080
CMD ["java", "-jar", "auth.jar"]
