package com.example.lab6;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

abstract class NetworkActivity extends AppCompatActivity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    void fitScreen(View screen) {
        int left = screen.getPaddingLeft();
        int top = screen.getPaddingTop();
        int right = screen.getPaddingRight();
        int bottom = screen.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(screen, (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(left + safe.left, top + safe.top, right + safe.right, bottom + safe.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(screen);
    }

    <T> void request(Callable<T> action, Consumer<T> success, Consumer<Exception> failure) {
        worker.submit(() -> {
            try {
                T result = action.call();
                deliver(() -> success.accept(result));
            } catch (Exception exception) {
                deliver(() -> failure.accept(exception));
            }
        });
    }

    String errorMessage(Exception exception) {
        if (exception instanceof ApiClient.HttpFailure failure) {
            return switch (failure.status) {
                case 401 -> getString(R.string.invalid_login);
                case 403 -> getString(R.string.forbidden);
                default -> getString(R.string.http_error, failure.status);
            };
        }
        if (exception instanceof InterruptedIOException) {
            return getString(R.string.timeout);
        }
        if (exception instanceof IOException) {
            return getString(R.string.offline);
        }
        return getString(R.string.bad_response);
    }

    private void deliver(Runnable callback) {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                callback.run();
            }
        });
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
