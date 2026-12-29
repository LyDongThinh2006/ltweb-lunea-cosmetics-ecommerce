
# Stage 1: Build application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B verify

# Stage 2: Run application
FROM tomcat:10.1-jdk21-temurin

# Default HTTP port
ENV PORT=8080

# Timezone and JNDI environment variable configuration
ENV CATALINA_OPTS="-Duser.timezone=Asia/Ho_Chi_Minh -Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource"

# Disable shutdown port and configure HTTP connector
RUN sed -i 's/<Server port="8005"/<Server port="-1"/' \
        "$CATALINA_HOME/conf/server.xml" \
    && sed -i 's/<Connector port="8080"/<Connector address="0.0.0.0" port="${PORT}"/' \
        "$CATALINA_HOME/conf/server.xml" \
    && grep -F '<Server port="-1"' "$CATALINA_HOME/conf/server.xml" \
    && grep -F 'address="0.0.0.0" port="${PORT}"' "$CATALINA_HOME/conf/server.xml"

# PostgreSQL driver for Tomcat JNDI DataSource
COPY --from=build /root/.m2/repository/org/postgresql/postgresql/42.7.8/postgresql-42.7.8.jar /usr/local/tomcat/lib/

# Deploy LUNEA application
COPY --from=build /app/target/lunea.war /usr/local/tomcat/webapps/lunea.war

# Redirect root URL to LUNEA homepage
RUN mkdir -p "$CATALINA_HOME/webapps/ROOT" \
    && printf '%s\n' \
        '<%@ page session="false" %><% response.setStatus(302); response.setHeader("Location", "/lunea/home"); %>' \
        > "$CATALINA_HOME/webapps/ROOT/index.jsp"

EXPOSE 8080

CMD ["catalina.sh", "run"]
