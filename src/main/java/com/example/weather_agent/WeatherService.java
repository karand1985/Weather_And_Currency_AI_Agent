/**
 * 
 */
package com.example.weather_agent;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * @author Karan
 */
@Service
public class WeatherService {

	private final RestClient restClient;
	private final String weatherAPIKey;
	
	public WeatherService(RestClient.Builder builder,
			@Value("${app.weather.api-url}") String weatherURL,
			@Value("${app.weather.api-key}") String weatherAPIKey)
	{
		this.restClient = builder.baseUrl(weatherURL).build();
		this.weatherAPIKey = weatherAPIKey;
	}
	
	public String fetchRealWeather(String location)
	{
		String weather= "Location unknown. Weather details not available.";
		try {
			// This calls the real OpenWeather API
			weather = restClient.get()
	                .uri("?q={city}&appid={key}&units=metric", location, weatherAPIKey)
	                .retrieve()
	                .body(String.class); // For now, we get the raw JSON back
		}
		catch(HttpClientErrorException hcee)
		{
			System.out.println("HttpClientErrorException occurred for location: " + location + ", hcee: " + hcee.getMessage());
			hcee.printStackTrace();
			return "ERROR: The city '" + location + "'was not found in our weather database.";
		}
		catch(Exception ex)
		{
			System.out.println("Exception occurred in getting weather for location : " + location + ", ex: " + ex.getMessage());
			ex.printStackTrace();
			return "ERROR: Weather service is temporarily down.";
		}
		return weather;
	}
}