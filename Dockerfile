FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

FROM eclipse-temurin:17-jre
# create a system group and user (fixed id 1001), no home dir, no login shell
RUN groupadd --system --gid 1001 weekend \
 && useradd  --system --uid 1001 --gid weekend --no-create-home \
             --shell /usr/sbin/nologin weekend
WORKDIR /app
COPY --from=build --chown=weekend:weekend /app/target/weekendapp.jar app.jar
USER 1001:1001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]