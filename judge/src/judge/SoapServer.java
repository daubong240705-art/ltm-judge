package judge;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.*;
import javax.xml.ws.Endpoint;
import vn.medianews.*;

final class SoapServer implements RpcSession.Server {
    private final HttpServer http;
    private final Endpoint endpoint;
    private final ExecutorService workers;

    private SoapServer(HttpServer http, Endpoint endpoint, ExecutorService workers) {
        this.http = http;
        this.endpoint = endpoint;
        this.workers = workers;
    }

    static Class<?> contract(String service) {
        return switch (service) {
            case "DataService" -> DataService.class;
            case "CharacterService" -> CharacterService.class;
            case "ObjectService" -> ObjectService.class;
            default -> null;
        };
    }

    static Class<?> forVariant(String variant) {
        return switch (variant) {
            case "ws-data" -> DataService.class;
            case "ws-character" -> CharacterService.class;
            case "ws-object" -> ObjectService.class;
            default -> throw new IllegalArgumentException();
        };
    }

    static String path(int port, String service) {
        return (port == 2221 ? "/" : "/JNPWS/") + service;
    }

    static SoapServer open(InetAddress bind, int port, RpcSession session, String service) throws IOException {
        var endpoint = endpoint(session::invoke, service);
        var http = HttpServer.create(new InetSocketAddress(bind, port), 16);
        var workers = Executors.newFixedThreadPool(4, Thread.ofVirtual().factory());
        var server = new SoapServer(http, endpoint, workers);
        try {
            http.setExecutor(workers);
            String prefix = path(port, "");
            http.createContext(prefix, exchange -> {
                String path = exchange.getRequestURI().getPath();
                String wrong = path.substring(prefix.length());
                if (contract(wrong) != null) {
                    try { session.invoke(wrong, "endpoint", null, null, null); }
                    catch (IllegalArgumentException ignored) { }
                }
                try (exchange) { exchange.sendResponseHeaders(404, -1); }
            });
            endpoint.publish(http.createContext(path(port, service)));
            http.start();
            return server;
        } catch (RuntimeException error) {
            server.close();
            throw error;
        }
    }

    static Endpoint endpoint(RpcSession.Dispatch dispatch, String service) {
        return Endpoint.create(switch (service) {
            case "DataService" -> new SoapEndpoints.Data(dispatch);
            case "CharacterService" -> new SoapEndpoints.Character(dispatch);
            case "ObjectService" -> new SoapEndpoints.Objects(dispatch);
            default -> throw new IllegalArgumentException();
        });
    }

    @Override public void close() {
        http.stop(0);
        try { endpoint.stop(); }
        finally { workers.shutdownNow(); }
    }
}
