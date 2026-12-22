# Image de l'API, construite à partir du jar produit par Maven (mvn verify).
# Le jar est découpé en couches (dépendances / loader / application) :
# une nouvelle version ne fait changer que la petite couche "application".

FROM eclipse-temurin:21-jre AS builder
WORKDIR /builder
COPY target/*.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:21-jre
WORKDIR /application

# Ne jamais tourner en root dans le conteneur
RUN groupadd --system spring && useradd --system --gid spring --no-create-home spring
USER spring

COPY --from=builder /builder/extracted/dependencies/ ./
COPY --from=builder /builder/extracted/spring-boot-loader/ ./
COPY --from=builder /builder/extracted/snapshot-dependencies/ ./
COPY --from=builder /builder/extracted/application/ ./

# La JVM dimensionne son tas d'après la limite mémoire du conteneur (pod Kubernetes)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "application.jar"]
