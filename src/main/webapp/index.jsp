<%@ page language="java" contentType="text/html; charset=UTF-8"  
         pageEncoding="UTF-8"%>
         <!DOCTYPE html>
         <html>
            <head>
                <meta charset="UTF-8">
                <title>Weather App-Weather Details</title>
                <link rel="stylesheet" href="jsp_style.css"/>
                <link rel="stylesheet" href="">
            </head>
            <body>
                <div class="container">
                    <h1>Weather Details</h1>
                    <div class="weather-image-container">
                        <img id="weather-icon" src="image/img1.png" alt="Weather Image">
                        <div class="temp-city">
                            <h2>
                                <i class="fas fa-city"></i>${city}
                            </h2>
                                <h2> 
                                    <i class="fas fa-thermometer-half"></i>${temperature}&deg;C
                                </h2>
                            
                        </div>
                    </div>
                    <div class="weather-info">
                        <p></p>
                    </div>
                </div>
            </body>
         </html>
