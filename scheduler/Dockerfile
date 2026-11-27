FROM openjdk:8-jdk-alpine

ENV SPRING_OUTPUT_ANSI_ENABLED=ALWAYS

VOLUME /tmp

COPY target/insight-schedule.jar app.jar
RUN sh -c 'touch /app.jar'

COPY  docker-entrypoint.sh /
ENTRYPOINT ["/docker-entrypoint.sh"]

