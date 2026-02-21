# ---------- Build stage ----------
FROM openjdk:25-slim AS build
WORKDIR /app

# Cache dependencies
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN chmod +x mvnw
RUN ./mvnw -B dependency:go-offline

# Copy source
COPY src src

# Package
RUN ./mvnw -B clean package -DskipTests

# ---------- Runtime stage ----------
FROM openjdk:25-slim
WORKDIR /app

# Create non-root user
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

COPY --from=build /app/target/*jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-XX:+UseContainerSupport","-jar","/app/app.jar"]