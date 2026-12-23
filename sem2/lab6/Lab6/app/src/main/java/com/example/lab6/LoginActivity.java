package com.example.lab6;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class LoginActivity extends NetworkActivity {
    private EditText username;
    private EditText password;
    private Button signIn;
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_login);
        fitScreen(findViewById(R.id.screen));
        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        signIn = findViewById(R.id.signIn);
        status = findViewById(R.id.loginStatus);
        signIn.setOnClickListener(v -> signIn());
        password.setOnEditorActionListener((view, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) {
                signIn();
                return true;
            }
            return false;
        });
        if (getIntent().getBooleanExtra("expired", false)) {
            showStatus(getString(R.string.session_expired), true);
        }
    }

    private void signIn() {
        if (!signIn.isEnabled()) {
            return;
        }
        String user = username.getText().toString().trim();
        String secret = password.getText().toString();
        if (user.isEmpty() || user.contains(":") || secret.isEmpty()) {
            showStatus(getString(R.string.login_required), true);
            return;
        }
        signIn.setEnabled(false);
        showStatus(getString(R.string.logging_in), false);
        request(() -> new ApiClient(user, secret).login(), session -> {
            password.setText("");
            ApiClient.setSession(session);
            startActivity(new Intent(this, TaskManagerActivity.class));
            finish();
        }, error -> {
            signIn.setEnabled(true);
            showStatus(errorMessage(error), true);
        });
    }

    private void showStatus(String message, boolean error) {
        status.setVisibility(View.VISIBLE);
        status.setTextColor(getColor(error ? R.color.error : R.color.muted));
        status.setText(message);
    }
}
