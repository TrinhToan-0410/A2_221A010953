package vn.edu.vhu.ltdd.a2stopwatch;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "A2_221A010953";

    private TextView tvLog;
    // Cố ý không lưu history vào Bundle: quan sát Activity mới sau khi xoay (Phần 5).
    private final SpannableStringBuilder history = new SpannableStringBuilder();
    private int step = 0;

    /** Ghi một sự kiện ra Logcat và hiển thị lên màn hình. */
    private void logEvent(String event) {
        step++;
        String time = new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
                .format(new Date());

        int colorRes = R.color.log_default;
        if (event.contains("onPause") || event.contains("onStop")) {
            colorRes = R.color.log_paused;
        } else if (event.contains("onDestroy")) {
            colorRes = R.color.log_destroyed;
        } else if (event.contains("onCreate") || event.contains("onStart") || event.contains("onResume")) {
            colorRes = R.color.log_active;
        }

        String line = step + ". [" + time + "] " + event;
        Log.d(TAG, line);
        SpannableString coloredLine = new SpannableString(line + "\n");
        coloredLine.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, colorRes)),
                0, coloredLine.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        history.append(coloredLine);

        if (tvLog != null) {
            tvLog.setText(history);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        View root = findViewById(R.id.main);
        int left = root.getPaddingLeft();
        int top = root.getPaddingTop();
        int right = root.getPaddingRight();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(left + systemBars.left, top + systemBars.top,
                    right + systemBars.right, bottom + systemBars.bottom);
            return insets;
        });

        tvLog = findViewById(R.id.tvLog);
        Button btnClear = findViewById(R.id.btnClear);
        Button btnCrash = findViewById(R.id.btnCrash);
        Button btnFinish = findViewById(R.id.btnFinish);

        btnClear.setOnClickListener(v -> {
            history.clear();
            step = 0;
            tvLog.setText("");
            Log.i(TAG, "---- Đã xóa lịch sử ----");
        });

        btnCrash.setOnClickListener(v -> {
            try {
                String ten = null;
                Log.d(TAG, "Độ dài tên: " + ten.length());
            } catch (NullPointerException e) {
                Log.e(TAG, "Bắt được lỗi NullPointerException", e);
                Toast.makeText(this, R.string.error_caught, Toast.LENGTH_SHORT).show();
            }
        });

        // finish() để quan sát onDestroy (Android 12+: Back không hủy Activity gốc)
        btnFinish.setOnClickListener(v -> finish());

        String state = (savedInstanceState == null) ? "= null" : "!= null";
        logEvent("onCreate (savedInstanceState " + state + ")");
    }

    @Override
    protected void onStart() {
        super.onStart();
        logEvent("onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        logEvent("onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        logEvent("onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        logEvent("onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        logEvent("onRestart");
    }

    @Override
    protected void onDestroy() {
        logEvent("onDestroy");
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        logEvent("onSaveInstanceState");
    }
}
