# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy Maven settings for Aliyun mirror
COPY settings.xml /usr/share/maven/conf/settings.xml

# Cache dependencies first
COPY pom.xml .
RUN mvn -s /usr/share/maven/conf/settings.xml dependency:go-offline -B

# Copy source and build
COPY src ./src
RUN mvn -s /usr/share/maven/conf/settings.xml package -DskipTests -B

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8538
ENTRYPOINT ["java", "-jar", "app.jar"]
