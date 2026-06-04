# Weather App (weather-backend)

Minimal Java + Jetty weather backend and small frontend that calls OpenWeatherMap.
Prerequisites
- Java 17+
- Maven
- Docker (optional)

Build & run locally

1) From the project root:

```powershell
cd C:\Users\HP\weatherapp
mvn -DskipTests clean package dependency:copy-dependencies -DoutputDirectory=target/dependency
```

2) Run locally (use env var or system property):

```powershell
# $env:OPENWEATHER_API_KEY="YOUR_API_KEY_HERE"
java -DOPENWEATHER_API_KEY=YOUR_API_KEY -cp "target\weather-backend-1.0-SNAPSHOT.jar;target\dependency\*" com.example.Main
```

Open http://localhost:8080/

Run with Docker

1) Build image:

```powershell
docker build -t weather-backend .
```

2) Run container (replace with your real key):

```powershell
docker run --rm -p 8080:8080 -e OPENWEATHER_API_KEY=YOUR_KEY weather-backend
```

Or use Docker Desktop: open Images → run `weather-backend`, map port `8080:8080`, add env `OPENWEATHER_API_KEY`.

API endpoints
- `/` - frontend
- `/health` - health check (returns JSON)
- `/weather?city=CityName` - weather JSON (requires valid OpenWeather API key)

Git

Example commands to push this project to GitHub (run from project root):

```powershell
git init
git checkout -b main
git add .
git commit -m "Initial import: weather-backend"
git remote add origin GIT_REMOTE_URL
git push -u origin main
```

Notes
- Do NOT commit `target/` or your local Maven repository. `.gitignore` is provided.
- Keep your `OPENWEATHER_API_KEY` secret; do not commit it or put it in images.
- If `/weather` returns `401 Unauthorized`, your API key is invalid or has exceeded quota.

If you want, I can create a GitHub repo for you and push these changes (I will need the remote URL or permission to run `gh repo create`).
# Weather App (demo)

This is a minimal Java Servlet + embedded Jetty weather app that calls OpenWeatherMap and serves a small frontend.

Prerequisites
- Java 17+
- Maven

Run locally

1. Set your OpenWeatherMap API key (PowerShell):

```powershell
$env:OPENWEATHER_API_KEY="YOUR_API_KEY_HERE"
```

Or run with system property:

```powershell
mvn dependency:copy-dependencies package
java -DOPENWEATHER_API_KEY=YOUR_API_KEY -cp "target\weather-backend-1.0-SNAPSHOT.jar;target\dependency\*" com.example.Main
```

2. Open http://localhost:8080/index.html

Build

```powershell
mvn dependency:copy-dependencies package
```

Docker

A simple Dockerfile is provided. Build and run with:

```powershell
docker build -t weatherapp-demo .
docker run -e OPENWEATHER_API_KEY=YOUR_API_KEY -p 8080:8080 weatherapp-demo
```

Notes
- The servlet reads the API key from `OPENWEATHER_API_KEY` environment variable or the `-DOPENWEATHER_API_KEY` system property.
- The frontend uses `fetch` to call `/weather?city=...` and shows a simple result view.

If you want JSP rendering instead of the JS frontend, or a production-ready build (logging, health checks, packaging as an executable fat JAR), tell me and I will add it.