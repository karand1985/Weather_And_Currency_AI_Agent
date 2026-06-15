package com.example.weather_agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

class WeatherAndCurrencyControllerTest {

    private ChatClient.Builder builder;
    private ChatClient chatClient;
    private ChatMemory chatMemory;
    private WeatherAndCurrencyController controller;

    @BeforeEach
    void setup() {
        // ChatClient with deep stubs to allow chained calls like prompt(...).advisors(...).toolNames(...).call().content()
        chatClient = Mockito.mock(ChatClient.class, Mockito.RETURNS_DEEP_STUBS);
        builder = Mockito.mock(ChatClient.Builder.class);
        when(builder.defaultSystem(Mockito.anyString())).thenReturn(builder);
        when(builder.defaultAdvisors(Mockito.<Advisor[]>any())).thenReturn(builder);
        when(builder.build()).thenReturn(chatClient);

        chatMemory = Mockito.mock(ChatMemory.class);

        controller = new WeatherAndCurrencyController(builder, chatMemory);
    }

    @Test
    void chat_whenNoCookie_setsCookieAndReturnsContent() {
        String message = "Hello";
        String expected = "AI response";

        // Stub the chained call to return expected content
        when(chatClient.prompt(message)
                .advisors(Mockito.<Consumer<ChatClient.AdvisorSpec>>any())
                .toolNames("weatherFunction")
                .toolNames("currencyFunction")
                .call()
                .content()).thenReturn(expected);

        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        ArgumentCaptor<Cookie> captor = ArgumentCaptor.forClass(Cookie.class);

        String result = controller.chat(message, null, response);

        assertEquals(expected, result);
        // Verify cookie was added
        verify(response).addCookie(captor.capture());
        Cookie cookie = captor.getValue();
        assertEquals("chat_id", cookie.getName());
        assertTrue(cookie.getValue().length() > 0);
    }

    @Test
    void history_whenNoCookie_returnsEmptyList() {
        List<Message> res = controller.history(null);
        assertTrue(res.isEmpty());
    }

    @Test
    void history_withCookie_returnsMessages() {
        String chatId = "abc-123";
        Message m = Mockito.mock(Message.class);
        when(chatMemory.get(chatId)).thenReturn(List.of(m));

        List<Message> res = controller.history(chatId);
        assertEquals(1, res.size());
        assertEquals(m, res.get(0));
    }

    @Test
    void clearHistory_noCookie_returnsNoHistory() {
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        var entity = controller.clearHistory(null, response);
        assertEquals("No History to clear", entity.getBody());
    }

    @Test
    void clearHistory_withCookie_clearsAndDeletesCookie() {
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        String chatId = "u-1";

        var entity = controller.clearHistory(chatId, response);
        assertEquals("History cleared", entity.getBody());
        verify(chatMemory).clear(chatId);

        ArgumentCaptor<Cookie> captor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(captor.capture());
        Cookie cookie = captor.getValue();
        assertEquals("chat_id", cookie.getName());
        assertEquals(0, cookie.getMaxAge());
    }
}