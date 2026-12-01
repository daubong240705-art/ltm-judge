package judge;

import java.io.*;
import java.lang.reflect.Proxy;
import java.net.*;
import java.rmi.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.*;
import java.util.Map;

final class RmiServer implements RpcSession.Server {
    private static final Map<String,Class<? extends Remote>> CONTRACTS = Map.of(
            "RMIByteService", RMI.ByteService.class, "RMICharacterService", RMI.CharacterService.class,
            "RMIDataService", RMI.DataService.class, "RMIObjectService", RMI.ObjectService.class);
    private final Remote registry;
    private Remote implementation;

    private RmiServer(Remote registry) { this.registry = registry; }
    static Class<?> contract(String service) { return CONTRACTS.get(service); }
    static Class<?> forVariant(String variant) { return CONTRACTS.get(binding(variant)); }
    static int exportPort(int registryPort) { return registryPort == 1099 ? 1100 : registryPort; }

    static String binding(String variant) {
        return switch (variant) {
            case "rmi-byte" -> "RMIByteService";
            case "rmi-character" -> "RMICharacterService";
            case "rmi-data" -> "RMIDataService";
            case "rmi-object" -> "RMIObjectService";
            default -> throw new IllegalArgumentException();
        };
    }

    static RmiServer open(InetAddress bind, Registry problem, RpcSession session) throws IOException {
        System.setProperty("java.rmi.server.hostname", bind.getHostAddress());
        System.setProperty("java.rmi.server.useCodebaseOnly", "true");
        System.setProperty("sun.rmi.registry.registryFilter", "maxdepth=2;maxrefs=8;maxbytes=1024;!*");
        RMIServerSocketFactory sockets = port -> {
            ServerSocket socket = new ServerSocket();
            try {
                socket.setReuseAddress(true);
                socket.bind(new InetSocketAddress(bind, port));
                return socket;
            } catch (IOException error) {
                socket.close();
                throw error;
            }
        };
        var registry = LocateRegistry.createRegistry(problem.port(), null, sockets);
        var server = new RmiServer(registry);
        try {
            String name = binding(problem.variant());
            Class<?> contract = contract(name);
            server.implementation = (Remote) Proxy.newProxyInstance(contract.getClassLoader(), new Class<?>[]{contract},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        case "toString" -> name;
                        default -> {
                            String student = (String) args[0], code = (String) args[1];
                            if (args.length == 2) yield session.invoke(name, method.getName(), student, code, null);
                            session.submit(name, method.getName(), student, code, args[2]);
                            yield null;
                        }
                    });
            Remote stub = UnicastRemoteObject.exportObject(server.implementation, exportPort(problem.port()), null, sockets, info -> {
                if (info.depth() > 8 || info.references() > 128 || info.streamBytes() > Flow.FRAME || info.arrayLength() > Flow.FRAME)
                    return ObjectInputFilter.Status.REJECTED;
                Class<?> type = info.serialClass();
                if (type == null) return ObjectInputFilter.Status.UNDECIDED;
                boolean list = problem.variant().equals("rmi-data") && (type == java.util.ArrayList.class
                        || type == Object[].class && info.arrayLength() >= 0);
                return list || type == byte[].class || type == String.class || type == Integer.class || type == Number.class
                        || type == problem.model() ? ObjectInputFilter.Status.ALLOWED : ObjectInputFilter.Status.REJECTED;
            });
            registry.rebind(name, stub);
            return server;
        } catch (IOException | RuntimeException error) {
            server.close();
            throw error;
        }
    }

    @Override public void close() {
        unexport(implementation);
        unexport(registry);
    }

    private static void unexport(Remote remote) {
        if (remote != null) {
            try { UnicastRemoteObject.unexportObject(remote, true); }
            catch (NoSuchObjectException ignored) { }
        }
    }
}
