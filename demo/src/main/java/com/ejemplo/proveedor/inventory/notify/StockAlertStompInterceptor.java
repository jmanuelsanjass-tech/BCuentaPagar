package com.ejemplo.proveedor.inventory.notify;

import com.ejemplo.proveedor.security.JwtService;
import io.jsonwebtoken.JwtException;
import java.util.List;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class StockAlertStompInterceptor implements ChannelInterceptor {

  private final JwtService jwtService;
  private final UserDetailsService userDetailsService;

  public StockAlertStompInterceptor(
      JwtService jwtService,
      UserDetailsService userDetailsService) {
    this.jwtService = jwtService;
    this.userDetailsService = userDetailsService;
  }

  @Override
  public Message<?> preSend(Message<?> message, MessageChannel channel) {
    StompHeaderAccessor accessor =
        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
    if (accessor == null || accessor.getCommand() == null) {
      return message;
    }

    if (accessor.getCommand() == StompCommand.CONNECT) {
      authenticate(accessor);
    } else if (accessor.getCommand() == StompCommand.SUBSCRIBE) {
      authorizeSubscription(accessor);
    } else if (accessor.getCommand() == StompCommand.SEND) {
      throw new AccessDeniedException("No se permiten envíos desde clientes de alertas de stock");
    }

    return message;
  }

  private void authenticate(StompHeaderAccessor accessor) {
    List<String> authorizationHeaders = accessor.getNativeHeader("Authorization");
    String authorization = authorizationHeaders == null || authorizationHeaders.isEmpty()
        ? null
        : authorizationHeaders.get(0);
    if (authorization == null || !authorization.startsWith("Bearer ")) {
      throw new AccessDeniedException("Se requiere autenticación para recibir alertas de stock");
    }

    String token = authorization.substring("Bearer ".length()).trim();
    try {
      String username = jwtService.extractUsername(token);
      if (username == null || username.isBlank()) {
        throw new AccessDeniedException("El token no contiene un usuario válido");
      }

      UserDetails userDetails = userDetailsService.loadUserByUsername(username);
      if (!userDetails.isEnabled() || !jwtService.isTokenValid(token, userDetails)) {
        throw new AccessDeniedException("El token de autenticación no es válido");
      }

      Authentication authentication = new UsernamePasswordAuthenticationToken(
          userDetails, null, userDetails.getAuthorities());
      accessor.setUser(authentication);
    } catch (JwtException | IllegalArgumentException | UsernameNotFoundException exception) {
      throw new AccessDeniedException("El token de autenticación no es válido", exception);
    }
  }

  private void authorizeSubscription(StompHeaderAccessor accessor) {
    if (!StockAlertPushService.DESTINATION.equals(accessor.getDestination())) {
      throw new AccessDeniedException("No se permite suscribirse a este destino");
    }

    if (!(accessor.getUser() instanceof Authentication authentication)
        || !authentication.isAuthenticated()
        || !hasStockAlertRole(authentication)) {
      throw new AccessDeniedException("Se requiere rol ADMIN o INVENTARIOS para las alertas");
    }
  }

  private boolean hasStockAlertRole(Authentication authentication) {
    return authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .anyMatch(authority ->
            "ROLE_ADMIN".equals(authority) || "ROLE_INVENTARIOS".equals(authority));
  }
}
