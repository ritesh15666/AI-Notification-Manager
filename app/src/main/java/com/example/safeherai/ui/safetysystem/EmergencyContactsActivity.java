package com.example.safeherai.ui.safetysystem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.safeherai.R;
import com.example.safeherai.data.network.ApiClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmergencyContactsActivity extends AppCompatActivity {
    private ContactsAdapter adapter;
    private List<Map<String, Object>> contactList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contacts);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.recyclerViewContacts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ContactsAdapter(this, contactList, this::deleteContact);
        recyclerView.setAdapter(adapter);

        MaterialButton btnAddContact = findViewById(R.id.btnAddContact);
        btnAddContact.setOnClickListener(v -> showAddContactDialog());

        fetchContacts();
    }

    private void fetchContacts() {
        ApiClient.getApiService(this).getContacts().enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    contactList = response.body();
                    adapter.setContacts(contactList);
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                Toast.makeText(EmergencyContactsActivity.this, "Failed to load contacts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddContactDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        TextInputEditText etName = dialogView.findViewById(R.id.etContactName);
        TextInputEditText etPhone = dialogView.findViewById(R.id.etContactPhone);

        builder.setView(dialogView)
                .setTitle("Add Emergency Contact")
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    if (!name.isEmpty() && !phone.isEmpty()) {
                        addContact(name, phone);
                    } else {
                        Toast.makeText(this, "Name and phone required", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addContact(String name, String phone) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("phone_number", phone);
        body.put("relationship", "Family");
        body.put("priority", 1);

        ApiClient.getApiService(this).addContact(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EmergencyContactsActivity.this, "Contact added", Toast.LENGTH_SHORT).show();
                    fetchContacts();
                } else {
                    Toast.makeText(EmergencyContactsActivity.this, "Failed to add contact", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(EmergencyContactsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteContact(String contactId) {
        ApiClient.getApiService(this).deleteContact(contactId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EmergencyContactsActivity.this, "Contact deleted", Toast.LENGTH_SHORT).show();
                    fetchContacts();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(EmergencyContactsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Adapter for contacts
    static class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.ViewHolder> {
        private final android.content.Context context;
        private List<Map<String, Object>> contacts;
        private final OnDeleteListener onDeleteListener;

        interface OnDeleteListener {
            void onDelete(String id);
        }

        ContactsAdapter(android.content.Context context, List<Map<String, Object>> contacts, OnDeleteListener onDeleteListener) {
            this.context = context;
            this.contacts = contacts;
            this.onDeleteListener = onDeleteListener;
        }

        void setContacts(List<Map<String, Object>> contacts) {
            this.contacts = contacts;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Map<String, Object> contact = contacts.get(position);
            holder.tvName.setText((String) contact.get("name"));
            holder.tvPhone.setText((String) contact.get("phone_number"));
            holder.btnDelete.setOnClickListener(v -> {
                String id = (String) contact.get("id");
                if (id != null && onDeleteListener != null) {
                    onDeleteListener.onDelete(id);
                }
            });
        }

        @Override
        public int getItemCount() {
            return contacts.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvPhone;
            ImageButton btnDelete;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvContactName);
                tvPhone = itemView.findViewById(R.id.tvContactPhone);
                btnDelete = itemView.findViewById(R.id.btnDeleteContact);
            }
        }
    }
}
