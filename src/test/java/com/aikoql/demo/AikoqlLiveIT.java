package com.aikoql.demo;

import com.aikoql.client.AikoqlClient;
import com.aikoql.client.Connection;
import com.aikoql.client.Json;
import java.io.File;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Live use case against a real AIKOQL server, through the public SDK API only:
 * remember two notes, read one back, relate them, traverse, and run a query.
 * Skipped unless AIKOQL_BIN points at an aikoql executable (CI downloads one).
 */
class AikoqlLiveIT {
    @Test
    void knowledgeRoundTrip() throws Exception {
        String bin = System.getenv("AIKOQL_BIN");
        Assumptions.assumeTrue(bin != null && !bin.isBlank(), "AIKOQL_BIN not set - live test skipped");

        int port;
        try (ServerSocket probe = new ServerSocket(0)) {
            port = probe.getLocalPort();
        }
        String addr = "127.0.0.1:" + port;
        Path dir = Files.createTempDirectory("aikoql-live-");
        Process server = new ProcessBuilder(bin, "serve", new File(dir.toFile(), "kb").getPath(),
                        "--listen", addr, "--tcp-token", "live-token::admin")
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .start();
        try {
            awaitListening(port);
            try (Connection c = AikoqlClient.dial(addr).withToken("live-token")) {
                c.initialize(null);
                String a = koid(c.remember("note", null, Map.of("body", "gradle build scan"), null));
                String b = koid(c.remember("note", null, Map.of("body", "reproducible builds"), null));

                Json.Value got = c.get(a, "admin", null);
                assertEquals("gradle build scan", Json.jsonStr(Json.dotGet(got, "properties.body")));

                c.relate(a, b, "related_to", "admin", null);
                String traversed = Json.stringify(c.traverse(a, "related_to", "admin", 1, null));
                assertFalse(traversed.isBlank());
                System.out.println("traverse -> " + traversed);

                String rows = Json.stringify(c.aikoql("MATCH note RETURN *", "admin", null));
                System.out.println("query -> " + rows);
                assertEquals(true, rows.contains("reproducible builds") && rows.contains("gradle build scan"), rows);
            }
        } finally {
            server.destroyForcibly().waitFor();
            try (var walk = Files.walk(dir)) {
                walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
            }
        }
    }

    private static String koid(Json.Value remembered) {
        return Json.jsonStr(Json.dotGet(remembered, "koid"));
    }

    private static void awaitListening(int port) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 15_000;
        while (true) {
            try (Socket s = new Socket("127.0.0.1", port)) {
                return;
            } catch (Exception e) {
                if (System.currentTimeMillis() > deadline) throw new IllegalStateException("server never came up");
                Thread.sleep(100);
            }
        }
    }
}
