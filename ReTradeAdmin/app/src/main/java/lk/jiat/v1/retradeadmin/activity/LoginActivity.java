package lk.jiat.v1.retradeadmin.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import lk.jiat.v1.retradeadmin.databinding.ActivityLoginBinding;
import lk.jiat.v1.retradeadmin.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(
                getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sessionManager = new SessionManager(this);

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail
                    .getText().toString().trim();
            String password = binding.etPassword
                    .getText().toString().trim();

            if (email.isEmpty()) {
                binding.etEmail.setError(
                        "Email required");
                return;
            }
            if (password.isEmpty()) {
                binding.etPassword.setError(
                        "Password required");
                return;
            }

            binding.btnLogin.setEnabled(false);
            binding.btnLogin.setText("Signing in...");

            auth.signInWithEmailAndPassword(
                            email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String uid = auth
                                    .getCurrentUser()
                                    .getUid();
                            checkAdminRole(uid, email);
                        } else {
                            binding.btnLogin
                                    .setEnabled(true);
                            binding.btnLogin
                                    .setText("Sign In");
                            Toast.makeText(this,
                                    "Invalid credentials",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    private void checkAdminRole(String uid,
                                String email) {
        db.collection("users")
                .document(uid)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() &&
                            task.getResult() != null &&
                            task.getResult().exists()) {

                        String role = task.getResult()
                                .getString("role");

                        if ("admin".equals(role)) {
                            sessionManager
                                    .saveSession(email);
                            startActivity(new Intent(
                                    this, MainActivity.class));
                            finish();
                        } else {
                            auth.signOut();
                            binding.btnLogin
                                    .setEnabled(true);
                            binding.btnLogin
                                    .setText("Sign In");
                            Toast.makeText(this,
                                    "Access denied. " +
                                            "Admin accounts only.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        auth.signOut();
                        binding.btnLogin.setEnabled(true);
                        binding.btnLogin.setText("Sign In");
                        Toast.makeText(this,
                                "Account not found",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}