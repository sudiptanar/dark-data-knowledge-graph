package com.sn.darkdata.service;

import com.sn.darkdata.model.LogEvent;
import com.sn.darkdata.repository.LogEventRepository;
import com.sn.darkdata.util.LogPatterns;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LogPatternService {

    private final LogEventRepository logEventRepository;

    public LogPatternService(LogEventRepository logEventRepository) {
        this.logEventRepository = logEventRepository;
    }

    public List<LogEvent> extractEvents(UUID fileId, String logType, List<String> lines) {
        Pattern pattern = LogPatterns.PATTERNS.get(logType.toLowerCase());
        if (pattern == null) throw new IllegalArgumentException("Unsupported log type: " + logType);

        List<LogEvent> events = new ArrayList<>();

        for (String line : lines) {
            Matcher matcher = pattern.matcher(line);
            if (matcher.find()) {
                LogEvent event = new LogEvent();
                event.setFileId(fileId);
                event.setLogType(logType);
                event.setRawLine(line);

                if ("apache".equals(logType)) {
                    event.setIp(matcher.group("ip"));
                    event.setMethod(matcher.group("method"));
                    event.setUrl(matcher.group("url"));
                    event.setStatus(parseInt(matcher.group("status")));
                    event.setSize(parseInt(matcher.group("size")));
                    event.setTimestamp(parseApacheTimestamp(matcher.group("timestamp")));
                } else if ("app".equals(logType)) {
                    event.setTimestamp(parseAppTimestamp(matcher.group("timestamp")));
                    event.setLevel(matcher.group("level"));
                    event.setMessage(matcher.group("message"));
                }

                events.add(event);
            }
        }

        return logEventRepository.saveAll(events);
    }

    private Integer parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return null; }
    }

    private LocalDateTime parseApacheTimestamp(String ts) {
        try {
            return LocalDateTime.parse(ts, DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH));
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDateTime parseAppTimestamp(String ts) {
        try {
            return LocalDateTime.parse(ts, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            return null;
        }
    }
}
