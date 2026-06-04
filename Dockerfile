FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY target/weather-backend-1.0-SNAPSHOT.jar /app/app.jar
COPY target/dependency /app/dependency
COPY src/main/webapp /app/webapp
COPY src/main/webapp /app/src/main/webapp

ENV OPENWEATHER_API_KEY=""
ENV WEBAPP_DIR="/app/webapp"

EXPOSE 8080

CMD ["sh", "-c", "java -DOPENWEATHER_API_KEY=$OPENWEATHER_API_KEY -cp \"app.jar:dependency/*\" com.example.Main"]
