package com.maadaexplorer.rkimage;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private static final String IMAGE_GEN_URL = "https://still-disk-2315.maadaexplorer.workers.dev";
    private static final String STORYBOARD_URL = "file:///android_asset/storyboard.html";
    private static final int FILE_CHOOSER_REQUEST_CODE = 1001;

    private WebView storyboardWebView;
    private WebView imageGenWebView;
    private TextView tabStoryboard;
    private TextView tabImageGen;
    private boolean imageGenLoaded = false;
    private boolean showingStoryboard = true;

    private ValueCallback<Uri[]> filePathCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.setStatusBarColor(Color.parseColor("#0B0E14"));
            window.setNavigationBarColor(Color.parseColor("#0B0E14"));
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0E14"));

        // Top compact mode switcher bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(Color.parseColor("#111622"));
        int padH = dp(12);
        int padV = dp(7);
        topBar.setPadding(padH, padV, padH, padV);

        TextView brand = new TextView(this);
        brand.setText("Rk_image");
        brand.setTextColor(Color.parseColor("#F59E0B"));
        brand.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams brandParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        topBar.addView(brand, brandParams);

        LinearLayout switcher = new LinearLayout(this);
        switcher.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable switcherBg = new GradientDrawable();
        switcherBg.setColor(Color.parseColor("#1B2233"));
        switcherBg.setCornerRadius(dp(20));
        switcher.setBackground(switcherBg);
        switcher.setPadding(dp(3), dp(3), dp(3), dp(3));

        tabStoryboard = createTabButton("Storyboard");
        tabImageGen = createTabButton("Image Gen");

        tabStoryboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToTab(true);
            }
        });

        tabImageGen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToTab(false);
            }
        });

        switcher.addView(tabStoryboard);
        switcher.addView(tabImageGen);
        topBar.addView(switcher);

        View divider = new View(this);
        divider.setBackgroundColor(Color.parseColor("#232B3E"));

        FrameLayout contentContainer = new FrameLayout(this);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);

        storyboardWebView = createConfiguredWebView(true);
        imageGenWebView = createConfiguredWebView(false);
        imageGenWebView.setVisibility(View.GONE);

        contentContainer.addView(storyboardWebView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        contentContainer.addView(imageGenWebView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        root.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        root.addView(contentContainer, contentParams);

        setContentView(root);

        updateTabStyles();
        storyboardWebView.loadUrl(STORYBOARD_URL);
    }

    private TextView createTabButton(String label) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(12), dp(6), dp(12), dp(6));
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private void switchToTab(boolean showStoryboard) {
        showingStoryboard = showStoryboard;
        if (showStoryboard) {
            storyboardWebView.setVisibility(View.VISIBLE);
            imageGenWebView.setVisibility(View.GONE);
        } else {
            if (!imageGenLoaded) {
                imageGenLoaded = true;
                imageGenWebView.loadUrl(IMAGE_GEN_URL);
            }
            storyboardWebView.setVisibility(View.GONE);
            imageGenWebView.setVisibility(View.VISIBLE);
        }
        updateTabStyles();
    }

    private void updateTabStyles() {
        GradientDrawable activeBg = new GradientDrawable();
        activeBg.setColor(Color.parseColor("#F59E0B"));
        activeBg.setCornerRadius(dp(17));

        GradientDrawable inactiveBg = new GradientDrawable();
        inactiveBg.setColor(Color.TRANSPARENT);
        inactiveBg.setCornerRadius(dp(17));

        if (showingStoryboard) {
            tabStoryboard.setBackground(activeBg);
            tabStoryboard.setTextColor(Color.parseColor("#0B0E14"));
            tabImageGen.setBackground(inactiveBg);
            tabImageGen.setTextColor(Color.parseColor("#A3B1CC"));
        } else {
            tabImageGen.setBackground(activeBg);
            tabImageGen.setTextColor(Color.parseColor("#0B0E14"));
            tabStoryboard.setBackground(inactiveBg);
            tabStoryboard.setTextColor(Color.parseColor("#A3B1CC"));
        }
    }

    private WebView createConfiguredWebView(boolean attachBridge) {
        WebView wv = new WebView(this);
        wv.setBackgroundColor(Color.parseColor("#0B0E14"));

        WebSettings settings = wv.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        if (attachBridge) {
            wv.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        }

        wv.setWebViewClient(new WebViewClient());
        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> callback, FileChooserParams fileChooserParams) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;

                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                String mimeType = "*/*";
                if (fileChooserParams != null && fileChooserParams.getAcceptTypes() != null) {
                    String[] types = fileChooserParams.getAcceptTypes();
                    if (types.length == 1 && types[0] != null && !types[0].trim().isEmpty()) {
                        String t = types[0].trim();
                        if (t.startsWith("image/")) {
                            mimeType = "image/*";
                        } else if (t.contains("json")) {
                            mimeType = "*/*";
                        } else {
                            mimeType = t;
                        }
                    }
                }
                intent.setType(mimeType);
                try {
                    startActivityForResult(Intent.createChooser(intent, "Select File"), FILE_CHOOSER_REQUEST_CODE);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    Toast.makeText(MainActivity.this, "Cannot open file picker", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
        });

        wv.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimetype, long contentLength) {
                if (url != null && url.startsWith("data:")) {
                    saveBase64DataUrl(url);
                } else {
                    Toast.makeText(MainActivity.this, "Download not supported for this link", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return wv;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == FILE_CHOOSER_REQUEST_CODE) {
            if (filePathCallback != null) {
                Uri[] results = null;
                if (resultCode == RESULT_OK && data != null) {
                    results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
                    if (results == null && data.getData() != null) {
                        results = new Uri[]{data.getData()};
                    }
                }
                filePathCallback.onReceiveValue(results);
                filePathCallback = null;
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void saveBase64DataUrl(String dataUrl) {
        try {
            int commaIndex = dataUrl.indexOf(',');
            if (commaIndex == -1) return;
            String header = dataUrl.substring(0, commaIndex).toLowerCase();
            String ext = ".jpg";
            String mime = "image/jpeg";
            if (header.contains("image/png")) {
                ext = ".png";
                mime = "image/png";
            } else if (header.contains("image/webp")) {
                ext = ".webp";
                mime = "image/webp";
            }
            String base64Data = dataUrl.substring(commaIndex + 1);
            byte[] bytes = Base64.decode(base64Data, Base64.DEFAULT);
            String fileName = "Rk_image_" + System.currentTimeMillis() + ext;
            writeBytesToDownloads(fileName, bytes, mime);
        } catch (Exception e) {
            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void writeBytesToDownloads(String fileName, byte[] data, String mimeType) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    try (OutputStream out = resolver.openOutputStream(uri)) {
                        if (out != null) out.write(data);
                    }
                    Toast.makeText(this, "Saved to Downloads: " + fileName, Toast.LENGTH_LONG).show();
                }
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, fileName);
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(data);
                }
                Toast.makeText(this, "Saved to Downloads: " + fileName, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private class AndroidBridge {

        @JavascriptInterface
        public void copyText(final String text) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Rk_image Prompt", text == null ? "" : text));
                        Toast.makeText(MainActivity.this, "Prompt copied!", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        @JavascriptInterface
        public void saveTextFile(final String fileName, final String content, final String mimeType) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    String safeName = (fileName == null || fileName.trim().isEmpty())
                            ? "storyboard_" + System.currentTimeMillis() + ".txt"
                            : fileName.trim();
                    String safeMime = (mimeType == null || mimeType.trim().isEmpty())
                            ? "text/plain"
                            : mimeType.trim();
                    byte[] bytes = (content == null ? "" : content).getBytes(StandardCharsets.UTF_8);
                    writeBytesToDownloads(safeName, bytes, safeMime);
                }
            });
        }

        @JavascriptInterface
        public void printStoryboard(final String jobName) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                        if (printManager != null) {
                            String safeJob = (jobName == null || jobName.trim().isEmpty())
                                    ? "Rk_image Storyboard"
                                    : jobName.trim();
                            PrintDocumentAdapter adapter = storyboardWebView.createPrintDocumentAdapter(safeJob);
                            printManager.print(safeJob, adapter, new PrintAttributes.Builder().build());
                        } else {
                            Toast.makeText(MainActivity.this, "PDF Print service unavailable", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "PDF Export error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }

        @JavascriptInterface
        public void openImageGenerator(final String promptToCopy) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (promptToCopy != null && !promptToCopy.trim().isEmpty()) {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Rk_image Prompt", promptToCopy));
                        }
                        Toast.makeText(MainActivity.this, "Prompt copied! Paste in Image Gen", Toast.LENGTH_SHORT).show();
                    }
                    switchToTab(false);
                }
            });
        }

        @JavascriptInterface
        public void showToast(final String message) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(MainActivity.this, message == null ? "" : message, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (!showingStoryboard) {
            if (imageGenWebView != null && imageGenWebView.canGoBack()) {
                imageGenWebView.goBack();
            } else {
                switchToTab(true);
            }
        } else {
            super.onBackPressed();
        }
    }
}
