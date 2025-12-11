package com.unimus161.apitodo;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TodoDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_DEADLINE = "extra_deadline";

    private TextView txtTitle;
    private TextView txtTime;
    private TextView txtCountdown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo_detail);

        txtTitle = findViewById(R.id.txtDetailTitle);
        txtTime = findViewById(R.id.txtDetailTime);
        txtCountdown = findViewById(R.id.txtCountdown);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String deadline = getIntent().getStringExtra(EXTRA_DEADLINE);

        if (title != null) txtTitle.setText(title);
        if (deadline != null) txtTime.setText(deadline);

        long fiveMinutes = 5 * 60 * 1000L;
        new CountDownTimer(fiveMinutes, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                long m = seconds / 60;
                long s = seconds % 60;
                txtCountdown.setText(String.format("00:%02d:%02d", m, s));
            }

            @Override
            public void onFinish() {
                txtCountdown.setText("Started");
            }
        }.start();
    }
}
