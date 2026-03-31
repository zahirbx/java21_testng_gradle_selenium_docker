FROM gradle:9.0.0-jdk21

WORKDIR /workspace

COPY build.gradle ./
COPY settings.gradle ./
COPY src ./src

RUN gradle --no-daemon testClasses

CMD ["gradle", "--no-daemon", "test"]

