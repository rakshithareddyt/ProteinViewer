FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

COPY src ./src
RUN mkdir -p out && \
    javac -d out src/com/proteinviewer/model/Protein.java src/com/proteinviewer/api/PDBFetcher.java src/com/proteinviewer/parser/JSONParser.java src/com/proteinviewer/server/LocalServer.java src/com/proteinviewer/Main.java

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/out ./out
COPY frontend ./frontend

ENV PORT=8080
EXPOSE 8080

CMD ["java", "-cp", "out", "com.proteinviewer.Main"]
