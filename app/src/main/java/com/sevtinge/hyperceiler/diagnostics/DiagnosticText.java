/* SPDX-License-Identifier: AGPL-3.0-or-later */
package com.sevtinge.hyperceiler.diagnostics;

import java.util.regex.Pattern;

/** Only retain structural fields. Never copy exception messages, raw log lines or paths. */
public final class DiagnosticText {
    private static final Pattern EXCEPTION = Pattern.compile(
        "\\b([A-Za-z_$][\\w$]{0,90}(?:Exception|Error|Throwable))\\b");
    private static final Pattern FRAME = Pattern.compile(
        "(?m)^\\h*at ((?:com\\.sevtinge\\.hyperceiler|android|java|androidx|fan|kotlin)\\.[\\w.$<>-]{1,240})" +
        "\\([^()\\r\\n:]*?(?::(\\d{1,6}))?\\)\\h*$");
    private static final Pattern RULE = Pattern.compile(
        "\\[([\\w.$-]{1,110})\\]: (Hook initialization completed|Hook Failed:|Skip hook because initDexKit failed)");

    private DiagnosticText() {}

    public static String stack(String raw, int limit) {
        if (raw == null) return "";
        String input = raw.substring(0, Math.min(32768, raw.length()));
        var exception = EXCEPTION.matcher(input);
        var out = new StringBuilder();
        if (exception.find()) out.append(exception.group(1));
        var frame = FRAME.matcher(input);
        while (limit-- > 0 && frame.find()) {
            out.append("\n  at ").append(frame.group(1));
            if (frame.group(2) != null) out.append(':').append(frame.group(2));
        }
        return out.toString();
    }

    public static String rule(String raw) {
        if (raw == null) return "";
        var m = RULE.matcher(raw.substring(0, Math.min(1024, raw.length())));
        if (!m.find()) return "";
        return m.group(1) + "  " + (m.group(2).startsWith("Hook initialization")
            ? "已初始化" : "初始化失败");
    }
}
