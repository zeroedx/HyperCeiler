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
    }

    private static void check(String expected, String actual) {
        if (!expected.equals(actual)) throw new AssertionError("Unexpected diagnostic output");
    }
}
