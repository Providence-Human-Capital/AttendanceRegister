package com.attendance.register;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Shows the register (assets/index.html) and saves its CSV exports. */
public class MainActivity extends Activity {
    private static final int SAVE_CSV = 1;
    private static final int OPEN_LIST = 2;
    private WebView web;
    private ValueCallback<Uri[]> pendingFile;
    private String pendingCsv;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) pendingCsv = state.getString("csv");

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true); // keeps the attendance records on the phone
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient() {
            // Opens the phone's file picker for "Upload list"
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (pendingFile != null) pendingFile.onReceiveValue(null);
                pendingFile = callback;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*"); // phones label CSV files inconsistently; the page checks the file itself
                try {
                    startActivityForResult(i, OPEN_LIST);
                } catch (ActivityNotFoundException e) {
                    pendingFile = null;
                    callback.onReceiveValue(null);
                    Toast.makeText(MainActivity.this, "No file picker on this phone", Toast.LENGTH_LONG).show();
                }
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "Android");

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(11, 77, 162));
        root.setFitsSystemWindows(true); // keeps content clear of the status bar and keyboard
        root.addView(web);
        setContentView(root);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        // Very large exports are not carried over; the user can simply export again.
        if (pendingCsv != null && pendingCsv.length() < 100_000) out.putString("csv", pendingCsv);
    }

    private class Bridge {
        @JavascriptInterface
        public void saveCsv(String fileName, String csv) {
            runOnUiThread(() -> {
                pendingCsv = csv;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("text/csv");
                i.putExtra(Intent.EXTRA_TITLE, fileName);
                startActivityForResult(i, SAVE_CSV);
            });
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == OPEN_LIST) {
            if (pendingFile != null) {
                Uri file = result == RESULT_OK && data != null ? data.getData() : null;
                pendingFile.onReceiveValue(file == null ? null : new Uri[]{file});
                pendingFile = null;
            }
            return;
        }
        if (request != SAVE_CSV) return;
        Uri uri = data == null ? null : data.getData();
        if (result == RESULT_OK && uri != null) {
            String message = "Could not save the file. Please export again.";
            if (pendingCsv != null) {
                try (OutputStream o = getContentResolver().openOutputStream(uri)) {
                    if (o != null) {
                        o.write(pendingCsv.getBytes(StandardCharsets.UTF_8));
                        message = "Register saved";
                    }
                } catch (IOException e) {
                    message = "Could not save the file: " + e.getMessage();
                }
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
        pendingCsv = null;
    }
}
