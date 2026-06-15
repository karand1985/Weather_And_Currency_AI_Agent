package com.example.weather_agent;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.ai.google.genai.api-key=test-dummy-key",
    "app.weather.api-url=https://api.openweathermap.org/data/2.5/weather",
    "app.weather.api-key=test-dummy-key",
    "app.currency.api-url=https://api.frankfurter.dev/v1",
    "spring.h2.console.enabled=false"
})
class WeatherAgentApplicationTests {

	@Test
	void contextLoads() {
	}

}