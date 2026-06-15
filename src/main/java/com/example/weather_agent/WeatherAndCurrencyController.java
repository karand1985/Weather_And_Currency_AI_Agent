package com.example.weather_agent;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@RestController // Tells Spring this class handles HTTP requests
public class WeatherAndCurrencyController {

    private final ChatClient chatClient;
    
    private ChatMemory chatMemory;

    // Spring "injects" the ChatClient.Builder automatically! 💉
    public WeatherAndCurrencyController(ChatClient.Builder builder, ChatMemory chatMemory) {
        this.chatClient = builder
                .defaultSystem("You are a friendly weather & currency assistant. Use the tools provided to answer questions. Use correct formatting for the tools.") // System instructions for the AI 🧑‍🏫
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build()) // This is the memory "Advisor" 🧠
                .build();
        this.chatMemory = chatMemory;
    }

    @GetMapping("/ask") // Access this via http://localhost:8080/weather?message=...
    public String chat(@RequestParam String message, 
    		@CookieValue(name = "chat_id", required = false) String chatId,
    		HttpServletResponse response) {
    	
    	final String finalChatId;
    	if(chatId == null) {
    		
    		// 1. Generate a new chat ID and set it as a cookie
    		finalChatId = java.util.UUID.randomUUID().toString();
			// 2. Create the "Name Tag" (Cookie) 🍪
	        Cookie cookie = new Cookie("chat_id", finalChatId);
	        cookie.setPath("/");                          // Available everywhere on your site
	        cookie.setMaxAge(7 * 24 * 60 * 60);           // Valid for 7 days
	        
			response.addCookie(cookie);
    	}
    	else
    		finalChatId = chatId;
    	
        return chatClient.prompt(message)
        		.advisors(a -> a.param("chat_memory_conversation_id", finalChatId)) // Pass the chat ID to the memory advisor
                .toolNames("weatherFunction") // The name of our @Bean tool! 🛠️
                .toolNames("currencyFunction") // The name of our @Bean tool
                .call()
                .content();
                //.entity(WeatherAndCurrency.class);
    }
    
    @GetMapping("/history") // Access this via http://localhost:8080/history
    public List<Message> history(@CookieValue(name = "chat_id", required = false) String chatId) {
		if(chatId == null)
			return List.of(); // No chat history if no chat ID cookie
		
		// 2. Fetch the last N messages from our H2-backed memory 📜
	    return chatMemory.get(chatId);
	}
    
    @DeleteMapping("/clear") // Access this via http://localhost:8080/clear
    public ResponseEntity<String> clearHistory(@CookieValue(name = "chat_id", required = false) String chatId, HttpServletResponse response) {
		if(chatId != null) {
			chatMemory.clear(chatId); // Clear the conversation history for this chat ID
			
			// Also clear the cookie
	        Cookie cookie = new Cookie("chat_id", null);
	        cookie.setPath("/");
	        cookie.setMaxAge(0); // Delete the cookie
	        response.addCookie(cookie);
	        return ResponseEntity.ok("History cleared");
		}
		return ResponseEntity.ok("No History to clear"); // No chat ID, nothing to clear
    }
}		