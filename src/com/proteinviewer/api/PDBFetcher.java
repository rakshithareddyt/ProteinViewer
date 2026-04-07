package com.proteinviewer.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class PDBFetcher {
    private static final String BASE_URL = "https://data.rcsb.org/rest/v1/core";
    private static final int TIMEOUT_MS = 10000;

    public String fetchEntry(String pdbId) throws IOException {
        return get(BASE_URL + "/entry/" + pdbId.toUpperCase());
    }

    public String fetchPolymerEntity(String pdbId, int entityId) throws IOException {
        return get(BASE_URL + "/polymer_entity/" + pdbId.toUpperCase() + "/" + entityId);
    }

    public String fetchAssembly(String pdbId, String assemblyId) throws IOException {
        return get(BASE_URL + "/assembly/" + pdbId.toUpperCase() + "/" + assemblyId);
    }

    private String get(String url) throws IOException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "ProteinViewer/1.0");

            int code = connection.getResponseCode();
            if (code == 200) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                return readStream(reader);
            }
            if (code == 404) {
                throw new IOException("PDB entry not found (404).");
            }
            throw new IOException("API request failed with HTTP status " + code + ".");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String readStream(BufferedReader reader) throws IOException {
        try {
            StringBuilder out = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                out.append(line);
            }
            return out.toString();
        } finally {
            reader.close();
        }
    }
}