package lk.jiat.v1.retrade.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import lk.jiat.v1.retrade.databinding.ActivitySplashBinding;
import lk.jiat.v1.retrade.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            FirebaseUser firebaseUser =
                    FirebaseAuth.getInstance().getCurrentUser();

            SessionManager sessionManager =
                    new SessionManager(this);

            if (firebaseUser != null &&
                    sessionManager.isLoggedIn()) {
                startActivity(new Intent(
                        this, HomeActivity.class));
            } else {
                startActivity(new Intent(
                        this, SignInActivity.class));
            }
            finish();
        }, 2000);
    }
}