package deck.portal;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.EditText;

public class MainActivity extends Activity {
    private WebView web;
    private AlertDialog dialog;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) askAddress();
            }
        });
        setContentView(web);
        String url = getPreferences(MODE_PRIVATE).getString("url", "");
        if (url.isEmpty()) askAddress(); else web.loadUrl(url);
    }

    private void askAddress() {
        if (dialog != null && dialog.isShowing()) return;
        final EditText box = new EditText(this);
        box.setSingleLine();
        box.setText(getPreferences(MODE_PRIVATE).getString("url", "http://192.168.1.13:8765/?key="));
        dialog = new AlertDialog.Builder(this)
            .setTitle("Địa chỉ Portal Deck (xem trong file deck_key.txt trên PC)")
            .setView(box)
            .setPositiveButton("Kết nối", (d, w) -> {
                String url = box.getText().toString().trim();
                getPreferences(MODE_PRIVATE).edit().putString("url", url).apply();
                web.loadUrl(url);
            })
            .show();
    }

    @Override
    public void onBackPressed() { askAddress(); }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
}
