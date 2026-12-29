FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn -B verify

FROM tomcat:10.1-jdk21-temurin

# Resolve process environment variables in Tomcat's JNDI configuration.
ENV CATALINA_OPTS="-Duser.timezone=Asia/Ho_Chi_Minh -Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource"

# Tomcat's JNDI DataSource uses the PostgreSQL driver declared as provided in pom.xml.
COPY --from=build /root/.m2/repository/org/postgresql/postgresql/42.7.8/postgresql-42.7.8.jar /usr/local/tomcat/lib/
COPY --from=build /app/target/lunea.war /usr/local/tomcat/webapps/lunea.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
