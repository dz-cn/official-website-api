FROM java:8-alpine

ENV TZ=Asia/Shanghai

COPY ./target/official-website-api-V1.0.jar /app.jar

ENTRYPOINT ["java","-jar","/app.jar"]