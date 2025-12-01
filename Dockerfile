FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /workspace

#DEPENDENCIAS
COPY pom.xml .
RUN mvn -B -f pom.xml dependency:go-offline

#RESTO DE ARCHIVOS
COPY src ./src
RUN mvn -B -DskipTests clean package

FROM eclipse-temurin:21-jre
WORKDIR /app

ENV JAVA_OPTS=""
ENV PORT=8085

COPY --from=builder /workspace/target/*.jar app.jar
EXPOSE 8085

CMD ["sh", "-c", "java ${JAVA_OPTS} -Dserver.port= ${PORT:8085} -jar app.jar" ]