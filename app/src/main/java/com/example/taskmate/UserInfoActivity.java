package com.example.taskmate;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Patterns;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import de.hdodenhof.circleimageview.CircleImageView;

public class UserInfoActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etMail;
    private MaterialButton btnEditInfo, btnSignOut;
    private CircleImageView profileIcon;
    private TextView tvRemovePhoto;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;
    private boolean hasCustomPhoto = false;

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        userId = mAuth.getCurrentUser().getUid();

        etUsername = findViewById(R.id.etUsername);
        etMail = findViewById(R.id.etMail);
        btnEditInfo = findViewById(R.id.btnEditInfo);
        btnSignOut = findViewById(R.id.btnSignOut);
        profileIcon = findViewById(R.id.profileIcon);
        tvRemovePhoto = findViewById(R.id.tvRemovePhoto);

        // Image picker
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) uploadProfileImage(uri);
                });

        // Tap profile to change photo
        profileIcon.setOnClickListener(v ->
                imagePickerLauncher.launch("image/*"));

        // Tap "Remove photo" to delete
        tvRemovePhoto.setOnClickListener(v -> removeProfilePhoto());

        loadUserInfo();

        btnEditInfo.setOnClickListener(v -> showEditInfoDialog());
        btnSignOut.setOnClickListener(v -> showSignOutDialog());
    }

    private void uploadProfileImage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            Bitmap resized = Bitmap.createScaledBitmap(bitmap, 200, 200, true);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            resized.compress(Bitmap.CompressFormat.JPEG, 70, baos);
            byte[] imageBytes = baos.toByteArray();
            String base64Image = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            db.collection("users").document(userId)
                    .update("profileImage", base64Image)
                    .addOnSuccessListener(unused -> {
                        profileIcon.setImageBitmap(resized);
                        // Show remove button when photo is set
                        tvRemovePhoto.setVisibility(View.VISIBLE);
                        hasCustomPhoto = true;
                        Toast.makeText(UserInfoActivity.this,
                                "Profile photo updated!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> Toast.makeText(UserInfoActivity.this,
                            "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void removeProfilePhoto() {
        db.collection("users").document(userId)
                .update("profileImage", "")
                .addOnSuccessListener(unused -> {
                    // Reset to default avatar
                    profileIcon.setImageResource(R.drawable.ic_profile);
                    tvRemovePhoto.setVisibility(View.GONE);
                    hasCustomPhoto = false;
                    Toast.makeText(UserInfoActivity.this,
                            "Profile photo removed", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(UserInfoActivity.this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void loadUserInfo() {
        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        etUsername.setText(doc.getString("username"));
                        etMail.setText(doc.getString("email"));

                        String base64Image = doc.getString("profileImage");
                        if (base64Image != null && !base64Image.isEmpty()) {
                            // Has custom photo
                            byte[] imageBytes = Base64.decode(base64Image, Base64.DEFAULT);
                            Bitmap bitmap = BitmapFactory.decodeByteArray(
                                    imageBytes, 0, imageBytes.length);
                            profileIcon.setImageBitmap(bitmap);
                            tvRemovePhoto.setVisibility(View.VISIBLE);
                            hasCustomPhoto = true;
                        } else {
                            // No photo — show default avatar
                            profileIcon.setImageResource(R.drawable.ic_profile);
                            tvRemovePhoto.setVisibility(View.GONE);
                            hasCustomPhoto = false;
                        }
                    }
                });
    }

    private void showSignOutDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_sign_out);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setDimAmount(0.5f);

        MaterialButton btnOk = dialog.findViewById(R.id.btnOk);
        MaterialButton btnCancel = dialog.findViewById(R.id.btnCancel);

        btnOk.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(UserInfoActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showEditInfoDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_edit_info);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setDimAmount(0.5f);

        TextInputEditText etNewUsername = dialog.findViewById(R.id.etNewUsername);
        TextInputEditText etNewMail = dialog.findViewById(R.id.etNewMail);
        MaterialButton btnOk = dialog.findViewById(R.id.btnOk);
        MaterialButton btnCancel = dialog.findViewById(R.id.btnCancel);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnOk.setOnClickListener(v -> {
            String newUsername = etNewUsername.getText().toString().trim();
            String newMail = etNewMail.getText().toString().trim();

            if (newUsername.isEmpty() && newMail.isEmpty()) {
                Toast.makeText(this, "Please fill at least one field",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newMail.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(newMail).matches()) {
                etNewMail.setError("Enter valid email");
                return;
            }

            if (!newUsername.isEmpty() && !newMail.isEmpty()) {
                db.collection("users").document(userId)
                        .update("username", newUsername, "email", newMail)
                        .addOnSuccessListener(unused -> {
                            mAuth.getCurrentUser().updateEmail(newMail);
                            Toast.makeText(this, "Info updated!", Toast.LENGTH_SHORT).show();
                            loadUserInfo();
                            dialog.dismiss();
                        });
            } else if (!newUsername.isEmpty()) {
                db.collection("users").document(userId)
                        .update("username", newUsername)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Username updated!", Toast.LENGTH_SHORT).show();
                            loadUserInfo();
                            dialog.dismiss();
                        });
            } else {
                db.collection("users").document(userId)
                        .update("email", newMail)
                        .addOnSuccessListener(unused -> {
                            mAuth.getCurrentUser().updateEmail(newMail);
                            Toast.makeText(this, "Email updated!", Toast.LENGTH_SHORT).show();
                            loadUserInfo();
                            dialog.dismiss();
                        });
            }
        });

        dialog.show();
    }
}