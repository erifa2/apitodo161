package com.unimus161.apitodo;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    private final Context context;
    private final List<Todo> list;

    public TodoAdapter(Context context, List<Todo> list) {
        this.context = context;
        this.list = list;
    }

    public void updateData(List<Todo> newList) {
        this.list.clear();
        if (newList != null) {
            this.list.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.itemtodo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Todo item = list.get(position);

        h.txtTitle.setText(item.getTitle());

        String deadlineText = item.getDeadline() != null && !item.getDeadline().isEmpty()
                ? item.getDeadline()
                : "8.00 - 11.00 AM";
        h.txtDeadline.setText(deadlineText);

        // icon default (bisa diganti asset lain)
        h.imgIcon.setImageResource(R.mipmap.ic_launcher_round);

        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, TodoDetailActivity.class);
            i.putExtra(TodoDetailActivity.EXTRA_TITLE, item.getTitle());
            i.putExtra(TodoDetailActivity.EXTRA_DEADLINE, deadlineText);
            context.startActivity(i);
        });

        h.itemView.setOnLongClickListener(v -> {
            showEditDialog(item);
            return true;
        });

        h.btnDelete.setOnClickListener(v -> showDeleteConfirm(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDeadline;
        ImageButton btnDelete;
        ImageView imgIcon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDeadline = itemView.findViewById(R.id.txtDeadline);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            imgIcon = itemView.findViewById(R.id.imgIcon);
        }
    }

    // ===== KONFIRMASI HAPUS =====

    private void showDeleteConfirm(Todo todo) {
        new AlertDialog.Builder(context)
                .setTitle("Hapus Tugas")
                .setMessage("Yakin ingin menghapus \"" + todo.getTitle() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteTodo(todo))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteTodo(Todo todo) {
        ApiClient.getService().deleteTodo(todo.getId()).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(context, "Gagal menghapus tugas", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                list.remove(todo);
                notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(context, "Gagal menghapus: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ===== EDIT NAMA & TENGGAT =====

    private void showEditDialog(Todo todo) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_todo, null);
        EditText edtTitle = view.findViewById(R.id.edtTitle);
        EditText edtDeadline = view.findViewById(R.id.edtDeadline);

        edtTitle.setText(todo.getTitle());
        edtDeadline.setText(todo.getDeadline());

        new AlertDialog.Builder(context)
                .setTitle("Edit Tugas")
                .setView(view)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newTitle = edtTitle.getText().toString().trim();
                    String newDeadline = edtDeadline.getText().toString().trim();

                    // kirim ke server (kalau PHP siap)
                    ApiClient.getService().updateTodo(todo.getId(), newTitle)
                            .enqueue(new Callback<BasicResponse>() {
                                @Override
                                public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                                    if (!response.isSuccessful() || response.body() == null) {
                                        Toast.makeText(context, "Gagal mengupdate", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                                    todo.setTitle(newTitle);
                                    todo.setDeadline(newDeadline);
                                    notifyDataSetChanged();
                                }

                                @Override
                                public void onFailure(Call<BasicResponse> call, Throwable t) {
                                    Toast.makeText(context, "Error: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
