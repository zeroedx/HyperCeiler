/* SPDX-License-Identifier: AGPL-3.0-or-later */
package com.sevtinge.hyperceiler.diagnostics;

public final class DiagnosticTextCheck {
    public static void main(String[] args) {
        String secret = "user@example.com 13800138000 /data/user/0/private account=demo androidId=abcd";
        String trace = "java.lang.IllegalArgumentException: " + secret
            + "\n\tat com.sevtinge.hyperceiler.Test.run(Test.java:42)"
            + "\n\tat android.os.Handler.post(Handler.java:9)";
        check("IllegalArgumentException\n  at com.sevtinge.hyperceiler.Test.run:42",
            DiagnosticText.stack(trace, 1));
        check("", DiagnosticText.stack(secret, 8));
        check("", DiagnosticText.stack(null, 8));
        check("", DiagnosticText.rule(secret));
        String prefix = "[com.miui.home][TestRule]: ";
        check("TestRule  已初始化", DiagnosticText.rule(prefix + "Hook initialization completed; " + secret));
        check("TestRule  初始化失败", DiagnosticText.rule(prefix + "Hook Failed: " + secret));
        check("TestRule  初始化失败", DiagnosticText.rule(prefix + "Skip hook because initDexKit failed"));
        check("current", DiagnosticText.bucket(200, 200));
        check("history", DiagnosticText.bucket(199, 200));
        check("unknown", DiagnosticText.bucket(0, 200));
        String header = "[ 2026-12-24 E/LSPosedFramework ] ";
        check("其他模块", DiagnosticText.source(header + "(com.example)[example.module,tag] message"));
        check("HyperCeiler", DiagnosticText.source(header + "(android)[com.sevtinge.hyperceiler,tag] message"));
        check("系统或框架", DiagnosticText.source(header + secret));
        check("", DiagnosticText.summary(secret));
        check("", DiagnosticText.summary("wall=123 sweep cadence backoff " + secret));
        check("recents card haptic config unavailable status=0",
            DiagnosticText.summary("recents card haptic config unavailable status=0; " + secret).trim());
        check("IllegalArgumentException\n  at com.sevtinge.hyperceiler.Test.run:42\n  at android.os.Handler.post:9"
            + "\nCaused by: java.io.IOException\n  at demo.Test.run:7",
            DiagnosticText.stack(trace + "\nCaused by: java.io.IOException: " + secret
                + "\n at demo.Test.run(Test.java:7)", 10));
    }

    private static void check(String expected, String actual) {
        if (!expected.equals(actual)) throw new AssertionError("Unexpected diagnostic output");
    }
}
