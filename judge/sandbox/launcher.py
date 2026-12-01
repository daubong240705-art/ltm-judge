import array
import os
import signal
import socket
import struct
import subprocess
import sys
import time


SOCKET = "/tmp/judge-launch.sock"
JUDGE = 10001
CLIENT = 10002
OUTPUT = "/work/out/result.json"


def unprivileged(uid):
    return ["setpriv", f"--reuid={uid}", f"--regid={uid}", "--clear-groups",
            "--inh-caps=-all", "--bounding-set=-all", "--no-new-privs"]


def reap_submissions():
    deadline = time.monotonic() + 2
    while True:
        remaining = False
        for entry in os.scandir("/proc"):
            if not entry.name.isdecimal():
                continue
            try:
                with open(f"/proc/{entry.name}/status", encoding="ascii", errors="replace") as status:
                    uid = next((line for line in status if line.startswith("Uid:")), None)
                if uid is not None and int(uid.split()[1]) == CLIENT:
                    try:
                        if os.waitpid(int(entry.name), os.WNOHANG)[0] != 0:
                            continue
                    except ChildProcessError:
                        pass
                    os.kill(int(entry.name), signal.SIGKILL)
                    remaining = True
            except (FileNotFoundError, ProcessLookupError):
                pass
        if not remaining:
            return
        if time.monotonic() >= deadline:
            raise RuntimeError("Không dọn được tiến trình bài nộp.")
        time.sleep(0.02)


def serve(connection):
    _, uid, _ = struct.unpack("3i", connection.getsockopt(socket.SOL_SOCKET, socket.SO_PEERCRED, 12))
    if uid != JUDGE:
        return
    fds = array.array("i")
    message, ancillary, flags, _ = connection.recvmsg(8192, socket.CMSG_SPACE(2 * fds.itemsize))
    for level, kind, data in ancillary:
        if level == socket.SOL_SOCKET and kind == socket.SCM_RIGHTS:
            fds.frombytes(data[:len(data) - len(data) % fds.itemsize])
    try:
        if not message and not fds:
            return
        if flags & (socket.MSG_TRUNC | socket.MSG_CTRUNC) or len(fds) != 2:
            raise ValueError("Yêu cầu khởi chạy không hợp lệ.")
        classes, heap, main, *protocol = message.decode().split("\0")
        if not classes.startswith("/tmp/") or not heap.isdecimal() or not 1 <= int(heap) <= 512 or main.startswith("-"):
            raise ValueError("Tham số khởi chạy không hợp lệ.")
        env = {key: os.environ[key] for key in ("PATH", "LANG", "SELFTEST_ID", "SELFTEST_HOST") if key in os.environ}
        if protocol not in ([], ["soap"]):
            raise ValueError("Classpath không hợp lệ.")
        classpath = classes + (":/opt/judge/ws/client.jar:/opt/judge/ws/lib/*" if protocol else "")
        command = unprivileged(CLIENT) + ["java", f"-Xmx{heap}m", "-XX:ActiveProcessorCount=1",
                                         "-Dfile.encoding=UTF-8", "-classpath", classpath, main]
        with subprocess.Popen(command, cwd="/work/submission", env=env, stdin=subprocess.DEVNULL,
                              stdout=fds[0], stderr=fds[1], start_new_session=True) as process:
            connection.settimeout(0.05)
            while process.poll() is None:
                try:
                    connection.recv(1)
                    if process.poll() is None:
                        process.kill()
                    break
                except ConnectionResetError:
                    if process.poll() is None:
                        process.kill()
                    break
                except TimeoutError:
                    pass
            code = process.wait()
        reap_submissions()
        try:
            connection.send(bytes([code if 0 <= code <= 255 else 1]))
        except (BrokenPipeError, ConnectionResetError):
            pass
    finally:
        for fd in fds:
            os.close(fd)


def supervise(arguments):
    with socket.socket(socket.AF_UNIX, socket.SOCK_SEQPACKET) as listener:
        os.setegid(JUDGE)
        try:
            os.umask(0o117)
            listener.bind(SOCKET)
        finally:
            os.umask(0o022)
            os.setegid(0)
        listener.listen(1)
        listener.settimeout(0.1)
        command = unprivileged(JUDGE) + ["java", "-XX:ActiveProcessorCount=1", "-Djava.net.preferIPv4Stack=true", "-jar", "/opt/judge/judge.jar",
                                       "--submission-dir", "/work/submission", "--output", OUTPUT,
                                       "--context-file", "/work/submission/context.json",
                                       "--seed-file", "/work/submission/fixture-seed.json", "--bind", "0.0.0.0",
                                       "--sandbox-launch", "true", *arguments]
        harness = subprocess.Popen(command, stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL)
        while harness.poll() is None:
            try:
                connection, _ = listener.accept()
            except TimeoutError:
                continue
            with connection:
                connection.settimeout(2)
                serve(connection)
        if harness.wait() != 0:
            return 2
    os.execvp("setpriv", unprivileged(JUDGE) + ["cat", OUTPUT])


def client(arguments):
    with socket.socket(socket.AF_UNIX, socket.SOCK_SEQPACKET) as connection:
        connection.connect(SOCKET)
        connection.sendmsg(["\0".join(arguments).encode()],
                           [(socket.SOL_SOCKET, socket.SCM_RIGHTS, array.array("i", [1, 2]))])
        status = connection.recv(1)
        return status[0] if status else 125


if __name__ == "__main__":
    sys.exit({"supervise": supervise, "client": client}[sys.argv[1]](sys.argv[2:]))
