/* SPDX-License-Identifier: AGPL-3.0-or-later */
package com.sevtinge.hyperceiler.log;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import com.sevtinge.hyperceiler.BuildConfig;
import com.sevtinge.hyperceiler.common.diagnostics.DiagnosticEvent;
import com.sevtinge.hyperceiler.diagnostics.DiagnosticText;
import com.sevtinge.hyperceiler.home.safemode.AppCrashStore;
import com.sevtinge.hyperceiler.libhook.utils.api.DeviceHelper;
import com.sevtinge.hyperceiler.log.db.LogRepository;
import com.sevtinge.hyperceiler.utils.FrameworkStatusManager;
import com.sevtinge.hyperceiler.utils.ScopeManager;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipEntry;
import java.util.*;
import java.util.zip.ZipFile;

final class LogArchive {
    private LogArchive() {}

    static void write(Context context, ZipOutputStream zip) throws IOException {
        long updated = 0;
        try {
            updated = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime;
        } catch (PackageManager.NameNotFoundException ignored) {}
        var apps = systemApps(context);
        put(zip, "devices.txt", environment() + "\n安装时间 " + (updated == 0 ? "未知" : new Date(updated))
            + "\ncurrent 为本次安装后的记录，history 为此前记录，unknown 为时间未知。"
            + "\n初始化成功不代表功能生效。旧进程可能仍使用上一版，实际版本码见 scopes.txt。");
        put(zip, "versions.txt", String.join("\n", apps.values()));
        put(zip, "scopes.txt", scopes(apps.keySet()));
        put(zip, "last_crash.txt", AppCrashStore.lastDiagnostic(context));
        put(zip, "framework.txt", frameworkCounts(new File(context.getFilesDir(), "log/lspd")));
        var dao = LogRepository.getInstance().getDao();
        long end = dao.exportBoundary();
        for (String module : List.of("App", "Xposed")) {
            long after = 0;
            Map<String, Batch> batches = new TreeMap<>();
            while (after < end) {
                var rows = dao.exportBatch(module, after, end);
                if (rows.isEmpty()) break;
                for (var row : rows) {
                    after = row.getId();
                    String message = Objects.toString(LogDisplayHelper.getExportMessage(module, row.getMessage()), "");
                    String summary = DiagnosticText.summary(message);
                    String tag = row.getTag();
                    if (message.startsWith(DiagnosticEvent.PREFIX)) {
                        var e = DiagnosticEvent.parse(message, row.getSourceGroup(), after);
                        if (e == null || !apps.containsKey(e.packageName())) continue;
                        tag = e.packageName();
                        summary = DiagnosticText.symbol(e.feature()) + " " + DiagnosticText.symbol(e.phase())
                            + " " + DiagnosticText.symbol(e.stage()) + " " + DiagnosticText.symbol(e.code());
                    }
                    if (summary.isBlank() && !List.of("W", "E", "C").contains(row.getLevel())) continue;
                    if (summary.isBlank()) summary = "未分类警告或异常";
                    if (module.equals("App")) tag = DiagnosticText.symbol(tag);
                    else if (!apps.containsKey(tag)) tag = "模块";
                    String path = DiagnosticText.bucket(row.getTimestamp(), updated) + "/" + module;
                    var batch = batches.computeIfAbsent(path, key -> new Batch());
                    batch.add(row.getTimestamp(), row.getLevel() + " " + tag + " " + summary.trim());
                    if (batch.size >= 1024 * 1024) batch.flush(zip, path);
                }
            }
            for (var entry : batches.entrySet()) entry.getValue().flush(zip, entry.getKey());
        }
    }

    private static void put(ZipOutputStream zip, String name, String text) throws IOException {
        zip.putNextEntry(new ZipEntry("log/" + name));
        zip.write(text.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    // Count only headers from the two framework buffers. Never include the raw files.
    private static String frameworkCounts(File root) {
        var text = new StringBuilder("LSPosed 缓冲区独立统计，可能跨版本。仅统计警告和错误。\n");
        for (String group : List.of("log", "log.old")) {
            File[] files = new File(root, group).listFiles(f -> f.isFile() && f.getName().endsWith(".log"));
            text.append(group).append("\n");
            if (files == null || files.length == 0) {
                text.append("无可用记录\n");
                continue;
            }
            Map<String, Integer> counts = new TreeMap<>();
            for (var file : files) {
                try (var reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String category = DiagnosticText.source(line);
                        if (!category.isEmpty()) counts.merge(category, 1, Integer::sum);
                    }
                } catch (IOException e) {
                    text.append("部分文件读取失败\n");
                }
            }
            text.append(counts.isEmpty() ? "未发现警告和错误" : counts).append('\n');
        }
        return text.toString();
    }

    private static final class Batch {
        private final Map<String, LongSummaryStatistics> groups = new LinkedHashMap<>();
        private int size, page;

        void add(long timestamp, String key) {
            if (!groups.containsKey(key)) size += key.length() + 64;
            groups.computeIfAbsent(key, k -> new LongSummaryStatistics()).accept(timestamp);
        }

        void flush(ZipOutputStream zip, String path) throws IOException {
            if (groups.isEmpty()) return;
            var format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT);
            var text = new StringBuilder();
            groups.forEach((key, stats) -> {
                text.append(format.format(new Date(stats.getMin())));
                if (stats.getCount() > 1) text.append(" ~ ").append(format.format(new Date(stats.getMax())))
                    .append(" ×").append(stats.getCount());
                text.append(' ').append(key).append('\n');
            });
            put(zip, path + "." + (++page) + ".log", text.toString());
            groups.clear();
            size = 0;
        }
    }

    private static String environment() {
        var framework = FrameworkStatusManager.getCurrentStatus();
        String os = DeviceHelper.System.getSystemVersionIncremental();
        return "HyperCeiler " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")"
            + "\n提交 " + BuildConfig.GIT_HASH
            + "\n设备 " + Build.MANUFACTURER + " " + Build.MODEL + " (" + Build.DEVICE + ")"
            + "\nAndroid " + Build.VERSION.RELEASE + " / API " + Build.VERSION.SDK_INT
            + "\nHyperOS " + (os == null || os.isBlank() ? "未知" : os)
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

    private static String scopes(Set<String> packages) {
        var text = new StringBuilder("已勾选的系统应用作用域\n");
        try {
            var selected = ScopeManager.getScopeSync();
            if (selected == null) text.append("未知\n");
            else for (String pkg : packages) if (selected.contains(pkg)) text.append(pkg).append('\n');
        } catch (Exception e) {
            text.append("暂时不可用\n");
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
        return text.toString();
    }
}
