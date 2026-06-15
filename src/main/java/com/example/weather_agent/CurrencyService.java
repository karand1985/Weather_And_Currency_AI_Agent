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
public class CurrencyService {

	private final RestClient restClient;
	
	public CurrencyService(RestClient.Builder builder,
			@Value("${app.currency.api-url}") String currencyURL)
	{
		this.restClient = builder.baseUrl(currencyURL).build();
	}
	
	public String convert (double amount, String from, String to)
	{
		try {
			// Example: https://api.frankfurter.dev/v1/latest?amount=10&from=GBP&to=USD
			return restClient.get().uri("/latest?amount={amount}&from={from}&to={to}", amount, from, to)
					.retrieve().body(String.class); // Returns JSON with converted rate.
		}
		catch(HttpClientErrorException hcee)
		{
			System.out.println("HttpClientErrorException occurred - " + hcee.getMessage());
			return "HttpClientErrorException: Could not perform conversion. Ensure currency codes are valid (e.g., USD, INR, EUR).";
		}
		catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return "Error: Could not perform conversion. Ensure currency codes are valid (e.g., USD, INR, EUR).";
		}
	}
}
