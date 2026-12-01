package judge;

import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.channels.*;
import java.nio.charset.*;
import java.util.*;
import java.util.concurrent.*;
import static judge.Flow.*;
import static judge.Json.*;

final class Wire implements Closeable {
    static final int DATAGRAM = 65507;
    static final class Protocol extends IOException {}
    Registry registry;
    final ServerSocket listener;
    final DatagramSocket datagram;
    final Selector aliasSelector;
    final List<DatagramChannel> aliases = new ArrayList<>();
    final PacketInput input = new PacketInput();
    final Map<String,byte[]> ids = new HashMap<>();
    volatile Socket socket;
    volatile boolean closed;
    volatile boolean peer;
    volatile long deadline;
    SocketAddress address;
    DatagramChannel replyChannel;
    OutputStream output;
    ObjectOutputStream objectsOut;
    ObjectInputStream objectsIn;
    final ByteArrayOutputStream objectBytes = new ByteArrayOutputStream();
    byte[] sent;
    BlockingQueue<byte[]> incoming;

    Wire(Registry registry, Socket socket, InputStream source) throws IOException {
        this.registry = registry;
        this.listener = null;
        this.datagram = null;
        this.aliasSelector = null;
        this.socket = socket;
        this.output = socket.getOutputStream();
        this.input.source = source;
    }

    Wire(Registry registry, DatagramSocket socket, SocketAddress address, BlockingQueue<byte[]> incoming) {
        this.registry = registry;
        this.listener = null;
        this.datagram = socket;
        this.aliasSelector = null;
        this.address = address;
        this.incoming = incoming;
    }

    Wire(Registry registry, InetAddress bind) throws IOException {
        this.registry = registry;
        InetSocketAddress endpoint = new InetSocketAddress(bind, registry.port());
        if (registry.variant().startsWith("tcp")) {
            datagram = null;
            aliasSelector = null;
            listener = new ServerSocket();
            try { listener.setReuseAddress(true); listener.bind(endpoint); }
            catch (IOException error) { listener.close(); throw error; }
        } else {
            listener = null;
            if (bind.isAnyLocalAddress()) {
                datagram = null;
                aliasSelector = Selector.open();
                try {
                    for (InetAddress alias : NetworkInterface.getByName("lo").inetAddresses().toList()) {
                        if (!(alias instanceof Inet4Address)) continue;
                        var channel = DatagramChannel.open(StandardProtocolFamily.INET);
                        aliases.add(channel);
                        channel.bind(new InetSocketAddress(alias, registry.port()));
                        channel.configureBlocking(false).register(aliasSelector, SelectionKey.OP_READ);
                    }
                    if (aliases.isEmpty()) throw new SocketException();
                } catch (IOException | RuntimeException error) { close(); throw error; }
            } else {
                aliasSelector = null;
                datagram = new DatagramSocket(endpoint);
            }
        }
    }

    boolean isDatagram() { return listener == null && socket == null; }

    int remaining() throws SocketTimeoutException {
        long nanos = deadline - System.nanoTime();
        if (nanos <= 0) throw new SocketTimeoutException();
        return (int) Math.min(60000, (nanos + 999999) / 1000000);
    }

    void accept() throws IOException {
        if (listener == null) return;
        listener.setSoTimeout(remaining());
        Socket accepted = listener.accept();
        synchronized (this) {
            if (closed) { accepted.close(); throw new SocketException(); }
            socket = accepted;
        }
        peer = true;
        output = socket.getOutputStream();
        input.source = new BufferedInputStream(socket.getInputStream());
    }

    void handshake() throws IOException {
        if (!registry.variant().equals("tcp-object")) return;
        startObjects();
        objectsIn = filtered(input, registry.model());
    }

    void startObjects() throws IOException {
        objectsOut = new ObjectOutputStream(new OutputStream() {
            @Override public void write(int value) throws IOException {
                output.write(value);
                objectBytes.write(value);
            }
            @Override public void write(byte[] bytes, int offset, int length) throws IOException {
                output.write(bytes, offset, length);
                objectBytes.write(bytes, offset, length);
            }
            @Override public void flush() throws IOException { output.flush(); }
        });
        objectsOut.flush();
    }

    static ObjectInputStream filtered(InputStream source, Class<?> model) throws IOException {
        return filtered(source, () -> model);
    }

    static ObjectInputStream filtered(InputStream source, java.util.function.Supplier<Class<?>> allowed) throws IOException {
        ObjectInputStream stream = new ObjectInputStream(source) {
            @Override protected Class<?> resolveProxyClass(String[] names) throws IOException { throw new Protocol(); }
            @Override protected Class<?> resolveClass(ObjectStreamClass descriptor) throws IOException {
                Class<?> model = allowed.get();
                if (model == null || !descriptor.getName().equals(model.getName())) throw new Protocol();
                var local = ObjectStreamClass.lookup(model);
                if (local.getSerialVersionUID() != descriptor.getSerialVersionUID() || !Arrays.equals(
                        Arrays.stream(local.getFields()).map(ObjectStreamField::toString).toArray(),
                        Arrays.stream(descriptor.getFields()).map(ObjectStreamField::toString).toArray())) throw new Protocol();
                return model;
            }
        };
        stream.setObjectInputFilter(info -> info.depth() > 4 || info.references() > 128 || info.streamBytes() > 4L * FRAME
                || info.arrayLength() >= 0 || (info.serialClass() != null && info.serialClass() != allowed.get() && info.serialClass() != String.class)
                ? ObjectInputFilter.Status.REJECTED : ObjectInputFilter.Status.ALLOWED);
        return stream;
    }

    static byte[] bytes(Object value) { return value instanceof byte[] raw ? raw : str(value).getBytes(StandardCharsets.UTF_8); }
    static String text(byte[] raw) throws CharacterCodingException {
        return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(raw)).toString();
    }
    static byte[] join(byte[] left, byte[] right) {
        byte[] result = Arrays.copyOf(left, left.length + right.length);
        System.arraycopy(right, 0, result, left.length, right.length);
        return result;
    }
    static byte[] encode(Step step, Object value) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (DataOutputStream data = new DataOutputStream(buffer)) {
            switch (step.type()) {
                case "bytes" -> {
                    data.write(bytes(value));
                    if (frameMode(step).equals("delimiter")) data.write(bytes(obj(step.data().get("framing")).get("delimiter")));
                }
                case "line" -> { data.write(bytes(value)); data.writeByte('\n'); }
                case "utf" -> data.writeUTF(str(value));
                case "int" -> data.writeInt(integer(value));
                case "long" -> data.writeLong(new java.math.BigDecimal(value.toString()).longValueExact());
                case "float" -> { float number = ((Number) value).floatValue(); require(Float.isFinite(number)); data.writeFloat(number); }
                case "double" -> { double number = ((Number) value).doubleValue(); require(Double.isFinite(number)); data.writeDouble(number); }
                case "object", "udpObject" -> {
                    try (var objects = new ObjectOutputStream(data)) { objects.writeObject(value); }
                }
                case "udpText" -> data.write(bytes(value));
                default -> throw new IllegalArgumentException();
            }
        }
        return buffer.toByteArray();
    }
    private byte[] packet() throws IOException {
        if (incoming != null) {
            try {
                byte[] raw = incoming.poll(remaining(), TimeUnit.MILLISECONDS);
                if (raw == null) throw new SocketTimeoutException();
                input.record.writeBytes(raw);
                return raw;
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new SocketException();
            }
        }
        if (aliasSelector != null) return aliasPacket();
        byte[] buffer = new byte[DATAGRAM + 1];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        while (true) {
            datagram.setSoTimeout(remaining());
            datagram.receive(packet);
            if (address != null && !address.equals(packet.getSocketAddress())) {
                packet.setLength(buffer.length);
                continue;
            }
            peer = true;
            address = packet.getSocketAddress();
            byte[] raw = Arrays.copyOfRange(buffer, packet.getOffset(), packet.getOffset() + packet.getLength());
            input.record.writeBytes(raw);
            if (raw.length > DATAGRAM) throw new Protocol();
            return raw;
        }
    }

    private byte[] aliasPacket() throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(DATAGRAM + 1);
        try {
            while (true) {
                aliasSelector.select(remaining());
                var ready = aliasSelector.selectedKeys().iterator();
                while (ready.hasNext()) {
                    var channel = (DatagramChannel) ready.next().channel();
                    ready.remove();
                    buffer.clear();
                    SocketAddress sender = channel.receive(buffer);
                    if (sender == null || address != null && (!address.equals(sender) || channel != replyChannel)) continue;
                    peer = true;
                    address = sender;
                    replyChannel = channel;
                    byte[] raw = Arrays.copyOf(buffer.array(), buffer.position());
                    input.record.writeBytes(raw);
                    if (raw.length > DATAGRAM) throw new Protocol();
                    return raw;
                }
            }
        } catch (ClosedSelectorException error) { throw new SocketException(); }
    }
    void send(Step step, Object value, byte[] payload, byte[] id) throws IOException {
        if (isDatagram()) {
            ids.put(str(obj(step.data().get("requestId")).get("key")), id);
            sent = join(id, payload);
            remaining();
            if (replyChannel == null) datagram.send(new DatagramPacket(sent, sent.length, address));
            else if (replyChannel.send(ByteBuffer.wrap(sent), address) != sent.length) throw new SocketException();
        } else if (objectsOut != null) {
            objectBytes.reset();
            try {
                objectsOut.writeUnshared(value);
                objectsOut.flush();
            } finally { sent = objectBytes.toByteArray(); }
        } else {
            sent = payload;
            output.write(payload);
            output.flush();
            if (step.type().equals("bytes") && frameMode(step).equals("eof")) socket.shutdownOutput();
        }
    }
    Object read(Step step, int length, boolean crlf, Object expected) throws IOException, ClassNotFoundException {
        if (isDatagram()) {
            byte[] raw = packet();
            if (step.op().equals("expectCode")) return text(raw);
            byte[] id = ids.get(str(obj(step.data().get("requestId")).get("key")));
            if (raw.length < id.length || Arrays.mismatch(raw, 0, id.length, id, 0, id.length) != -1) throw new Protocol();
            byte[] body = Arrays.copyOfRange(raw, id.length, raw.length);
            if (step.type().equals("udpText")) return text(body);
            ByteArrayInputStream buffer = new ByteArrayInputStream(body);
            try (var stream = filtered(buffer, registry.model())) {
                Object value = root(stream.readObject(), registry.model());
                if (buffer.available() != 0) throw new Protocol();
                return value;
            }
        }
        DataInputStream data = new DataInputStream(input);
        return switch (step.type()) {
            case "bytes" -> {
                byte[] raw = switch (frameMode(step)) {
                    case "fixedBytes" -> {
                        byte[] fixed = data.readNBytes(length);
                        if (fixed.length != length) throw new EOFException();
                        yield fixed;
                    }
                    case "delimiter" -> until(bytes(obj(step.data().get("framing")).get("delimiter")), false);
                    default -> {
                        byte[] result = until(new byte[0], true);
                        if (result.length == 0 && bytes(expected).length != 0) throw new EOFException();
                        yield result;
                    }
                };
                yield expected instanceof byte[] ? raw : text(raw);
            }
            case "line" -> {
                String line = text(until(new byte[]{'\n'}, false));
                if (crlf && line.endsWith("\r")) line = line.substring(0, line.length() - 1);
                if (line.indexOf('\r') >= 0) throw new Protocol();
                yield line;
            }
            case "utf" -> data.readUTF();
            case "int" -> data.readInt(); case "long" -> data.readLong();
            case "float" -> data.readFloat(); case "double" -> data.readDouble();
            case "object" -> root(objectsIn.readObject(), step.op().equals("expectCode") ? String.class : registry.model());
            case "close" -> { if (input.read() != -1) throw new Protocol(); yield null; }
            default -> throw new IllegalArgumentException();
        };
    }
    private static Object root(Object value, Class<?> type) throws Protocol {
        if (value == null || value.getClass() != type) throw new Protocol();
        return value;
    }
    private byte[] until(byte[] delimiter, boolean eof) throws IOException {
        int[] prefix = new int[delimiter.length];
        for (int index = 1, matched = 0; index < delimiter.length; index++) {
            while (matched > 0 && delimiter[matched] != delimiter[index]) matched = prefix[matched - 1];
            if (delimiter[matched] == delimiter[index]) matched++;
            prefix[index] = matched;
        }
        int matched = 0;
        while (true) {
            int next = input.read();
            if (next == -1) {
                if (eof) return input.record.toByteArray();
                throw new EOFException();
            }
            if (eof) continue;
            while (matched > 0 && (delimiter[matched] & 255) != next) matched = prefix[matched - 1];
            if ((delimiter[matched] & 255) == next && ++matched == delimiter.length)
                return Arrays.copyOf(input.record.toByteArray(), input.record.size() - delimiter.length);
        }
    }

    final class PacketInput extends InputStream {
        InputStream source;
        int limit = FRAME;
        final ByteArrayOutputStream record = new ByteArrayOutputStream();
        @Override public int read() throws IOException {
            byte[] single = new byte[1];
            return read(single, 0, 1) == -1 ? -1 : single[0] & 255;
        }
        @Override public int read(byte[] buffer, int offset, int length) throws IOException {
            if (length == 0) return 0;
            socket.setSoTimeout(remaining());
            int budget = limit - record.size();
            int count = source.read(buffer, offset, Math.min(length, Math.max(1, budget)));
            if (count > budget) throw new Protocol();
            if (count > 0) record.write(buffer, offset, count);
            return count;
        }
    }
    @Override public synchronized void close() {
        closed = true;
        if (datagram != null && incoming == null) datagram.close();
        try { if (aliasSelector != null) aliasSelector.close(); } catch (IOException ignored) {}
        for (DatagramChannel channel : aliases) try { channel.close(); } catch (IOException ignored) {}
        try { if (listener != null) listener.close(); } catch (IOException ignored) {}
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }
}
