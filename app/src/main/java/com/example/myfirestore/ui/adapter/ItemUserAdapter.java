package com.example.myfirestore.ui.adapter;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirestore.data.entitas.User;
import com.example.myfirestore.databinding.ListItemUserBinding;
import com.example.myfirestore.ui.EditDataActivity;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ItemUserAdapter extends RecyclerView.Adapter<ItemUserAdapter.ViewHolder> {

    private Context context;
    private List<User> mList;

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private RecyclerView.Adapter<RecyclerView.ViewHolder> adapter;

    private Object getAdapterPosition() {
        return null;
    }


    public ItemUserAdapter(Context context, List<User> mList) {
        this.context = context;
        this.mList = mList;
    }

    @NonNull
    @Override
    public ItemUserAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ListItemUserBinding binding = ListItemUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemUserAdapter.ViewHolder holder, @SuppressLint("RecyclerView") int position) {

        final User user = mList.get(position);

        if (user != null) {
            holder.binding.tvNama.setText(user.getNama());
            holder.binding.tvEmail.setText(user.getEmail());
            holder.binding.tvPassword.setText(user.getPassword());

            holder.binding.ibEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                    builder.setTitle("User")
                            .setItems(new CharSequence[]{"Edit", "Hapus", "Batal"},new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    switch (which) {
                                        case 0:
                                            Intent intent = new Intent(context, EditDataActivity.class);
                                            intent.putExtra("user", user);
                                            context.startActivity(intent);
                                            break;
                                        case 1:
                                            deleteUser(user.getId(), position);
                                            break;
                                        case 2:
                                            dialog.dismiss();
                                            break;
                                    }
                                }
                            }).show();

                }
            });
            holder.binding.ibProfil.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                    builder.setTitle("User")
                            .setItems(new CharSequence[]{"Edit", "Hapus", "Batal"},new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    switch (which) {
                                        case 0:
                                            Intent intent = new Intent(context, EditDataActivity.class);
                                            intent.putExtra("user", user);   // jika perlu kirim data user
                                            context.startActivity(intent);
                                            break;
                                        case 1:
                                            deleteUser(user.getId(), position);
                                            break;
                                        case 2:
                                            dialog.dismiss();
                                            break;
                                    }
                                }
                            }).show();

                }
            });
        }

    }

    private void deleteUser(String id, int position) {
        db.collection("Users").document(id)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(context, "User Berhasil Dihapus", Toast.LENGTH_SHORT).show();
                        mList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, mList.size());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(context, "User Gagal Dihapus", Toast.LENGTH_SHORT).show();
                    }
                });
        // Dapatkan ID dokumen yang ingin dihapus
        String userId = mList.get(position).getId(); // Pastikan model User Anda menyimpan ID dokumen

// Hapus dari Firestore
        FirebaseFirestore.getInstance().collection("users").document(userId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    // SUKSES: Hapus dari tampilan lokal agar sinkron
                    mList.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(context, "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    // GAGAL: Beritahu user
                    Toast.makeText(context, "Gagal menghapus: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ListItemUserBinding binding;
        public ViewHolder(@NonNull ListItemUserBinding itemView) {
            super(itemView.getRoot());
            binding = itemView;
        }
    }
}
