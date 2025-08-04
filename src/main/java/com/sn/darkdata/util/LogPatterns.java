package com.sn.darkdata.util;

import java.util.Map;
import java.util.regex.Pattern;

public class LogPatterns {

    public static final Map<String, Pattern> PATTERNS = Map.of(
            "apache", Pattern.compile("(?<ip>\\S+) - - \\[(?<timestamp>.+?)\\] \"(?<method>\\S+) (?<url>\\S+) .*\" (?<status>\\d{3}) (?<size>\\d+)"),
            "app", Pattern.compile("\\[(?<timestamp>.+?)\\] (?<level>INFO|ERROR|DEBUG|WARN) - (?<message>.+)")
    );
}
