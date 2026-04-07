# ProteinViewer

![Java](https://img.shields.io/badge/Java-JDK%208%2B-ED8B00?logo=openjdk&logoColor=white)
![Railway](https://img.shields.io/badge/Deploy-Railway-0B0D0E?logo=railway&logoColor=white)

ProteinViewer is a pure Java web application that accepts a PDB identifier, fetches real metadata from the RCSB PDB REST API, and renders a polished scientific dashboard for structural biology exploration. It includes a metadata API proxy built with `com.sun.net.httpserver` and an interactive NGL-powered 3D visualization panel in vanilla HTML/CSS/JS. The project is dependency-free, production-oriented, and deployable to Railway using plain `javac` compilation.

[Live Demo](https://proteinviewer-production.up.railway.app)

## Quick Verification (For Reviewer)

1. Open the app directly: [https://proteinviewer-production.up.railway.app](https://proteinviewer-production.up.railway.app)
2. Health endpoint check: [https://proteinviewer-production.up.railway.app/health](https://proteinviewer-production.up.railway.app/health) -> expected response: `OK`
3. Try sample PDB IDs in the UI search box: `1HHO`, `6VXX`, `1TIM`, `1CRN`
4. Confirm both metadata panel and 3D structure load successfully

## Project Structure

```text
ProteinViewer/
+-- src/com/proteinviewer/
¦   +-- Main.java                          # Application entry point and lifecycle hook
¦   +-- model/Protein.java                 # Domain model + nested Chain model + manual JSON output
¦   +-- api/PDBFetcher.java                # HTTP client for RCSB endpoints
¦   +-- parser/JSONParser.java             # Regex-based JSON extraction/mapping utilities
¦   +-- server/LocalServer.java            # Local HTTP server, API route handlers, static file serving
+-- frontend/
¦   +-- index.html                         # Full single-page scientific UI + NGL 3D viewer controls
+-- Procfile                               # Railway process definition
+-- nixpacks.toml                          # Railway/Nixpacks build + startup commands
+-- .gitignore                             # Build and IDE ignore rules
+-- README.md                              # Documentation
```

## Run Locally

From the project root:

```bash
mkdir -p out
javac -d out src/com/proteinviewer/model/Protein.java src/com/proteinviewer/api/PDBFetcher.java src/com/proteinviewer/parser/JSONParser.java src/com/proteinviewer/server/LocalServer.java src/com/proteinviewer/Main.java
java -cp out com.proteinviewer.Main
```

Then open `http://localhost:8080`.

## Deploy on Railway

1. Push this repository to GitHub.
2. Open [Railway](https://railway.app/) and create a new project.
3. Select **Deploy from GitHub Repo** and choose your ProteinViewer repo.
4. Railway detects `nixpacks.toml` and builds using the configured `javac` command.
5. Ensure the service exposes a web port (Railway provides `PORT` automatically).
6. After deployment, open the generated Railway domain URL.
7. Replace the README demo link with your live URL.

## Example PDB IDs

| PDB ID | Protein |
|---|---|
| 1HHO | Hemoglobin |
| 6VXX | SARS-CoV-2 Spike |
| 1CRN | Crambin |
| 1TIM | Triosephosphate isomerase |

## Java Package Overview

### `com.proteinviewer.model`
This package defines the core domain object used throughout the app: `Protein`. It stores parsed metadata fields, authors, and chain details, and includes a nested static `Chain` class for per-chain biological data. The model is responsible for producing valid JSON via manual string building with escaping helpers so no third-party serialization library is required.

### `com.proteinviewer.api`
This package contains `PDBFetcher`, a focused HTTP client that communicates with RCSB core endpoints using `HttpURLConnection`. It applies request headers, timeout protection, status-aware error handling, and safe stream reading. It isolates all remote API concerns from routing and UI logic.

### `com.proteinviewer.parser`
This package contains `JSONParser`, which maps raw API JSON into domain-level fields without external parsers. It uses regex-based extractors for strings, numbers, arrays, and entity counts, and exposes dedicated mapping methods for entry-level metadata and polymer chain information.

### `com.proteinviewer.server`
This package contains `LocalServer`, the lightweight backend built on `com.sun.net.httpserver.HttpServer`. It serves static frontend assets, exposes `/protein` and `/health` routes, handles CORS/preflight, coordinates fetch-parse workflows, and returns consistent JSON/text responses for browser clients.

## Technologies Used

- Java (JDK built-ins only)
- `com.sun.net.httpserver.HttpServer`
- `java.net.HttpURLConnection`
- `java.util.regex` for manual JSON parsing
- Vanilla HTML, CSS, JavaScript
- [NGL Viewer CDN](https://cdnjs.cloudflare.com/ajax/libs/ngl/2.0.0-dev.39/ngl.js)
- Railway deployment via `Procfile` + `nixpacks.toml`