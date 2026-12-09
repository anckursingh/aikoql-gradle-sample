package com.aikoql.demo;

import com.aikoql.client.AikoqlClient;
import com.aikoql.client.Connection;
import com.aikoql.client.Deadline;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Offline contract smoke tests: verify that the published SDK artifact
 * exposes the public entry points used by the runnable example.
 *
 * A live server check is intentionally kept separate so `gradle test`
 * remains deterministic and does not require credentials or infrastructure.
 */
class AikoqlClientApiTest {
    @Test
	void sdkVersionIsPresent() {
    assertNotNull(AikoqlClient.VERSION);
    assertTrue(AikoqlClient.VERSION.startsWith("0.5."));
    assertNotNull(AikoqlClient.MIN_SERVER_VERSION);
}

    @Test
    void clientCanDialAndExposeConnectionLifecycle() throws Exception {
        assertNotNull(AikoqlClient.class.getMethod("dial", String.class));
        assertNotNull(Connection.class.getMethod("withToken", String.class));
        assertNotNull(Connection.class.getMethod("initialize", Deadline.class));
        assertNotNull(Connection.class.getMethod("health", Deadline.class));
        assertNotNull(Connection.class.getMethod("discoverSchema", Deadline.class));
        assertNotNull(Connection.class.getMethod("close"));
    }

    @Test
    void sdkTargetsJava17OrLater() {
        assertTrue(Runtime.version().feature() >= 17);
    }
}
