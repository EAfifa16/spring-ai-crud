
# ============================================================
# STAGE 1: BUILD THE SPRING BOOT APPLICATION
# ============================================================

# FROM: Specifies the base Docker image.
# Maven 3.9 and Java 17 JDK are required to compile our project.
# AS build: Assigns the name "build" to this stage.
FROM maven:3.9-eclipse-temurin-17 AS build

# WORKDIR: Creates and sets /app as the working directory.
# All following relative paths will be based on this directory.
WORKDIR /app

# COPY: Copies the Maven project configuration into the container.
# pom.xml contains project details, dependencies and build configuration.
COPY pom.xml .

# Copies Maven Wrapper configuration.
# This contains settings required by the Maven Wrapper.
COPY .mvn .mvn

# Copies the Maven Wrapper script into the container.
# We use this script to execute Maven commands.
COPY mvnw .

# RUN: Executes a command while building the Docker image.
# chmod +x gives the Maven Wrapper executable permission.
# This is required to execute ./mvnw on Linux.
RUN chmod +x mvnw

# ------------------------------------------------------------
# DEPENDENCY CACHING
# ------------------------------------------------------------

# Downloads project dependencies before copying Java source code.
# dependency:go-offline downloads dependencies and plugins required
# for the Maven build wherever possible.
#
# Docker can reuse this layer if pom.xml and Maven configuration
# remain unchanged.
#
# If only Java source code changes, Maven dependencies need not
# be downloaded again.
RUN ./mvnw -B dependency:go-offline

# Copies the application source code into the container.
# This includes Java classes, resources and test source files.
# This is intentionally placed after dependency downloading
# to improve Docker layer caching.
COPY src ./src

# Builds the Spring Boot application.
# -B              : Runs Maven in batch mode (non-interactive).
# clean           : Removes previous build output.
# package         : Compiles and packages the application into a JAR.
# -DskipTests     : Skips test execution during Docker image creation.
#                  Test execution is handled separately by GitHub Actions.
# Output is generated inside /app/target/.
RUN ./mvnw -B clean package -DskipTests


# ============================================================
# STAGE 2: RUN THE SPRING BOOT APPLICATION
# ============================================================

# Starts a new, clean stage using Java 17 JRE.
# JRE is sufficient because the application is already compiled.
# Maven and the JDK are not required to run the generated JAR.
FROM eclipse-temurin:17-jre

# Sets /app as the working directory in the runtime container.
WORKDIR /app

# Copies the generated JAR from Stage 1 into Stage 2.
# --from=build : Refers to the first stage named "build".
# /app/target/*.jar : Finds the generated JAR file.
# app.jar : Renames the copied JAR to app.jar.
COPY --from=build /app/target/*.jar app.jar

# Documents that the Spring Boot application listens on port 8001.
# This does not publish the port to the host machine.
# Port mapping is configured when starting the container.
EXPOSE 8001

# ENTRYPOINT: Defines the command executed when the container starts.
# java -jar app.jar starts our Spring Boot application.
ENTRYPOINT ["java", "-jar", "app.jar"]
