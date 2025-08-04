package com.sn.darkdata.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class LogEvent {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID fileId;
    private String logType;       // "apache", "app"
    private String rawLine;

    private LocalDateTime timestamp;
    private String level;
    private String message;

    private String url;
    private String method;
    private String ip;
    private Integer status;
    private Integer size;

    public LogEvent(UUID id, UUID fileId, String logType, String rawLine, LocalDateTime timestamp, String level, String message, String url, String method, String ip, Integer status, Integer size) {
        this.id = id;
        this.fileId = fileId;
        this.logType = logType;
        this.rawLine = rawLine;
        this.timestamp = timestamp;
        this.level = level;
        this.message = message;
        this.url = url;
        this.method = method;
        this.ip = ip;
        this.status = status;
        this.size = size;
    }
    public LogEvent() {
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

    public String getLogType() {
        return logType;
    }

    public void setLogType(String logType) {
        this.logType = logType;
    }

    public String getRawLine() {
        return rawLine;
    }

    public void setRawLine(String rawLine) {
        this.rawLine = rawLine;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }
}
