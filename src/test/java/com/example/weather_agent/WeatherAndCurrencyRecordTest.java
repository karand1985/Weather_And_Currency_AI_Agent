package com.example.weather_agent;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WeatherAndCurrencyRecordTest {

    @Test
    void weatherAndCurrencyRecordAccessors() {
        WeatherAndCurrency w = new WeatherAndCurrency("London", 18.5, "Clear", "Wear light jacket", "100.00 USD");
        assertEquals("London", w.city());
        assertEquals(18.5, w.temperature());
        assertEquals("Clear", w.conditions());
        assertEquals("Wear light jacket", w.clothingAdvice());
        assertEquals("100.00 USD", w.amount());
    }
}
