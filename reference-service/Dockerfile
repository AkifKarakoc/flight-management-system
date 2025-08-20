FROM mcr.microsoft.com/openjdk/jdk:17-ubuntu as builder

WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

RUN ./mvnw dependency:go-offline -B

COPY src src

RUN ./mvnw clean package -DskipTests

FROM mcr.microsoft.com/openjdk/jdk:17-ubuntu

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

RUN groupadd -r fmsuser && useradd -r -g fmsuser fmsuser

WORKDIR /app

COPY --from=builder /app/target/*.jar reference-service.jar

RUN chown -R fmsuser:fmsuser /app

USER fmsuser

EXPOSE 8081

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 CMD curl -f http://localhost:8081/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "-Djava.security.egd=file:/dev/./urandom", "reference-service.jar"]