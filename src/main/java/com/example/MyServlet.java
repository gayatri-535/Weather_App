//package MyPackage;
package com.example;

import jakarta.servlet.ServletException;
import java.util.Date;
import java.text.SimpleDateFormat;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import jakarta.servlet.http.HttpServlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

@WebServlet("/weather")
public class MyServlet extends HttpServlet  {
  private static final long serialVersionUID = 1L;

  public MyServlet(){
    super();
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    String city = request.getParameter("city");
    if (city == null || city.trim().isEmpty()) {
      response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write("{\"error\":\"missing city parameter\"}");
      return;
    }

    String apiKey = System.getenv("OPENWEATHER_API_KEY");
    if (apiKey == null || apiKey.isEmpty()) {
      apiKey = System.getProperty("OPENWEATHER_API_KEY");
    }
    if (apiKey == null || apiKey.isEmpty()) {
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write("{\"error\":\"OPENWEATHER_API_KEY not set (env or -DOPENWEATHER_API_KEY)\"}");
      return;
    }

    String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + java.net.URLEncoder.encode(city, "UTF-8") + "&appid=" + apiKey + "&units=metric&lang=en";

    try {
      URL url = new URL(apiUrl);
      HttpURLConnection connection = (HttpURLConnection) url.openConnection();
      connection.setRequestMethod("GET");
      connection.setConnectTimeout(10000);
      connection.setReadTimeout(10000);

      int statusCode = connection.getResponseCode();
      InputStream inputStream = statusCode >= 400 ? connection.getErrorStream() : connection.getInputStream();
      if (inputStream == null) {
        response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\":\"weather service unavailable\"}");
        connection.disconnect();
        return;
      }

      InputStreamReader reader = new InputStreamReader(inputStream);

      StringBuilder responseContent = new StringBuilder();
      Scanner scanner = new Scanner(reader);
      while (scanner.hasNextLine()) {
        responseContent.append(scanner.nextLine());
      }
      scanner.close();

      Gson gson = new Gson();
      JsonObject jsonObject = gson.fromJson(responseContent.toString(), JsonObject.class);

      if (statusCode >= 400) {
        response.setStatus(statusCode);
        response.setContentType("application/json;charset=UTF-8");
        String message = jsonObject != null && jsonObject.has("message") ? jsonObject.get("message").getAsString() : "failed to fetch weather";
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        response.getWriter().write(gson.toJson(error));
        connection.disconnect();
        return;
      }

      // build a simplified JSON response
      JsonObject out = new JsonObject();

      String resolvedCity = jsonObject.has("name") ? jsonObject.get("name").getAsString() : city;
      out.addProperty("city", resolvedCity);

      JsonObject main = jsonObject.getAsJsonObject("main");
      out.addProperty("temperatureC", main.get("temp").getAsDouble());
      out.addProperty("feelsLikeC", main.get("feels_like").getAsDouble());
      out.addProperty("humidity", main.get("humidity").getAsInt());
      out.addProperty("pressure", main.get("pressure").getAsInt());

      JsonObject wind = jsonObject.getAsJsonObject("wind");
      out.addProperty("windSpeed", wind.get("speed").getAsDouble());
      out.addProperty("windDirection", wind.has("deg") ? wind.get("deg").getAsInt() : 0);

      int visibilityInMeters = jsonObject.has("visibility") ? jsonObject.get("visibility").getAsInt() : 0;
      out.addProperty("visibilityKm", visibilityInMeters / 1000);

      JsonObject weather = jsonObject.getAsJsonArray("weather").get(0).getAsJsonObject();
      String weatherCondition = weather.get("main").getAsString();
      out.addProperty("condition", weatherCondition);
      out.addProperty("description", weather.has("description") ? weather.get("description").getAsString() : weatherCondition.toLowerCase());
      out.addProperty("icon", weather.has("icon") ? weather.get("icon").getAsString() : "01d");

      int cloudCover = jsonObject.getAsJsonObject("clouds").get("all").getAsInt();
      out.addProperty("cloudCover", cloudCover);

      long dateTimestamp = jsonObject.get("dt").getAsLong() * 1000L;
      SimpleDateFormat sdfDate = new SimpleDateFormat("EEE, MMM dd yyyy");
      out.addProperty("date", sdfDate.format(new Date(dateTimestamp)));

      SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm");
      out.addProperty("time", sdfTime.format(new Date()));
      // timezone offset in seconds (from UTC) provided by OpenWeather
      if (jsonObject.has("timezone")) {
        out.addProperty("timezoneOffset", jsonObject.get("timezone").getAsInt());
      }

      response.setStatus(HttpServletResponse.SC_OK);
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write(gson.toJson(out));

      connection.disconnect();
    } catch (IOException e) {
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write("{\"error\":\"failed to fetch weather\"}");
    }
  }
}


  

