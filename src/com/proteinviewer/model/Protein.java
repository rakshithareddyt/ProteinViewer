package com.proteinviewer.model;

import java.util.ArrayList;
import java.util.List;

public class Protein {
    private String pdbId;
    private String title;
    private String depositionDate;
    private String releaseDate;
    private String experimentalMethod;
    private String organism;
    private String classification;
    private String description;
    private double resolution;
    private int atomCount;
    private int residueCount;
    private List<String> authors;
    private List<Chain> chains;

    public Protein() {
        this.authors = new ArrayList<String>();
        this.chains = new ArrayList<Chain>();
    }

    public Protein(String pdbId) {
        this();
        this.pdbId = pdbId;
    }

    public String getPdbId() {
        return pdbId;
    }

    public void setPdbId(String pdbId) {
        this.pdbId = pdbId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDepositionDate() {
        return depositionDate;
    }

    public void setDepositionDate(String depositionDate) {
        this.depositionDate = depositionDate;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getExperimentalMethod() {
        return experimentalMethod;
    }

    public void setExperimentalMethod(String experimentalMethod) {
        this.experimentalMethod = experimentalMethod;
    }

    public String getOrganism() {
        return organism;
    }

    public void setOrganism(String organism) {
        this.organism = organism;
    }

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getResolution() {
        return resolution;
    }

    public void setResolution(double resolution) {
        this.resolution = resolution;
    }

    public int getAtomCount() {
        return atomCount;
    }

    public void setAtomCount(int atomCount) {
        this.atomCount = atomCount;
    }

    public int getResidueCount() {
        return residueCount;
    }

    public void setResidueCount(int residueCount) {
        this.residueCount = residueCount;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public void setAuthors(List<String> authors) {
        this.authors = authors == null ? new ArrayList<String>() : authors;
    }

    public List<Chain> getChains() {
        return chains;
    }

    public void setChains(List<Chain> chains) {
        this.chains = chains == null ? new ArrayList<Chain>() : chains;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"pdbId\":\"").append(safe(pdbId)).append("\",");
        sb.append("\"title\":\"").append(safe(title)).append("\",");
        sb.append("\"depositionDate\":\"").append(safe(depositionDate)).append("\",");
        sb.append("\"releaseDate\":\"").append(safe(releaseDate)).append("\",");
        sb.append("\"experimentalMethod\":\"").append(safe(experimentalMethod)).append("\",");
        sb.append("\"organism\":\"").append(safe(organism)).append("\",");
        sb.append("\"classification\":\"").append(safe(classification)).append("\",");
        sb.append("\"description\":\"").append(safe(description)).append("\",");
        sb.append("\"resolution\":").append(resolution).append(",");
        sb.append("\"atomCount\":").append(atomCount).append(",");
        sb.append("\"residueCount\":").append(residueCount).append(",");

        sb.append("\"authors\":[");
        for (int i = 0; i < authors.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append("\"").append(safe(authors.get(i))).append("\"");
        }
        sb.append("],");

        sb.append("\"chains\":[");
        for (int i = 0; i < chains.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            Chain chain = chains.get(i);
            sb.append("{");
            sb.append("\"chainId\":\"").append(safe(chain.getChainId())).append("\",");
            sb.append("\"entityType\":\"").append(safe(chain.getEntityType())).append("\",");
            sb.append("\"sequence\":\"").append(safe(chain.getSequence())).append("\",");
            sb.append("\"length\":").append(chain.getLength());
            sb.append("}");
        }
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }

    private String safe(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    public static class Chain {
        private String chainId;
        private String entityType;
        private String sequence;
        private int length;

        public Chain(String chainId, String entityType, int length) {
            this.chainId = chainId;
            this.entityType = entityType;
            this.length = length;
            this.sequence = "";
        }

        public String getChainId() {
            return chainId;
        }

        public void setChainId(String chainId) {
            this.chainId = chainId;
        }

        public String getEntityType() {
            return entityType;
        }

        public void setEntityType(String entityType) {
            this.entityType = entityType;
        }

        public String getSequence() {
            return sequence;
        }

        public void setSequence(String sequence) {
            this.sequence = sequence == null ? "" : sequence;
        }

        public int getLength() {
            return length;
        }

        public void setLength(int length) {
            this.length = length;
        }
    }
}
