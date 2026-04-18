package lk.jiat.v1.retrade.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;
import lk.jiat.v1.retrade.databinding.ActivityPhoneAuthBinding;
import lk.jiat.v1.retrade.model.User;

public class PhoneAuthActivity extends AppCompatActivity {

    private ActivityPhoneAuthBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;
    private String verificationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityPhoneAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        binding.phoneBtnBack.setOnClickListener(view -> finish());

        binding.phoneBtnSendOtp.setOnClickListener(view -> {

            String phone = binding.phoneInputPhone.getText().toString().trim();

            if (phone.isEmpty()) {
                binding.phoneInputPhone.setError("Phone number is required");
                binding.phoneInputPhone.requestFocus();
                return;
            }
            if (!phone.startsWith("+")) {
                binding.phoneInputPhone.setError("Include country code e.g. +94771234567");
                binding.phoneInputPhone.requestFocus();
                return;
            }

            binding.phoneBtnSendOtp.setEnabled(false);
            binding.phoneBtnSendOtp.setText("Sending...");

            sendOtp(phone);
        });

        binding.phoneBtnVerifyOtp.setOnClickListener(view -> {

            String otp = binding.phoneInputOtp.getText().toString().trim();

            if (otp.isEmpty()) {
                binding.phoneInputOtp.setError("Enter the OTP");
                binding.phoneInputOtp.requestFocus();
                return;
            }
            if (otp.length() < 6) {
                binding.phoneInputOtp.setError("OTP must be 6 digits");
                binding.phoneInputOtp.requestFocus();
                return;
            }

            binding.phoneBtnVerifyOtp.setEnabled(false);
            binding.phoneBtnVerifyOtp.setText("Verifying...");

            PhoneAuthCredential credential =
                    PhoneAuthProvider.getCredential(verificationId, otp);
            signInWithCredential(credential);
        });

        binding.phoneTvResend.setOnClickListener(view -> {
            String phone = binding.phoneInputPhone.getText().toString().trim();
            sendOtp(phone);
        });
    }

    private void sendOtp(String phone) {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                    @Override
                    public void onVerificationCompleted(
                            @NonNull PhoneAuthCredential credential) {
                        signInWithCredential(credential);
                    }

                    @Override
                    public void onVerificationFailed(
                            @NonNull FirebaseException e) {
                        binding.phoneBtnSendOtp.setEnabled(true);
                        binding.phoneBtnSendOtp.setText("Send OTP");
                        Toast.makeText(PhoneAuthActivity.this,
                                e.getMessage(), Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onCodeSent(@NonNull String vId,
                                           @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        verificationId = vId;

                        binding.phoneBtnSendOtp.setEnabled(true);
                        binding.phoneBtnSendOtp.setText("Send OTP");
                        binding.phoneTvSubtitle.setText(
                                "OTP sent! Check your messages.");
                        binding.phoneLayoutOtp.setVisibility(View.VISIBLE);
                        binding.phoneBtnVerifyOtp.setVisibility(View.VISIBLE);
                        binding.phoneTvResend.setVisibility(View.VISIBLE);

                        Toast.makeText(PhoneAuthActivity.this,
                                "OTP sent!", Toast.LENGTH_SHORT).show();
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                        String userId = firebaseUser.getUid();
                        String phone = binding.phoneInputPhone.getText().toString().trim();
                        String memberSince = String.valueOf(
                                Calendar.getInstance().get(Calendar.YEAR));

                        db.collection("users").document(userId).get()
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful() &&
                                            !dbTask.getResult().exists()) {
                                        User user = new User(userId, "User",
                                                "", phone, memberSince,0,0);
                                        db.collection("users")
                                                .document(userId).set(user);
                                    }
                                    startActivity(new Intent(
                                            PhoneAuthActivity.this, HomeActivity.class));
                                    finish();
                                });
                    } else {
                        binding.phoneBtnVerifyOtp.setEnabled(true);
                        binding.phoneBtnVerifyOtp.setText("Verify OTP");
                        Toast.makeText(PhoneAuthActivity.this,
                                "Verification failed",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}