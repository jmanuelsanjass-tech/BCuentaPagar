package com.ejemplo.proveedor.config;

import com.ejemplo.proveedor.inventory.notify.StockAlertStompInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class StockAlertWebSocketConfig implements WebSocketMessageBrokerConfigurer {

  private final StockAlertStompInterceptor stockAlertStompInterceptor;

  public StockAlertWebSocketConfig(StockAlertStompInterceptor stockAlertStompInterceptor) {
    this.stockAlertStompInterceptor = stockAlertStompInterceptor;
  }

  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    registry.enableSimpleBroker("/topic");
    registry.setApplicationDestinationPrefixes("/app");
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    registry.addEndpoint("/ws")
        .setAllowedOrigins(
            "https://zapateria-erp-front.web.app",
            "http://localhost:4200")
        .withSockJS();
    registry.addEndpoint("/ws-native")
        .setAllowedOrigins(
            "https://zapateria-erp-front.web.app",
            "http://localhost:4200");
  }

  @Override
  public void configureClientInboundChannel(ChannelRegistration registration) {
    registration.interceptors(stockAlertStompInterceptor);
  }
}
