FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
RUN apt-get update && apt-get install -y --no-install-recommends curl unzip ca-certificates \
    && curl --fail --silent --show-error --location --retry 3 \
       https://repo1.maven.org/maven2/com/sun/xml/ws/jaxws-ri/2.3.7/jaxws-ri-2.3.7.zip -o /tmp/jaxws-ri.zip \
    && echo '6877dbe32b86c5c133884d9d323823d827ac183f  /tmp/jaxws-ri.zip' | sha1sum -c - \
    && unzip -q /tmp/jaxws-ri.zip 'jaxws-ri/lib/*.jar' -d /src/third_party \
    && rm /tmp/jaxws-ri.zip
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
COPY --from=build /src/judge/build/ws /opt/judge/ws
COPY judge/sandbox/entrypoint.sh judge/sandbox/launcher.py /opt/judge/
RUN chgrp judge /opt/judge/judge.jar && chmod 0640 /opt/judge/judge.jar
ENTRYPOINT ["/bin/sh", "/opt/judge/entrypoint.sh"]
