FROM tomee:10.3.0-jre17-webprofile

RUN groupadd --system tomee \
    && useradd --system --gid tomee --home-dir /usr/local/tomee --shell /usr/sbin/nologin tomee

COPY target/lib/postgresql.jar /usr/local/tomee/lib/postgresql.jar

RUN rm -rf /usr/local/tomee/webapps/*
COPY --chown=tomee:tomee target/application-*.war /usr/local/tomee/webapps/application.war

COPY docker/entrypoint.sh /usr/local/bin/entrypoint.sh
RUN chmod 755 /usr/local/bin/entrypoint.sh \
    && chmod 644 /usr/local/tomee/lib/postgresql.jar \
    && mv /usr/local/tomee/conf/system.properties /usr/local/tomee/conf/system.properties.base \
    && install -o tomee -g tomee -m 600 /dev/null /usr/local/tomee/conf/system.properties \
    && mkdir -p /usr/local/tomee/conf/Catalina/localhost /usr/local/tomee/conf/conf.d \
    && chown -R tomee:tomee /usr/local/tomee/conf/Catalina /usr/local/tomee/conf/conf.d \
        /usr/local/tomee/logs /usr/local/tomee/temp /usr/local/tomee/work /usr/local/tomee/webapps

USER tomee

EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=5s --start-period=25s --retries=6 \
    CMD curl -fsS --max-time 4 http://localhost:8080/application/health >/dev/null || exit 1

ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
