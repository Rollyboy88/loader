package com.pubgm.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;

import com.pubgm.BuildConfig;
import com.pubgm.Login;
import com.pubgm.activity.MainActivity;

import java.security.MessageDigest;
import java.util.Locale;

/**
 * Fail-closed integrity gate for protected panel and endpoint configuration.
 * Repacked or differently signed APKs do not receive the protected endpoint.
 */
public final class IntegrityGuard {
    // The package name is intentionally not hard-coded because the applicationId
    // may be customized (for example, com.zyron). Release protection uses the
    // signing certificate digest below instead.
    // SHA-256 certificate digest of the trusted signing key.
    private static final String TRUSTED_CERT_SHA256 =
            "c6288994ee727d59dd2b3ce0e5dd206e0ff815bac13afd7f611420dee89a2fa7";

    private IntegrityGuard() {}

    public static boolean isTrusted(Context context) {
        // Debug builds must be able to test a newly configured endpoint in AndroidIDE.
        // Release builds remain certificate-gated below.
        if (BuildConfig.DEBUG) return true;
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo info;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info = pm.getPackageInfo(context.getPackageName(),
                        PackageManager.GET_SIGNING_CERTIFICATES);
                if (info.signingInfo == null) return false;
                Signature[] signatures = info.signingInfo.hasMultipleSigners()
                        ? info.signingInfo.getApkContentsSigners()
                        : info.signingInfo.getSigningCertificateHistory();
                return containsTrustedSignature(signatures);
            }
            info = pm.getPackageInfo(context.getPackageName(),
                    PackageManager.GET_SIGNATURES);
            return containsTrustedSignature(info.signatures);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean containsTrustedSignature(Signature[] signatures) {
        if (signatures == null || signatures.length == 0) return false;
        for (Signature signature : signatures) {
            String digest = sha256(signature.toByteArray());
            if (TRUSTED_CERT_SHA256.equalsIgnoreCase(digest)) {
                return true;
            }
        }
        return false;
    }

    private static String sha256(byte[] value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value);
            StringBuilder out = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                out.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            return out.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    /** Returns the download endpoint only to the trusted signed build. */
    public static String getProtectedDownloadUrl(Context context) {
        return isTrusted(context) ? MainActivity.GITHUB_DOWNLOAD_URL : null;
    }

    /** Returns the login endpoint only to the trusted signed build. */
    public static String getProtectedLoginApi(Context context) {
        if (!isTrusted(context)) return null;
        try {
            return Login.getPanelUrl();
        } catch (Throwable e) {
            return null;
        }
    }

    /** Returns the reset endpoint only to the trusted signed build. */
    public static String getProtectedResetApi(Context context) {
        if (!isTrusted(context)) return null;
        try {
            return Login.getResetPanelUrl();
        } catch (Throwable ignored) {
            return null;
        }
    }
}

