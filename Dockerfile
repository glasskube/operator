FROM eclipse-temurin:17-jre-noble

COPY operator/build/install/operator/lib /opt/operator/lib
COPY operator/build/install/operator/bin /opt/operator/bin

USER 65532:65532
ENTRYPOINT ["/opt/operator/bin/operator"]
