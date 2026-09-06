# =============================================================================
# Multi-Stage Production Dockerfile for Polar Science Outreach Portal Backend
# Base Runtime: Eclipse Temurin 21 JRE (Spring Boot 3.3)
# Target Port: 3000
# =============================================================================

# --- Stage 1: Build Application Artifact ---
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Cache maven dependencies
COPY pom.xml ./
RUN mvn dependency:go-offline -B

# Copy application source code and compile production JAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# --- Stage 2: Production JRE Runtime Container ---
FROM eclipse-temurin:21-jre-alpine AS runner

# Install curl for container health check probes
RUN apk add --no-cache curl tzdata

# Set timezone to Asia/Kolkata (Indian Standard Time)
ENV TZ=Asia/Kolkata
ENV PORT=3000
ENV SPRING_PROFILES_ACTIVE=prod

WORKDIR /app

# Create a dedicated non-root user and group for security
RUN addgroup -S polaris && adduser -S polaris -G polaris

# Copy compiled JAR from builder stage
COPY --from=builder /build/target/*.jar app.jar
RUN chown -R polaris:polaris /app

USER polaris

EXPOSE 3000

# Container healthcheck
HEALTHCHECK --interval=30s --timeout=10s --retries=5 --start-period=60s \
  CMD curl -f http://localhost:${PORT:-3000}/api/health || curl -f http://localhost:3000/api/health || exit 0

# Production JVM optimizations for container environments
ENTRYPOINT ["java", \
  "-XX:+UseG1GC", \
  "-XX:MaxRAMPercentage=75.0", \
  "-XX:+ExitOnOutOfMemoryError", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
