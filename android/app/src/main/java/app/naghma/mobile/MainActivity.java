package app.naghma.mobile;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements Engine.Listener {

    private static final int MAX_LOG_LINES = 400;

    private final String[] formats = {
            "Audio — MP3 (best)",
            "Audio — M4A",
            "Audio — OPUS",
            "Audio — FLAC (lossless)",
            "Video — MP4 4K"
    };

    private TextInputEditText input;
    private MaterialAutoCompleteTextView format;
    private MaterialButton download, stop;
    private LinearProgressIndicator progress;
    private TextView status, log;

    private Engine engine;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final StringBuilder logBuffer = new StringBuilder();
    private int logLines;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        input = findViewById(R.id.input);
        format = findViewById(R.id.format);
        download = findViewById(R.id.download);
        stop = findViewById(R.id.stop);
        progress = findViewById(R.id.progress);
        status = findViewById(R.id.status);
        log = findViewById(R.id.log);

        format.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, formats));
        format.setText(formats[0], false);

        engine = new Engine(this);

        download.setOnClickListener(v -> start());
        stop.setOnClickListener(v -> {
            engine.cancel();
            stop.setEnabled(false);
            setStatus(getString(R.string.stop) + "…");
        });

        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString("log");
            if (saved != null) {
                log.setText(saved);
                logBuffer.append(saved);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("log", log.getText().toString());
    }

    // ------------------------------------------------------------------ download

    private void start() {
        String raw = input.getText() == null ? "" : input.getText().toString().trim();
        if (raw.isEmpty()) {
            input.setError(getString(R.string.tagline));
            return;
        }

        List<String> targets = new ArrayList<>();
        for (String line : raw.split("\\r?\\n")) {
            String t = line.trim();
            if (!t.isEmpty()) targets.add(t);
        }
        if (targets.isEmpty()) return;

        int fmt = indexOf(format.getText().toString());

        clearLog();
        progress.setIndeterminate(false);
        progress.setProgress(0);
        download.setEnabled(false);
        stop.setEnabled(true);
        setStatus(getString(R.string.preparing));

        engine.run(targets, fmt, true, this);
    }

    private int indexOf(String label) {
        for (int i = 0; i < formats.length; i++) if (formats[i].equals(label)) return i;
        return 0;
    }

    @Override
    public void onLine(String line) {
        append(line);
    }

    @Override
    public void onProgress(int percent) {
        progress.setProgress(percent);
        setStatus(getString(R.string.downloading) + " " + percent + "%");
    }

    @Override
    public void onItemDone(String target, boolean ok) {
        append(ok ? "  ok  " + target : "  failed  " + target);
    }

    @Override
    public void onAllDone(int ok, int failed) {
        download.setEnabled(true);
        stop.setEnabled(false);
        progress.setProgress(100);
        setStatus(getString(R.string.done, ok + " ok · " + failed + " failed"));
        ui.postDelayed(() -> progress.setProgress(0), 1200);
    }

    // ----------------------------------------------------------------------- ui

    private void setStatus(String text) {
        status.setText(text);
    }

    private void clearLog() {
        logBuffer.setLength(0);
        logLines = 0;
        log.setText("");
    }

    private void append(String line) {
        if (logLines >= MAX_LOG_LINES) {
            int cut = logBuffer.indexOf("\n", logBuffer.length() / 2);
            if (cut > 0) {
                logBuffer.delete(0, cut + 1);
                logLines = logBuffer.toString().split("\n").length;
            }
        }
        logBuffer.append(line).append('\n');
        logLines++;
        log.setText(logBuffer.toString());
    }
}
