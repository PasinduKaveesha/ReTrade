package lk.jiat.v1.retrade.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.databinding.ActivityHomeBinding;
import lk.jiat.v1.retrade.fragment.HomeFragment;
import lk.jiat.v1.retrade.fragment.MyBidsFragment;
import lk.jiat.v1.retrade.fragment.ProfileFragment;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    public static final String EXTRA_START_TAB = "startTab";

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    subscribeToAuctionTopic();
                } else {
                    Toast.makeText(this, "Notifications disabled. You won't get auction alerts.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        askNotificationPermission();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            subscribeToAuctionTopic();
        }

        saveFCMTokenToFirestore();

        int startTab = getIntent().getIntExtra(EXTRA_START_TAB, R.id.nav_home);

        if (startTab == R.id.nav_profile) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
            loadFragment(new ProfileFragment());
        } else {
            loadFragment(new HomeFragment());
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
            } else if (id == R.id.nav_my_bids) {
                loadFragment(new MyBidsFragment());
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
            }
            return true;
        });
    }

    private void saveFCMTokenToFirestore() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        String token = task.getResult();
                        String userId = FirebaseAuth.getInstance().getCurrentUser() != null ?
                                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

                        if (userId != null) {
                            FirebaseFirestore.getInstance()
                                    .collection("users")
                                    .document(userId)
                                    .update("fcmToken", token)
                                    .addOnFailureListener(e -> {
                                    });
                        }
                    }
                });
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void subscribeToAuctionTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic("new_auction")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                    }
                });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}