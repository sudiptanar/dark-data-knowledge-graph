package com.sn.darkdata.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
public class NlpEntity {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID fileId;

    @Column(length = 1000)
    private String sentence;

    private String token;
    private String entityType; // "PERSON", "LOCATION", etc. (nullable)

    private int sentenceIndex;

    public NlpEntity(UUID id, UUID fileId, String sentence, String token, String entityType, int sentenceIndex) {
        this.id = id;
        this.fileId = fileId;
        this.sentence = sentence;
        this.token = token;
        this.entityType = entityType;
        this.sentenceIndex = sentenceIndex;
    }
    public NlpEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getFileId() {
        return fileId;
    }

    public void setFileId(UUID fileId) {
        this.fileId = fileId;
    }

    public String getSentence() {
        return sentence;
    }

    public void setSentence(String sentence) {
        this.sentence = sentence;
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

    public int getSentenceIndex() {
        return sentenceIndex;
    }

    public void setSentenceIndex(int sentenceIndex) {
        this.sentenceIndex = sentenceIndex;
    }
}
