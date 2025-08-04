package com.sn.darkdata.dto;

import java.util.List;
import java.util.UUID;


public class NlpResult {
    private UUID fileId;
    private List<SentenceData> sentences;

    public NlpResult(UUID fileId, List<SentenceData> sentences) {
        this.fileId = fileId;
        this.sentences = sentences;
    }
    public NlpResult() {
    }
    public UUID getFileId() {
        return fileId;
    }
    public void setFileId(UUID fileId) {
        this.fileId = fileId;
    }
    public List<SentenceData> getSentences() {
        return sentences;
    }
    public void setSentences(List<SentenceData> sentences) {
        this.sentences = sentences;
    }

    public static class SentenceData {
        private String sentence;
        private List<TokenEntity> entities;
        public SentenceData(String sentence, List<TokenEntity> entities) {
            this.sentence = sentence;
            this.entities = entities;
        }
        public SentenceData() {
        }
        public String getSentence() {
            return sentence;
        }
        public void setSentence(String sentence) {
            this.sentence = sentence;
        }
        public List<TokenEntity> getEntities() {
            return entities;
        }
        public void setEntities(List<TokenEntity> entities) {
            this.entities = entities;
        }
    }

    public static class TokenEntity {
        private String token;
        private String entityType; // e.g., "PERSON", "DATE", "LOCATION"

        public TokenEntity(String token, String entityType) {
            this.token = token;
            this.entityType = entityType;
        }

        public TokenEntity() {
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getEntityType() {
            return entityType;
        }

        public void setEntityType(String entityType) {
            this.entityType = entityType;
        }
    }
}
