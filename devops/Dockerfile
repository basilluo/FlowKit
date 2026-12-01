FROM openjdk:8-jre-alpine

ENV TZ=Asia/Shanghai
RUN ln -sf /dev/stdout /logs/flow-kit/stdout.log

WORKDIR /app
COPY flow-kit.jar /app/flow-kit.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "flow-kit.jar", "--spring.profiles.active=${profile}"]
