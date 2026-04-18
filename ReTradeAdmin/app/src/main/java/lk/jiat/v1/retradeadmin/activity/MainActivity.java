package lk.jiat.v1.retradeadmin.activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import lk.jiat.v1.retradeadmin.R;
import lk.jiat.v1.retradeadmin.databinding.ActivityMainBinding;
import lk.jiat.v1.retradeadmin.fragment.AuctionsFragment;
import lk.jiat.v1.retradeadmin.fragment.DashboardFragment;
import lk.jiat.v1.retradeadmin.fragment.PaymentFragment;
import lk.jiat.v1.retradeadmin.fragment.UsersFragment;
import lk.jiat.v1.retradeadmin.utils.SessionManager;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(
                getLayoutInflater());
        setContentView(binding.getRoot());

        loadFragment(new DashboardFragment());

        binding.bottomNav.setOnItemSelectedListener(
                item -> {
                    int id = item.getItemId();
                    if (id == R.id.nav_dashboard) {
                        loadFragment(new DashboardFragment());
                    } else if (id == R.id.nav_auctions) {
                        loadFragment(new AuctionsFragment());
                    } else if (id == R.id.nav_payments) {
                        loadFragment(new PaymentFragment());
                    } else if (id == R.id.nav_users) {
                        loadFragment(new UsersFragment());
                    }
                    return true;
                });

        binding.toolbar.setOnMenuItemClickListener(
                item -> {
                    if (item.getItemId() ==
                            R.id.action_signout) {
                        FirebaseAuth.getInstance().signOut();
                        new SessionManager(this)
                                .clearSession();
                        startActivity(new Intent(
                                this, LoginActivity.class));
                        finish();
                        return true;
                    }
                    return false;
                });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    public void navigateTo(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }
}