package vn.edu.vhu.ltdd.a2stopwatch;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "A2_221A010953";
    private static final String KEY_RUNNING = "running";
    private static final String KEY_ACCUMULATED = "accumulated";
    private static final String KEY_START = "start";
    private static final String KEY_RECREATE = "recreate";
    private static final String KEY_LAPS = "laps";

    private TextView tvTime, tvStatus, tvRecreate, tvLaps;
    private Button btnStartPause, btnLap;
    private boolean running;
    private long accumulated;
    private long startTime;
    private int recreateCount;
    private ArrayList<String> laps = new ArrayList<>();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            updateTimeText();
            handler.postDelayed(this, 100);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        View root = findViewById(R.id.main);
        // Hai bố cục dùng kiểu view gốc khác nhau. Đồng hồ lưu trạng thái qua Bundle.
        root.setSaveFromParentEnabled(false);
        int left = root.getPaddingLeft();
        int top = root.getPaddingTop();
        int right = root.getPaddingRight();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(left + bars.left, top + bars.top,
                    right + bars.right, bottom + bars.bottom);
            return insets;
        });

        tvTime = findViewById(R.id.tvTime);
        tvStatus = findViewById(R.id.tvStatus);
        tvRecreate = findViewById(R.id.tvRecreate);
        tvLaps = findViewById(R.id.tvLaps);
        btnStartPause = findViewById(R.id.btnStartPause);
        btnLap = findViewById(R.id.btnLap);

        if (savedInstanceState != null) {
            running = savedInstanceState.getBoolean(KEY_RUNNING);
            accumulated = savedInstanceState.getLong(KEY_ACCUMULATED);
            startTime = savedInstanceState.getLong(KEY_START);
            recreateCount = savedInstanceState.getInt(KEY_RECREATE) + 1;
            ArrayList<String> restored = savedInstanceState.getStringArrayList(KEY_LAPS);
            if (restored != null) laps = restored;
            Log.d(TAG, "onCreate: KHOI PHUC, running=" + running
                    + ", accumulated=" + accumulated + "ms, laps=" + laps.size());
        } else {
            Log.d(TAG, "onCreate: khoi tao moi (savedInstanceState = null)");
        }

        btnStartPause.setOnClickListener(v -> {
            if (running) pauseStopwatch();
            else startStopwatch();
        });
        findViewById(R.id.btnReset).setOnClickListener(v -> resetStopwatch());
        btnLap.setOnClickListener(v -> recordLap());
        findViewById(R.id.btnFinish).setOnClickListener(v -> finish());
        updateUi();
    }

    private long elapsed() {
        return running ? accumulated + SystemClock.elapsedRealtime() - startTime : accumulated;
    }

    private static String formatTime(long milliseconds) {
        return String.format(Locale.getDefault(), "%02d:%02d.%d",
                milliseconds / 60000, milliseconds % 60000 / 1000,
                milliseconds % 1000 / 100);
    }

    private void startStopwatch() {
        if (running) return;
        running = true;
        startTime = SystemClock.elapsedRealtime();
        startTicking();
        updateUi();
        Log.i(TAG, "BAT DAU dem gio");
    }

    private void pauseStopwatch() {
        if (!running) return;
        accumulated = elapsed();
        running = false;
        stopTicking();
        updateUi();
        Log.i(TAG, "TAM DUNG tai " + accumulated + "ms");
    }

    private void resetStopwatch() {
        running = false;
        accumulated = 0L;
        startTime = 0L;
        laps.clear();
        stopTicking();
        updateUi();
        Log.i(TAG, "DAT LAI ve 00:00.0, xoa cac vong");
    }

    private void recordLap() {
        if (!running) return;
        String lap = getString(R.string.lap_entry, laps.size() + 1, formatTime(elapsed()));
        laps.add(lap);
        updateLaps();
        Log.i(TAG, lap);
    }

    private void startTicking() {
        handler.removeCallbacks(ticker);
        if (running) handler.post(ticker);
    }

    private void stopTicking() {
        handler.removeCallbacks(ticker);
    }

    private void updateTimeText() {
        tvTime.setText(formatTime(elapsed()));
    }

    private void updateLaps() {
        if (laps.isEmpty()) {
            tvLaps.setText(R.string.no_laps);
            return;
        }
        StringBuilder text = new StringBuilder();
        for (String lap : laps) text.append(lap).append('\n');
        tvLaps.setText(text.toString().trim());
    }

    private void updateUi() {
        updateTimeText();
        btnStartPause.setText(running ? R.string.pause : R.string.start);
        btnLap.setEnabled(running);
        tvStatus.setText(running ? R.string.status_running : R.string.status_paused);
        tvRecreate.setText(getString(R.string.recreate_count, recreateCount));
        updateLaps();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume - bat lai cap nhat giao dien");
        startTicking();
        updateUi();
    }

    @Override
    protected void onPause() {
        stopTicking();
        Log.d(TAG, "onPause - dung cap nhat, giu moc thoi gian");
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override
    protected void onDestroy() {
        stopTicking();
        Log.d(TAG, "onDestroy");
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_RUNNING, running);
        outState.putLong(KEY_ACCUMULATED, accumulated);
        outState.putLong(KEY_START, startTime);
        outState.putInt(KEY_RECREATE, recreateCount);
        outState.putStringArrayList(KEY_LAPS, new ArrayList<>(laps));
        Log.d(TAG, "onSaveInstanceState - luu " + elapsed() + "ms, laps=" + laps.size());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        updateUi();
        Log.d(TAG, "onRestoreInstanceState - sau onStart");
    }
}
