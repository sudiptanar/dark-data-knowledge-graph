package com.sn.darkdata.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.util.UUID;

@Entity
public class OCRResult {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID fileId;          // reference to ImageMetadata or DocumentMetadata

    @Column(columnDefinition = "TEXT")
    private String text;

    private int x;
    private int y;
    private int width;
    private int height;

    private String sourceType;   // "image", "pdf", etc.

    public OCRResult(UUID id, UUID fileId, String text, int x, int y, int width, int height, String sourceType) {
        this.id = id;
        this.fileId = fileId;
        this.text = text;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.sourceType = sourceType;
    }

    public OCRResult() {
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

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
}
