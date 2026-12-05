FROM maven:3.10.0-eclipse-temurin-27 AS build
WORKDIR /src
COPY . .
RUN mvn -B -pl identity-service -am clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /src/identity-service/target/identity-service-*.jar app.jar
COPY --from=build /src/THIRD-PARTY-NOTICES.md /app/THIRD-PARTY-NOTICES.md
COPY --from=build /src/THIRD-PARTY-BACKEND.txt /app/THIRD-PARTY-BACKEND.txt
COPY --from=build /src/LICENSES /app/LICENSES
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
