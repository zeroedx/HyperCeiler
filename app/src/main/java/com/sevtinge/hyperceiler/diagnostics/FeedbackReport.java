/* SPDX-License-Identifier: AGPL-3.0-or-later */
package com.sevtinge.hyperceiler.diagnostics;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;

import com.sevtinge.hyperceiler.BuildConfig;
import com.sevtinge.hyperceiler.common.diagnostics.DiagnosticRules;
import com.sevtinge.hyperceiler.common.diagnostics.DiagnosticSummary;
import com.sevtinge.hyperceiler.home.safemode.AppCrashStore;
import com.sevtinge.hyperceiler.libhook.utils.api.DeviceHelper;
import com.sevtinge.hyperceiler.log.db.LogRepository;
import com.sevtinge.hyperceiler.utils.FrameworkStatusManager;
import com.sevtinge.hyperceiler.utils.ScopeManager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.zip.ZipFile;

final class FeedbackReport {
    private FeedbackReport() {}

    static Map<String, String> collect(Context context, DiagnosticRules.Report home) {
        Map<String, String> sections = new LinkedHashMap<>();
        Map<String, String> apps = systemApps(context);
        sections.put("environment", environment());
        sections.put("versions", apps.isEmpty() ? "未读取到系统应用版本" : String.join("\n", apps.values()));
        sections.put("features", features(context, apps.keySet(), home));
        sections.put("crash", AppCrashStore.lastDiagnostic(context));
        sections.put("logs", issues(apps.keySet()));
        return sections;
    }

    private static String environment() {
        var framework = FrameworkStatusManager.getCurrentStatus();
        String os = DeviceHelper.System.getSystemVersionIncremental();
        return "HyperCeiler " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")"
            + "\n提交 " + BuildConfig.GIT_HASH
            + "\n设备 " + Build.MANUFACTURER + " " + Build.MODEL + " (" + Build.DEVICE + ")"
            + "\nAndroid " + Build.VERSION.RELEASE + " / API " + Build.VERSION.SDK_INT
            + "\nHyperOS " + (os.isBlank() ? "未知" : os)
            + "\n框架 " + Objects.toString(framework.getFrameworkName(), "未知") + " "
            + Objects.toString(framework.getFrameworkVersion(), "") + " / API " + framework.getFrameworkApiVersion()
            + "\n框架状态 " + framework.getReason()
            + "\n采集时间 " + new Date();
    }

    // Use only system packages from this APK's recommended scope, never the installed app list.
    private static Map<String, String> systemApps(Context context) {
        Map<String, String> apps = new TreeMap<>();
        Set<String> packages = new TreeSet<>(List.of("system", "com.miui.home",
            "com.android.systemui", "com.android.settings", "com.miui.securitycenter"));
        try (ZipFile apk = new ZipFile(context.getPackageCodePath())) {
            var entry = apk.getEntry("META-INF/xposed/scope.list");
            if (entry != null) {
                try (var reader = new BufferedReader(new InputStreamReader(apk.getInputStream(entry)))) {
                    reader.lines().map(String::trim).filter(s -> !s.isEmpty()).forEach(packages::add);
                }
            }
        } catch (java.io.IOException ignored) {
            // The built-in core packages remain available if the scope list isn't packaged.
        }
        var pm = context.getPackageManager();
        for (String name : packages) {
            try {
                var info = pm.getPackageInfo(name.equals("system") ? "android" : name, 0);
                if (info.applicationInfo == null || (info.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) continue;
                apps.put(name, info.applicationInfo.loadLabel(pm) + "  " + name + "\n"
                    + Objects.toString(info.versionName, "未知") + " (" + info.getLongVersionCode() + ")\n");
            } catch (PackageManager.NameNotFoundException | SecurityException ignored) {
                // Not present or not visible to this user.
            }
        }
        return apps;
    }

    private static String features(Context context, Set<String> packages, DiagnosticRules.Report home) {
        StringBuilder text = new StringBuilder("系统桌面 · 执行记录\n");
        if (home == null || !home.collectionComplete()) text.append("采集不完整，未记录的功能状态未知。\n");
        if (home != null) {
            for (var feature : DiagnosticSummary.from(home).features()) {
                String state = switch (feature.state()) {
                    case ACTIVE -> "已执行";
                    case INSTALLED -> "已安装";
                    case DISABLED -> "已关闭";
                    case NOT_APPLICABLE -> "条件不符";
                    case FAILED -> "失败";
                    case DEGRADED -> "异常";
                    case INITIALIZING, WAITING -> "待检查";
                    default -> "未知";
                };
                text.append(state).append("  ").append(feature.name()).append('\n');
            }
        }
        text.append("\n框架报告的系统进程\n");
        try {
            var service = ScopeManager.getService();
            if (service == null) text.append("框架服务未连接\n");
            else {
                Set<String> running = new TreeSet<>();
                for (var target : service.getRunningTargets()) {
                    String process = target.getProcessName();
                    String pkg = process.equals("system_server") ? "system" : process.split(":", 2)[0];
                    if (packages.contains(pkg)) running.add(pkg + "  " + target.getState()
                        + "  模块版本码 " + target.getLoadedVersionCode());
                }
                text.append(running.isEmpty() ? "暂无记录" : String.join("\n", running)).append('\n');
            }
        } catch (Exception ignored) {
            text.append("框架未提供进程记录\n");
        }
        text.append("\n功能初始化 · 最近 600 条记录\n初始化完成不代表功能已生效，缺少日志时状态未知。\n");
        long since = System.currentTimeMillis() - SystemClock.elapsedRealtime();
        try {
            since = Math.max(since, context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime);
        } catch (PackageManager.NameNotFoundException ignored) {}
        Set<String> seen = new HashSet<>();
        for (var row : LogRepository.getInstance().getDao().recentInitializations(since)) {
            String rule = DiagnosticText.rule(row.getMessage());
            if (rule.isEmpty() || !packages.contains(row.getTag())) continue;
            String key = row.getTag() + "  " + rule;
            if (seen.add(key)) text.append(row.getFormattedTime()).append("  ").append(key).append('\n');
        }
        if (seen.isEmpty()) text.append("暂无记录。请开启详细日志，重启对应作用域并复现问题后刷新。");
        return text.toString();
    }

    private static String issues(Set<String> packages) {
        var text = new StringBuilder();
        for (String module : List.of("App", "Xposed")) {
            text.append(module).append(" · 最近的警告和异常\n");
            var rows = LogRepository.getInstance().getDao().recentIssues(module);
            if (rows.isEmpty()) text.append("暂无记录\n");
            for (var row : rows) {
                text.append(row.getFormattedTime()).append("  ").append(row.getLevel());
                if (packages.contains(row.getTag())) text.append("  ").append(row.getTag());
                String stack = DiagnosticText.stack(row.getMessage(), 6);
                if (!stack.isEmpty()) text.append("  ").append(stack);
                text.append('\n');
            }
        }
        return text.toString();
    }
}
