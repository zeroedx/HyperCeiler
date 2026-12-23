package com.sevtinge.hyperceiler.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.sevtinge.hyperceiler.common.log.AndroidLog;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class TipProvider {
    private static final Random RANDOM = new Random();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    // 仅读写于 EXECUTOR 的单个工作线程。
    private static List<String> tips;

    private TipProvider() {}

    public interface TipCallback {
        void onTipReady(String tip);
    }

    public static void getRandomTipAsync(Context context, TipCallback callback) {
        EXECUTOR.execute(() -> {
            if (tips == null) tips = loadTips(context);
            String selected = tips.isEmpty() ? "欢迎使用 HyperCeiler！" : tips.get(RANDOM.nextInt(tips.size()));
            MAIN_HANDLER.post(() -> callback.onTipReady(selected));
        });
    }

    private static List<String> loadTips(Context context) {
        List<String> loaded = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(context.getAssets().open("tips/tips")))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("//")) loaded.add(line);
            }
        } catch (IOException e) {
            AndroidLog.e("TipProvider", "读取提示失败", e);
        }
        return loaded;
    }
}
