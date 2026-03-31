FROM maven:3.9.9-eclipse-temurin-21

WORKDIR /workspace

COPY pom.xml ./
COPY src ./src

RUN mvn -B -DskipTests dependency:go-offline

CMD ["mvn", "-B", "test"]

