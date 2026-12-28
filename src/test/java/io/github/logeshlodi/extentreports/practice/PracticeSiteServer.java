package io.github.logeshlodi.extentreports.practice;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import io.github.logeshlodi.extentreports.config.Config;

/**
 * Picks where a browser example goes (a live practice site or its local copy), and serves the
 * local copies: a tiny web server, started inside the test JVM, for the pages in
 * {@code src/test/resources/practice-site}.
 *
 * <p>Dec 2026: the examples now run on live public practice sites by default (OrangeHRM demo,
 * Sauce Demo, the-internet). The demo sites this project first used (phptravels, the nopCommerce
 * admin demo) block automated browsers, so their examples moved to those sites. The local copies
 * keep the live pages' locators, so {@code -Dsite=local} (or {@code SITE=local}) runs the same
 * tests offline, which the fast CI jobs do. The server binds to 127.0.0.1 on a free port, so
 * nothing outside the machine can reach it.
 *
 * <p>Dec 2026 (every common control): pages named {@code basic_auth} are only sent with the demo
 * login {@code admin} / {@code admin}, as on the live the-internet site.
 */
public final class PracticeSiteServer {

    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "txt", "text/plain; charset=utf-8",
            "png", "image/png",
            "jpg", "image/jpeg");

    /** "admin:admin" in Base64: the demo login the-internet.herokuapp.com/basic_auth prints. */
    private static final String BASIC_AUTH = "Basic YWRtaW46YWRtaW4=";

    private static HttpServer server;

    private PracticeSiteServer() {
    }

    /** True when {@code site=local}: use the local copies instead of the live sites. */
    public static boolean isLocal() {
        return "local".equalsIgnoreCase(Config.get("site", "live"));
    }

    /**
     * The page an example opens: the live URL from config.properties (key {@code liveUrlKey}),
     * or, with {@code site=local}, the local copy at {@code localPath}.
     */
    public static String page(String liveUrlKey, String localPath) {
        return isLocal() ? url(localPath) : Config.get(liveUrlKey);
    }

    /** Full URL of a local copy, e.g. {@code url("hrm/auth/login.html")}. Starts the server once. */
    public static synchronized String url(String path) {
        if (server == null) {
            server = start();
        }
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + path;
    }

    private static HttpServer start() {
        try {
            HttpServer httpServer = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            httpServer.createContext("/", PracticeSiteServer::serve);
            // Daemon threads, so the server never keeps the test JVM alive.
            httpServer.setExecutor(Executors.newCachedThreadPool(task -> {
                Thread thread = new Thread(task, "practice-site");
                thread.setDaemon(true);
                return thread;
            }));
            httpServer.start();
            return httpServer;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start the practice site", e);
        }
    }

    private static void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.endsWith("/")) {
            path += "index.html";
        }
        if (path.contains("..")) {
            send(exchange, 400, "text/plain", "Bad path".getBytes());
            return;
        }
        if (path.contains("basic_auth") && !BASIC_AUTH.equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
            // Dec 2026: the copy of the-internet's basic_auth page asks for its demo login, like the live site.
            exchange.getResponseHeaders().set("WWW-Authenticate", "Basic realm=\"Restricted Area\"");
            send(exchange, 401, "text/plain", "Not authorized".getBytes());
            return;
        }
        try (InputStream pageStream = PracticeSiteServer.class.getResourceAsStream("/practice-site" + path)) {
            if (pageStream == null) {
                send(exchange, 404, "text/plain", ("Not found: " + path).getBytes());
                return;
            }
            String extension = path.substring(path.lastIndexOf('.') + 1);
            send(exchange, 200, CONTENT_TYPES.getOrDefault(extension, "application/octet-stream"), pageStream.readAllBytes());
        }
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
