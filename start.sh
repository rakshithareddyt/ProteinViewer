#!/bin/sh
set -e

mkdir -p out
javac -d out src/com/proteinviewer/model/Protein.java src/com/proteinviewer/api/PDBFetcher.java src/com/proteinviewer/parser/JSONParser.java src/com/proteinviewer/server/LocalServer.java src/com/proteinviewer/Main.java
exec java -cp out com.proteinviewer.Main
