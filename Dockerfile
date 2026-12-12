FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

COPY taskmanager/pom.xml taskmanager/mvnw ./
COPY taskmanager/.mvn .mvn
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY taskmanager/src ./src
RUN ./mvnw package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar
EXPOSE 8091

ENTRYPOINT ["java", "-jar", "app.jar"]
