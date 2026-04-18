package lk.jiat.v1.retrade.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import lk.jiat.v1.retrade.databinding.ActivitySignUpBinding;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import lk.jiat.v1.retrade.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignUpActivity extends AppCompatActivity {

    private ActivitySignUpBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sessionManager = new SessionManager(this);

        binding.signupBtnBack.setOnClickListener(view -> finish());
        binding.signupBtnSignin.setOnClickListener(view -> finish());

        binding.signupBtnSignup.setOnClickListener(view -> {

            String name = binding.signupInputName
                    .getText().toString().trim();
            String email = binding.signupInputEmail
                    .getText().toString().trim();
            String phone = binding.signupInputPhone
                    .getText().toString().trim();
            String password = binding.signupInputPassword
                    .getText().toString().trim();
            String confirmPassword =
                    binding.signupInputConfirmPassword
                            .getText().toString().trim();

            if (name.isEmpty()) {
                binding.signupInputName.setError("Name is required");
                binding.signupInputName.requestFocus();
                return;
            }
            if (name.length() < 3) {
                binding.signupInputName.setError(
                        "Name must be at least 3 characters");
                binding.signupInputName.requestFocus();
                return;
            }
            if (email.isEmpty()) {
                binding.signupInputEmail.setError("Email is required");
                binding.signupInputEmail.requestFocus();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.signupInputEmail.setError("Enter a valid email");
                binding.signupInputEmail.requestFocus();
                return;
            }
            if (phone.isEmpty()) {
                binding.signupInputPhone.setError("Phone is required");
                binding.signupInputPhone.requestFocus();
                return;
            }
            if (phone.length() < 9) {
                binding.signupInputPhone.setError(
                        "Enter a valid phone number");
                binding.signupInputPhone.requestFocus();
                return;
            }
            if (password.isEmpty()) {
                binding.signupInputPassword.setError(
                        "Password is required");
                binding.signupInputPassword.requestFocus();
                return;
            }
            if (password.length() < 6) {
                binding.signupInputPassword.setError(
                        "Minimum 6 characters");
                binding.signupInputPassword.requestFocus();
                return;
            }
            if (!password.equals(confirmPassword)) {
                binding.signupInputConfirmPassword.setError(
                        "Passwords do not match");
                binding.signupInputConfirmPassword.requestFocus();
                return;
            }

            binding.signupBtnSignup.setEnabled(false);
            binding.signupBtnSignup.setText("Checking...");

            db.collection("users")
                    .whereEqualTo("name", name)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() &&
                                !task.getResult().isEmpty()) {
                            binding.signupBtnSignup.setEnabled(true);
                            binding.signupBtnSignup.setText(
                                    "Create Account");
                            binding.signupInputName.setError(
                                    "Username already taken");
                            binding.signupInputName.requestFocus();
                        } else {
                            binding.signupBtnSignup.setText(
                                    "Creating account...");
                            createAccount(name, email, phone, password);
                        }
                    });
        });
    }

    private void createAccount(String name, String email,
                               String phone, String password) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser =
                                firebaseAuth.getCurrentUser();
                        String userId = firebaseUser.getUid();
                        String memberSince = String.valueOf(
                                Calendar.getInstance()
                                        .get(Calendar.YEAR));

                        String memberTag = "#RT-" + String.format(
                                Locale.US, "%05d",
                                Math.abs((int)(
                                        System.currentTimeMillis()
                                                % 100000)));

                        Map<String, Object> userData = new HashMap<>();
                        userData.put("userId", userId);
                        userData.put("name", name);
                        userData.put("email", email);
                        userData.put("phone", phone);
                        userData.put("memberSince", memberSince);
                        userData.put("memberTag", memberTag);
                        userData.put("role", "client");

                        db.collection("users")
                                .document(userId)
                                .set(userData)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        sendWelcomeEmail(
                                                email, name, memberTag);
                                        sessionManager.saveSession(
                                                userId, email, name);
                                        Toast.makeText(
                                                SignUpActivity.this,
                                                "Account created! 🎉",
                                                Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(
                                                SignUpActivity.this,
                                                HomeActivity.class));
                                        finish();
                                    } else {
                                        binding.signupBtnSignup
                                                .setEnabled(true);
                                        binding.signupBtnSignup
                                                .setText("Create Account");
                                        Toast.makeText(
                                                SignUpActivity.this,
                                                "Failed to save user data",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        binding.signupBtnSignup.setEnabled(true);
                        binding.signupBtnSignup.setText("Create Account");
                        Toast.makeText(SignUpActivity.this,
                                task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendWelcomeEmail(String email,
                                  String name,
                                  String memberTag) {
        RetrofitClient.getApiService()
                .sendWelcomeEmail(email, name, memberTag)
                .enqueue(new Callback<String>() {
                    @Override
                    public void onResponse(Call<String> call,
                                           Response<String> response) {}
                    @Override
                    public void onFailure(Call<String> call,
                                          Throwable t) {}
                });
    }
}