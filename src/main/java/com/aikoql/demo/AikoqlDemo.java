package com.aikoql.demo;

import com.aikoql.client.AikoqlClient;
import com.aikoql.client.Connection;
import com.aikoql.client.Deadline;

/**
 * Minimal Gradle/JVM consumer of the published AIKOQL Java SDK.
 *
 * Configure AIKOQL_MCP_ADDR and AIKOQL_TCP_TOKEN for a reachable AIKOQL
 * TCP endpoint. The token is read from the environment, never hard-coded.
 */
public final class AikoqlDemo {
    private AikoqlDemo() {}

    public static void main(String[] args) throws Exception {
        String address = requiredEnv("AIKOQL_MCP_ADDR");
        String token = requiredEnv("AIKOQL_TCP_TOKEN");

        try (Connection connection = AikoqlClient.dial(address).withToken(token)) {
            connection.initialize(new Deadline());
            connection.health(new Deadline());
            connection.discoverSchema(new Deadline());
            System.out.println("AIKOQL connection, handshake, health and schema discovery succeeded.");
        }
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set the " + name + " environment variable.");
        }
        return value;
    }
}
