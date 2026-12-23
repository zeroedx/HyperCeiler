/* SPDX-License-Identifier: AGPL-3.0-or-later */
package com.sevtinge.hyperceiler.diagnostics;

import android.content.Context;
import android.widget.Toast;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.activity.result.ActivityResultLauncher;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.Preference;

import com.sevtinge.hyperceiler.BuildConfig;
import com.sevtinge.hyperceiler.R;
import com.sevtinge.hyperceiler.common.base.BasePreferenceFragment;
import com.sevtinge.hyperceiler.common.diagnostics.DiagnosticRules;
import com.sevtinge.hyperceiler.log.db.LogRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import fan.appcompat.app.AlertDialog;

public class FeedbackFragment extends BasePreferenceFragment {
    public static class Snapshot extends ViewModel {
        Map<String, String> sections;
    }

    private Snapshot snapshot;
    private Preference refresh, export;
    private DiagnosticsRepository repository;

    private final ActivityResultLauncher<String> save = registerForActivityResult(
        new ActivityResultContracts.CreateDocument("application/zip"), uri -> {
            if (uri == null) return;
            var sections = snapshot.sections;
            if (sections == null) {
                Toast.makeText(requireContext(), "请刷新后重新导出", Toast.LENGTH_SHORT).show();
                return;
            }
            Context app = requireContext().getApplicationContext();
            export.setEnabled(false);
            LogRepository.getInstance().getIoExecutor().execute(() -> {
                boolean saved = false;
                try (var stream = app.getContentResolver().openOutputStream(uri, "wt")) {
                    if (stream == null) throw new IOException("No output stream");
                    try (var zip = new ZipOutputStream(stream)) {
                        for (var entry : sections.entrySet()) {
                            zip.putNextEntry(new ZipEntry(entry.getKey() + ".txt"));
                            zip.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                            zip.closeEntry();
                        }
                    }
                    saved = true;
                } catch (Exception ignored) {
                    saved = false;
                }
                boolean success = saved;
                runOnUiThreadIfAlive(() -> {
                    export.setEnabled(true);
                    Toast.makeText(app, success ? "诊断包已保存" : "保存失败，请重新选择位置", Toast.LENGTH_SHORT).show();
                });
            });
        });

    @Override public int getPreferenceScreenResId() { return R.xml.prefs_feedback; }

    @Override public void initPrefs() {
        setTitle("问题诊断");
        snapshot = new ViewModelProvider(this).get(Snapshot.class);
        repository = new DiagnosticsRepository(requireContext());
        refresh = findPreference("feedback_refresh");
        export = findPreference("feedback_export");
        refresh.setOnPreferenceClickListener(p -> { collect(); return true; });
        export.setOnPreferenceClickListener(p -> {
            save.launch("HyperCeiler-" + BuildConfig.VERSION_NAME + "-diagnostics.zip");
            return true;
        });
        if (snapshot.sections == null) collect();
        else render(snapshot.sections);
    }

    private void collect() {
        Context app = requireContext().getApplicationContext();
        refresh.setEnabled(false);
        refresh.setSummary("正在读取运行记录…");
        export.setEnabled(false);
        repository.refresh(true, report -> build(app, report), ignored -> build(app, null));
    }

    private void build(Context app, DiagnosticRules.Report home) {
        try {
            var result = FeedbackReport.collect(app, home);
            runOnUiThreadIfAlive(() -> render(result));
        } catch (Exception unavailable) {
            runOnUiThreadIfAlive(() -> {
                refresh.setEnabled(true);
                refresh.setSummary("读取失败，请重试");
            });
        }
    }

    private void render(Map<String, String> sections) {
        snapshot.sections = sections;
        refresh.setEnabled(true);
        refresh.setSummary("复现问题后点此更新，导出内容与下方预览一致");
        export.setEnabled(true);
        for (var entry : sections.entrySet()) {
            Preference pref = findPreference("feedback_" + entry.getKey());
            String content = entry.getValue();
            pref.setSummary(content.lines().findFirst().orElse("暂无记录"));
            pref.setOnPreferenceClickListener(p -> {
                new AlertDialog.Builder(requireContext()).setTitle(p.getTitle())
                    .setMessage(content).setPositiveButton(android.R.string.ok, null).show();
                return true;
            });
        }
    }
}
