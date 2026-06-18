FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY mvnw.cmd mvnw ./
COPY .mvn .mvn
COPY pom.xml .
RUN chmod +x mvnw || true
# Download dependencies
RUN ./mvnw dependency:go-offline -B 2>/dev/null || mvn dependency:go-offline -B 2>/dev/null || true
COPY src ./src
RUN ./mvnw package -DskipTests -B 2>/dev/null || mvn package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/starter-api-java-1.0.0.jar app.jar
RUN mkdir -p storage/photos
EXPOSE 8000
ENTRYPOINT ["java", "-jar", "app.jar"]
