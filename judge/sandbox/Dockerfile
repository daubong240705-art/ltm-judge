FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY judge/tools/Build.java judge/tools/Build.java
COPY judge/src judge/src
COPY problems problems
RUN java judge/tools/Build.java

FROM eclipse-temurin:21-jdk
RUN apt-get update && apt-get install -y --no-install-recommends iproute2 util-linux python3 \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd -g 10001 judge && useradd -M -u 10001 -g 10001 judge \
    && groupadd -g 10002 submission && useradd -M -u 10002 -g 10002 submission \
    && mkdir -p /work/submission /work/out /opt/judge
COPY --from=build /src/judge/build/judge.jar /opt/judge/judge.jar
COPY judge/sandbox/entrypoint.sh judge/sandbox/launcher.py /opt/judge/
RUN chgrp judge /opt/judge/judge.jar && chmod 0640 /opt/judge/judge.jar
ENTRYPOINT ["/bin/sh", "/opt/judge/entrypoint.sh"]
