package com.ejemplo.proveedor.inventory.notify;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class StockAlertPushService {

  public static final String DESTINATION = "/topic/stock-alerts";

  private final SimpMessagingTemplate messagingTemplate;

  public StockAlertPushService(SimpMessagingTemplate messagingTemplate) {
    this.messagingTemplate = messagingTemplate;
  }

  public void sendToAll(String payload) {
    if (payload == null || payload.isBlank()) {
      throw new IllegalArgumentException("La alerta de stock requiere un payload");
    }
    messagingTemplate.convertAndSend(DESTINATION, payload);
  }
}
