FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .
COPY gestor-clientes/pom.xml gestor-clientes/pom.xml
COPY gestor-cuentas/pom.xml gestor-cuentas/pom.xml
COPY gestor-clientes/src gestor-clientes/src

RUN mvn -B -pl gestor-clientes -am clean package

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system app && useradd --system --gid app app

COPY --from=build /workspace/gestor-clientes/target/gestor-clientes-0.0.1-SNAPSHOT.jar app.jar

USER app

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
