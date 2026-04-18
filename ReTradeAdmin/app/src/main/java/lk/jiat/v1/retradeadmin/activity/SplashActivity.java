package lk.jiat.v1.retradeadmin.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import lk.jiat.v1.retradeadmin.R;
import lk.jiat.v1.retradeadmin.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper())
                .postDelayed(() -> {
                    FirebaseUser user =
                            FirebaseAuth.getInstance()
                                    .getCurrentUser();
                    SessionManager session =
                            new SessionManager(this);

                    if (user != null && session.isLoggedIn()) {
                        startActivity(new Intent(
                                this, MainActivity.class));
                    } else {
                        startActivity(new Intent(
                                this, LoginActivity.class));
                    }
                    finish();
                }, 2000);
    }
}