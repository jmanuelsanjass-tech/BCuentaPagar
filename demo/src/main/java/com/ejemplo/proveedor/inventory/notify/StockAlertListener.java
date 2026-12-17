package com.ejemplo.proveedor.inventory.notify;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.postgresql.PGConnection;
import org.postgresql.PGNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
public class StockAlertListener implements SmartLifecycle {

  private static final Logger LOGGER = LoggerFactory.getLogger(StockAlertListener.class);
  private static final int NOTIFICATION_TIMEOUT_MILLIS = 5_000;
  private static final long RECONNECT_DELAY_MILLIS = 3_000;

  private final String dbUrl;
  private final String dbUser;
  private final String dbPassword;
  private final StockAlertPushService pushService;

  private volatile boolean running;
  private volatile Thread listenThread;
  private volatile Connection listenConnection;

  public StockAlertListener(
      @Value("${spring.datasource.url}") String dbUrl,
      @Value("${spring.datasource.username}") String dbUser,
      @Value("${spring.datasource.password}") String dbPassword,
      StockAlertPushService pushService) {
    this.dbUrl = dbUrl;
    this.dbUser = dbUser;
    this.dbPassword = dbPassword;
    this.pushService = pushService;
  }

  @Override
  public synchronized void start() {
    if (running) {
      return;
    }
    if (!dbUrl.startsWith("jdbc:postgresql:")) {
      LOGGER.info("Listener de alertas de stock deshabilitado: la base de datos no es PostgreSQL");
      return;
    }

    running = true;
    listenThread = Thread.ofVirtual()
        .name("stock-alert-listener")
        .start(this::listenLoop);
  }

  private void listenLoop() {
    while (running) {
      Connection connection = null;
      try {
        connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        listenConnection = connection;

        try (Statement statement = connection.createStatement()) {
          statement.execute("LISTEN stock_alert");
        }

        PGConnection pgConnection = connection.unwrap(PGConnection.class);
        LOGGER.info("Listener de alertas de stock conectado a PostgreSQL");

        while (running && !connection.isClosed()) {
          PGNotification[] notifications =
              pgConnection.getNotifications(NOTIFICATION_TIMEOUT_MILLIS);
          if (notifications == null) {
            continue;
          }
          for (PGNotification notification : notifications) {
            LOGGER.info("Se recibió una alerta de stock desde PostgreSQL");
            publishNotification(notification.getParameter());
          }
        }
      } catch (SQLException exception) {
        if (running) {
          LOGGER.warn("Se perdió la conexión del listener de alertas de stock; se reintentará", exception);
        }
      } finally {
        closeQuietly(connection);
        if (listenConnection == connection) {
          listenConnection = null;
        }
      }

      if (running) {
        waitBeforeReconnect();
      }
    }
  }

  private void publishNotification(String payload) {
    try {
      pushService.sendToAll(payload);
    } catch (RuntimeException exception) {
      LOGGER.error("No se pudo publicar una alerta de stock", exception);
    }
  }

  private void waitBeforeReconnect() {
    try {
      Thread.sleep(RECONNECT_DELAY_MILLIS);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
    }
  }

  private void closeQuietly(Connection connection) {
    if (connection == null) {
      return;
    }
    try {
      connection.close();
    } catch (SQLException exception) {
      LOGGER.debug("No se pudo cerrar la conexión del listener de alertas", exception);
    }
  }

  @Override
  public synchronized void stop() {
    running = false;
    Thread thread = listenThread;
    if (thread != null) {
      thread.interrupt();
    }
    closeQuietly(listenConnection);
    listenConnection = null;
    listenThread = null;
  }

  @Override
  public void stop(Runnable callback) {
    stop();
    callback.run();
  }

  @Override
  public boolean isRunning() {
    return running;
  }
}
