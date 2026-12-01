package judge;

import java.io.*;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.*;
import static judge.Json.*;

final class ExamApi implements AutoCloseable {
    private static final int CAPACITY = 512;
    private final ExamServer.Config config;
    private final HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(1)).build();
    private final BlockingQueue<String> pending = new ArrayBlockingQueue<>(CAPACITY);
    private final Semaphore slots = new Semaphore(CAPACITY);
    private final Thread sender;

    ExamApi(ExamServer.Config config) {
        this.config = config;
        sender = Thread.ofVirtual().name("exam-attempt-delivery").start(this::deliver);
    }

    private HttpRequest request(String path, String payload, Duration timeout) {
        var request = HttpRequest.newBuilder(config.url().resolve("/api/internal/" + path)).timeout(timeout)
                .header("x-exam-server-token", config.token());
        return (payload == null ? request.GET() : request.header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))).build();
    }

    private Object result(String path, String payload, int limit, Duration timeout) throws IOException, InterruptedException {
        var future = client.sendAsync(request(path, payload, timeout), HttpResponse.BodyHandlers.ofString());
        try {
            var response = future.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
            if (response.statusCode() == 404 && path.equals("resolve")) return null;
            if (response.statusCode() != 200 || response.body().length() > limit) throw new IOException("Exam API: " + response.statusCode());
            return parse(response.body());
        } catch (ExecutionException | TimeoutException error) {
            throw new IOException(error);
        } finally { if (!future.isDone()) future.cancel(true); }
    }

    Object catalog() throws IOException, InterruptedException {
        IOException failure = null;
        for (int retry = 0; retry < 20; retry++) {
            try { return result("problems", null, 262144, Duration.ofSeconds(2)); }
            catch (IOException error) { failure = error; Thread.sleep(500); }
        }
        throw failure;
    }

    Object resolve(ExamServer.Identity identity) throws IOException, InterruptedException {
        return result("resolve", write(map("studentCode", identity.student(), "qCode", identity.code())), 1024, Duration.ofMillis(1500));
    }

    boolean reserve() { return slots.tryAcquire(); }
    void enqueue(Map<String,Object> attempt) { pending.add(write(attempt)); }

    private void deliver() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String payload = pending.take();
                try {
                    for (int retry = 0; ; retry++) {
                        try {
                            int status = client.send(request("attempts", payload, Duration.ofSeconds(2)), HttpResponse.BodyHandlers.discarding()).statusCode();
                            if (status >= 200 && status < 300) break;
                            if (status >= 400 && status < 500 && status != 429) {
                                ExamServer.log("API từ chối lưu lượt làm: HTTP " + status, null);
                                break;
                            }
                        } catch (IOException error) { ExamServer.log("Đang thử gửi lại lượt làm", error); }
                        Thread.sleep(Math.min(10000, 250L << Math.min(retry, 6)));
                    }
                } finally { slots.release(); }
            }
        } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
    }

    @Override public void close() { sender.interrupt(); client.shutdownNow(); }
}
