package com.unimus161.apitodo;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText inputTodo;
    private MaterialButton btnAdd;
    private RecyclerView rvTodo;
    private TextView emptyState;

    // header & pinned
    private TextView txtGreetingName;
    private TextView txtTasksInfo;
    private View cardPinned;
    private TextView txtPinnedTitle;
    private TextView txtPinnedTime;

    private TodoAdapter adapter;
    private List<Todo> currentData;

    private static final String PREFS = "user_prefs";
    private static final String KEY_NAME = "user_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputTodo  = findViewById(R.id.inputTodo);
        btnAdd     = findViewById(R.id.btnAdd);
        rvTodo     = findViewById(R.id.rvTodo);
        emptyState = findViewById(R.id.emptyState);

        txtGreetingName = findViewById(R.id.txtGreetingName);
        txtTasksInfo    = findViewById(R.id.txtTasksInfo);
        cardPinned      = findViewById(R.id.cardPinned);
        txtPinnedTitle  = findViewById(R.id.txtPinnedTitle);
        txtPinnedTime   = findViewById(R.id.txtPinnedTime);

        rvTodo.setLayoutManager(new LinearLayoutManager(this));

        // set nama awal dari SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String name = prefs.getString(KEY_NAME, "Erifa");
        txtGreetingName.setText("Hello, " + name);

        txtGreetingName.setOnClickListener(v -> showEditNameDialog());

        btnAdd.setOnClickListener(v -> addTodo());

        loadTodo();
    }

    private void showEditNameDialog() {
        final TextInputEditText input = new TextInputEditText(this);
        input.setHint("Your name");

        new AlertDialog.Builder(this)
                .setTitle("Ganti Nama")
                .setView(input)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newName = input.getText() != null ? input.getText().toString().trim() : "";
                    if (newName.isEmpty()) newName = "Erifa";

                    txtGreetingName.setText("Hello, " + newName);

                    SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
                    prefs.edit().putString(KEY_NAME, newName).apply();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void addTodo() {
        String title = "";
        if (inputTodo.getText() != null) {
            title = inputTodo.getText().toString().trim();
        }

        btnAdd.setEnabled(false);

        ApiClient.getService().addTodo(title).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                btnAdd.setEnabled(true);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(MainActivity.this,
                            "Gagal menambah tugas (response tidak valid)",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(MainActivity.this,
                        response.body().message != null ? response.body().message : "Berhasil menambah tugas",
                        Toast.LENGTH_SHORT).show();

                inputTodo.setText("");
                loadTodo();
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                btnAdd.setEnabled(true);
                Toast.makeText(MainActivity.this,
                        "Gagal menambah tugas: " + t.getLocalizedMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTodo() {
        emptyState.setText("Memuat data...");
        emptyState.setVisibility(View.VISIBLE);
        rvTodo.setVisibility(View.GONE);

        ApiClient.getService().getTodo().enqueue(new Callback<TodoResponse>() {
            @Override
            public void onResponse(Call<TodoResponse> call, Response<TodoResponse> r) {
                if (!r.isSuccessful() || r.body() == null) {
                    showError("Gagal memuat daftar tugas (response tidak valid)");
                    return;
                }

                TodoResponse body = r.body();
                if (!body.status) {
                    showError(body.message != null ? body.message : "Gagal memuat daftar tugas dari server");
                    return;
                }

                currentData = body.getData();
                updateHeaderAndPinned(currentData);

                if (currentData == null || currentData.isEmpty()) {
                    rvTodo.setVisibility(View.GONE);
                    emptyState.setVisibility(View.VISIBLE);
                    emptyState.setText("Belum ada tugas");
                } else {
                    rvTodo.setVisibility(View.VISIBLE);
                    emptyState.setVisibility(View.GONE);

                    if (adapter == null) {
                        adapter = new TodoAdapter(MainActivity.this, currentData);
                        rvTodo.setAdapter(adapter);
                    } else {
                        adapter.updateData(currentData);
                    }
                }
            }

            @Override
            public void onFailure(Call<TodoResponse> call, Throwable t) {
                showError("Gagal memuat data: " + t.getLocalizedMessage());
            }
        });
    }

    private void updateHeaderAndPinned(List<Todo> data) {
        int count = (data == null) ? 0 : data.size();
        txtTasksInfo.setText("Today you have " + count + " tasks");

        if (data == null || data.isEmpty()) {
            txtPinnedTitle.setText("Cycling Around");
            txtPinnedTime.setText("8.00 - 11.00 AM");
            cardPinned.setOnClickListener(null);
            return;
        }

        Todo pinned = data.get(0);
        txtPinnedTitle.setText(pinned.getTitle());
        String timeText = pinned.getDeadline() != null && !pinned.getDeadline().isEmpty()
                ? pinned.getDeadline()
                : "8.00 - 11.00 AM";
        txtPinnedTime.setText(timeText);

        cardPinned.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, TodoDetailActivity.class);
            i.putExtra(TodoDetailActivity.EXTRA_TITLE, pinned.getTitle());
            i.putExtra(TodoDetailActivity.EXTRA_DEADLINE, timeText);
            startActivity(i);
        });
    }

    private void showError(String msg) {
        rvTodo.setVisibility(View.GONE);
        emptyState.setVisibility(View.VISIBLE);
        emptyState.setText(msg);
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
