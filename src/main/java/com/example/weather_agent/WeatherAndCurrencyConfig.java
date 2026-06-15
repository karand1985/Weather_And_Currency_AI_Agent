/**
 * 
 */
package com.example.weather_agent;

import java.util.function.Function;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 
 */
@Configuration
public class WeatherAndCurrencyConfig {

	// Simple data structures for the Tool's input and output
	public record WeatherRequest(String location) {
	}

	public record WeatherResponse(String weatherDetails) {
	}

	private record CurrencyRequest(Double amount, String from, String to) {
	};

	private record CurrencyResponse(String amount) {
	};

	@Autowired
	private WeatherService weatherService;

	@Autowired
	private CurrencyService currencyService;

	@Bean
	@Description("Get the current weather for a requested location.")
	public Function<WeatherRequest, WeatherResponse> weatherFunction() {
		return request -> {
			String location = request.location();
			System.out.println("Agent is looking up REAL weather for: " + request.location());

			String weather = weatherService.fetchRealWeather(location);
			return new WeatherResponse(weather);
		};
	}

	@Bean
	@Description("Get the total amount in target currency from source currency(e.g. USD to INR)")
	public Function<CurrencyRequest, CurrencyResponse> currencyFunction() {
		return request -> {
			System.out.println("Agent is calling Java to convert " + request.amount() + " " + request.from() + " to "
					+ request.to());
			String amount = currencyService.convert(request.amount, request.from, request.to);
			return new CurrencyResponse(amount);
		};
	}

	@Bean
	public ChatMemory chatMemory(JdbcTemplate jdbcTemplate) {
		// 1. Use the Builder instead of 'new' 🛠️
		var respository = JdbcChatMemoryRepository.builder().jdbcTemplate(jdbcTemplate).build();

		return MessageWindowChatMemory.builder().chatMemoryRepository(respository).maxMessages(20).build();
	}
}
