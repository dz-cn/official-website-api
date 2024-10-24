FROM openjdk:8-jre-buster

ENV TZ=Asia/Shanghai

COPY official-website-api-V1.0.jar /app.jar

ENTRYPOINT ["java","-jar","/app.jar"]