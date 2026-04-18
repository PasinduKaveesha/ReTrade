package lk.jiat.v1.retrade.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import lk.jiat.v1.retrade.databinding.ActivitySignInBinding;
import lk.jiat.v1.retrade.utils.SessionManager;

public class SignInActivity extends AppCompatActivity {

    private ActivitySignInBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sessionManager = new SessionManager(this);

        binding.signinBtnSignup.setOnClickListener(view ->
                startActivity(new Intent(
                        SignInActivity.this, SignUpActivity.class)));

        binding.signinBtnPhone.setOnClickListener(view ->
                startActivity(new Intent(
                        SignInActivity.this, PhoneAuthActivity.class)));

        binding.signinBtnSignin.setOnClickListener(view -> {

            String email = binding.signinInputEmail
                    .getText().toString().trim();
            String password = binding.signinInputPassword
                    .getText().toString().trim();

            if (email.isEmpty()) {
                binding.signinInputEmail.setError(
                        "Email is required");
                binding.signinInputEmail.requestFocus();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS
                    .matcher(email).matches()) {
                binding.signinInputEmail.setError(
                        "Enter a valid email");
                binding.signinInputEmail.requestFocus();
                return;
            }
            if (password.isEmpty()) {
                binding.signinInputPassword.setError(
                        "Password is required");
                binding.signinInputPassword.requestFocus();
                return;
            }

            binding.signinBtnSignin.setEnabled(false);
            binding.signinBtnSignin.setText("Signing in...");

            firebaseAuth.signInWithEmailAndPassword(
                            email, password)
                    .addOnCompleteListener(
                            new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(
                                        @NonNull Task<AuthResult> task) {
                                    if (task.isSuccessful()) {
                                        FirebaseUser user =
                                                firebaseAuth.getCurrentUser();
                                        if (user != null) {
                                            checkUserRole(user);
                                        }
                                    } else {
                                        binding.signinBtnSignin
                                                .setEnabled(true);
                                        binding.signinBtnSignin
                                                .setText("Sign In");
                                        Toast.makeText(
                                                SignInActivity.this,
                                                "Authentication failed: " + task.getException().getMessage(),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
        });
    }

    private void checkUserRole(FirebaseUser user) {
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                String role = document.getString("role");
                                if ("client".equals(role)) {
                                    sessionManager.saveSession(
                                            user.getUid(),
                                            user.getEmail() != null ?
                                                    user.getEmail() : "",
                                            document.getString("name") != null ?
                                                    document.getString("name") : "User"
                                    );
                                    updateUI(user);
                                } else {
                                    firebaseAuth.signOut();
                                    binding.signinBtnSignin.setEnabled(true);
                                    binding.signinBtnSignin.setText("Sign In");
                                    Toast.makeText(SignInActivity.this,
                                            "Access denied. Only clients can log in.",
                                            Toast.LENGTH_LONG).show();
                                }
                            } else {
                                firebaseAuth.signOut();
                                binding.signinBtnSignin.setEnabled(true);
                                binding.signinBtnSignin.setText("Sign In");
                                Toast.makeText(SignInActivity.this,
                                        "User data not found.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            firebaseAuth.signOut();
                            binding.signinBtnSignin.setEnabled(true);
                            binding.signinBtnSignin.setText("Sign In");
                            Toast.makeText(SignInActivity.this,
                                    "Failed to verify user role.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void updateUI(FirebaseUser user) {
        startActivity(new Intent(
                SignInActivity.this, HomeActivity.class));
        finish();
    }
}