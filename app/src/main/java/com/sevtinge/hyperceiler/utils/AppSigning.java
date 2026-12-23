package com.sevtinge.hyperceiler.utils;

import android.content.Context;
import android.content.pm.PackageManager;

import java.util.HexFormat;

public final class AppSigning {
    private static final byte[] RELEASE_CERT_SHA256 = HexFormat.of().parseHex(
        "fd8f9ed1b8a04b176996a3789f8b634df1c3d8aad29e2b2c740fac2de01e5c5b");

    private AppSigning() {}

    public static boolean matchesRelease(Context context) {
        return context.getPackageManager().hasSigningCertificate(
            context.getPackageName(), RELEASE_CERT_SHA256, PackageManager.CERT_INPUT_SHA256);
    }
}
