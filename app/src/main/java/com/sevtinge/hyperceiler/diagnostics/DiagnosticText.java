/* SPDX-License-Identifier: AGPL-3.0-or-later */
package com.sevtinge.hyperceiler.diagnostics;

import java.util.regex.Pattern;

/** Only retain structural fields. Never copy exception messages, raw log lines or paths. */
public final class DiagnosticText {
    private static final Pattern EXCEPTION = Pattern.compile(
        "\\b([A-Za-z_$][\\w$]{0,90}(?:Exception|Error|Throwable))\\b");
    private static final Pattern FRAME = Pattern.compile(
        "\\h*at ([\\w.$<>-]{1,300})\\([^()\\r\\n:]*?(?::(\\d{1,6}))?\\)\\h*");
    private static final Pattern CAUSE = Pattern.compile(
        "\\h*(Caused by: |Suppressed: )([\\w.$]{1,250})(?::.*)?");
    private static final Pattern REPEAT = Pattern.compile("\\h*\\.\\.\\. \\d{1,6} more");
    private static final Pattern METRIC = Pattern.compile(
        "\\b(status|enabled|close|type|strength|ready|applied|hits|bound|gate|stage|attempted|checked)=(-?\\d{1,6}|no-mapped-entry)\\b");
    private static final Pattern CODE = Pattern.compile("\\b(RESTART_REQUIRED|DIAGNOSTIC_CONTEXT|HOOK_FAILED): ");
    private static final Pattern SIGNAL = Pattern.compile(
        "recents card haptic config(?: unavailable)?|layout image discovery|layout captures|layout hook hits|"
        + "dock margin scope|folder bank|shortcut management runtime|motion pipeline|startHome (?:success|failed)");
    private static final Pattern RULE = Pattern.compile(
        "\\[([\\w.$-]{1,110})\\]: (Hook initialization completed|Hook Failed:|Skip hook because initDexKit failed)");

    private static final Pattern HEADER = Pattern.compile("^\\[ [^\\]]* [WECF]/[^\\]]+\\].*");

    private DiagnosticText() {}

    public static String stack(String raw, int limit) {
        if (raw == null) return "";
        var out = new StringBuilder();
        var lines = raw.lines().iterator();
        while (lines.hasNext() && limit > 0) {
            String line = lines.next();
            var frame = FRAME.matcher(line);
            var cause = CAUSE.matcher(line);
            if (frame.matches()) {
                out.append("\n  at ").append(frame.group(1));
                if (frame.group(2) != null) out.append(':').append(frame.group(2));
                limit--;
            } else if (cause.matches()) {
                out.append('\n').append(cause.group(1)).append(cause.group(2));
            } else if (REPEAT.matcher(line).matches()) {
                out.append('\n').append(line.trim());
            } else if (out.length() == 0) {
                var type = EXCEPTION.matcher(line);
                if (type.find()) out.append(type.group(1));
            }
        }
        return out.toString();
    }

    public static String summary(String message) {
        if (message == null || message.startsWith("ALIVE_") || message.contains("sweep cadence backoff")) return "";
        String rule = rule(message);
        String stack = stack(message, Integer.MAX_VALUE);
        if (!rule.isEmpty()) return rule + " " + stack;
        var signal = SIGNAL.matcher(message);
        if (signal.find()) {
            StringBuilder out = new StringBuilder(signal.group());
            var metrics = METRIC.matcher(message);
            while (metrics.find()) out.append(' ').append(metrics.group());
            return out + " " + stack;
        }
        var code = CODE.matcher(message);
        return code.find() ? code.group(1) + " " + stack : stack;
    }

    public static String symbol(String value) {
        if (value == null || !value.matches("[\\p{L}0-9_.$: /#-]{1,96}") || value.contains("/")
                || value.matches(".*(?:[0-9]{7}|[a-fA-F0-9]{16}).*")) return "未知";
        return value;
    }

    public static String bucket(long time, long updated) {
        if (time <= 0 || updated <= 0) return "unknown";
        return time < updated ? "history" : "current";
    }

    public static String source(String line) {
        if (!line.startsWith("[ ") || !HEADER.matcher(line).matches()) return "";
        String header = line.substring(line.indexOf(']') + 1).trim();
        if (header.startsWith("(") && header.contains(")[")) {
            return header.contains(")[com.sevtinge.hyperceiler,") ? "HyperCeiler" : "其他模块";
        }
        return "系统或框架";
    }

    public static String rule(String raw) {
        if (raw == null) return "";
        var m = RULE.matcher(raw.substring(0, Math.min(1024, raw.length())));
        if (!m.find()) return "";
        return symbol(m.group(1)) + "  " + (m.group(2).startsWith("Hook initialization")
            ? "已初始化" : "初始化失败");
    }
}
