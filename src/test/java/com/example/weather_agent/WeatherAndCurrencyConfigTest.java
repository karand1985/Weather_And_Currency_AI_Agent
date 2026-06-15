package com.example.weather_agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.function.Function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class WeatherAndCurrencyConfigTest {

    private WeatherService weatherService;
    private CurrencyService currencyService;
    private WeatherAndCurrencyConfig config;

    @BeforeEach
    void setup() {
        weatherService = Mockito.mock(WeatherService.class);
        currencyService = Mockito.mock(CurrencyService.class);

        config = new WeatherAndCurrencyConfig();

        // Inject mocks via reflection since fields are private and autowired in the real app
        try {
            var wsField = WeatherAndCurrencyConfig.class.getDeclaredField("weatherService");
            wsField.setAccessible(true);
            wsField.set(config, weatherService);

            var csField = WeatherAndCurrencyConfig.class.getDeclaredField("currencyService");
            csField.setAccessible(true);
            csField.set(config, currencyService);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void weatherFunctionReturnsResponseFromService() {
        when(weatherService.fetchRealWeather(eq("Paris"))).thenReturn("Sunny 25C");

        Function<WeatherAndCurrencyConfig.WeatherRequest, WeatherAndCurrencyConfig.WeatherResponse> func = config.weatherFunction();
        WeatherAndCurrencyConfig.WeatherResponse resp = func.apply(new WeatherAndCurrencyConfig.WeatherRequest("Paris"));

        assertEquals("Sunny 25C", resp.weatherDetails());
    }

    @Test
    void currencyFunctionReturnsResponseFromService() throws Exception {
        when(currencyService.convert(eq(10.0), eq("USD"), eq("INR"))).thenReturn("830.50");

        @SuppressWarnings({"rawtypes","unchecked"})
        Function rawFunc = (Function) config.currencyFunction();

        // CurrencyRequest is a private nested record; construct it via reflection
        Class<?> reqClass = Class.forName("com.example.weather_agent.WeatherAndCurrencyConfig$CurrencyRequest");
        var ctor = reqClass.getDeclaredConstructor(Double.class, String.class, String.class);
        ctor.setAccessible(true);
        Object req = ctor.newInstance(10.0, "USD", "INR");

        Object resp = rawFunc.apply(req);

        Class<?> respClass = Class.forName("com.example.weather_agent.WeatherAndCurrencyConfig$CurrencyResponse");
        var amountMethod = respClass.getDeclaredMethod("amount");
        Object amount = amountMethod.invoke(resp);

        assertEquals("830.50", amount);
    }
}