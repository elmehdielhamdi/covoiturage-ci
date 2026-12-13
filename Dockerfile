FROM tomee:10-jre17-webprofile

COPY target/lib/postgresql.jar /usr/local/tomee/lib/postgresql.jar

RUN rm -rf /usr/local/tomee/webapps/ROOT /usr/local/tomee/webapps/application /usr/local/tomee/webapps/application.war
COPY target/application-*.war /usr/local/tomee/webapps/application.war

COPY docker/entrypoint.sh /usr/local/bin/entrypoint.sh
RUN chmod +x /usr/local/bin/entrypoint.sh

EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=5s --start-period=25s --retries=6 \
    CMD curl -fsS http://localhost:8080/application/login >/dev/null || exit 1

ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
