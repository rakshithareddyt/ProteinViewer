package com.proteinviewer.parser;

import com.proteinviewer.model.Protein;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JSONParser {
    public Protein parseEntry(String pdbId, String json) {
        Protein protein = new Protein(pdbId.toUpperCase());
        protein.setTitle(extractString(json, "title"));
        protein.setDepositionDate(extractString(json, "deposit_date"));
        protein.setReleaseDate(extractString(json, "initial_release_date"));
        protein.setExperimentalMethod(extractString(json, "method"));
        protein.setClassification(extractString(json, "pdbx_keywords"));
        protein.setDescription(extractString(json, "pdbx_description"));
        protein.setResolution(extractDouble(json, "ls_d_res_high"));
        protein.setAtomCount(extractInt(json, "deposited_atom_count"));
        protein.setResidueCount(extractInt(json, "deposited_modeled_polymer_monomer_count"));
        protein.setAuthors(extractStringArray(json, "name"));

        String organism = extractString(json, "ncbi_scientific_name");
        if (organism.isEmpty()) {
            organism = extractString(json, "scientific_name");
        }
        protein.setOrganism(organism);
        return protein;
    }

    public Protein.Chain parseChain(String json, String chainId) {
        String type = extractString(json, "entity_poly_type");
        if (type.isEmpty()) {
            type = extractString(json, "type");
        }
        String seq = extractString(json, "pdbx_seq_one_letter_code_can");
        seq = seq.replaceAll("\\s+", "");
        int length = seq.length();
        Protein.Chain chain = new Protein.Chain(chainId, type, length);
        chain.setSequence(seq);
        return chain;
    }

    public String extractString(String json, String key) {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (m.find()) {
            String val = m.group(1);
            return val.replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .replace("\\t", "\t")
                    .trim();
        }
        return "";
    }

    public int extractInt(String json, String key) {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    public double extractDouble(String json, String key) {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (m.find()) {
            try {
                return Double.parseDouble(m.group(1));
            } catch (NumberFormatException ignored) {
                return 0.0;
            }
        }
        return 0.0;
    }

    public List<String> extractStringArray(String json, String key) {
        Set<String> unique = new LinkedHashSet<String>();
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"";
        Matcher m = Pattern.compile(pattern).matcher(json);
        while (m.find()) {
            String value = m.group(1)
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .trim();
            if (!value.isEmpty()) {
                unique.add(value);
            }
        }
        return new ArrayList<String>(unique);
    }

    public int extractEntityCount(String json) {
        int count = extractInt(json, "polymer_entity_count");
        if (count < 1) {
            Matcher matcher = Pattern.compile("\"entity_id\"\\s*:\\s*\"?(\\d+)\"?").matcher(json);
            while (matcher.find()) {
                try {
                    int entity = Integer.parseInt(matcher.group(1));
                    if (entity > count) {
                        count = entity;
                    }
                } catch (NumberFormatException ignored) {
                    // ignore malformed numbers and keep searching
                }
            }
        }
        return Math.max(1, count);
    }
}