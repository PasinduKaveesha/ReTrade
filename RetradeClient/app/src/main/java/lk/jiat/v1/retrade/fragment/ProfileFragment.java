package lk.jiat.v1.retrade.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.activity.HomeActivity;
import lk.jiat.v1.retrade.activity.SignInActivity;
import lk.jiat.v1.retrade.databinding.FragmentProfileBinding;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.model.Bid;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import lk.jiat.v1.retrade.utils.SessionManager;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private SessionManager sessionManager;

    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private static final String CLOUD_NAME = "ds7gpc0cj";
    private static final String UPLOAD_PRESET = "retrade_profile";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentProfileBinding.inflate(inflater, container, false);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sessionManager = new SessionManager(requireContext());

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            uploadToCloudinary(imageUri);
                        }
                    }
                });

        loadUserData();
        setupClickListeners();

        return binding.getRoot();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void uploadToCloudinary(Uri imageUri) {
        if (binding == null) return;

        binding.progressAvatar.setVisibility(View.VISIBLE);
        binding.btnEditAvatar.setVisibility(View.GONE);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
                ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
                int bufferSize = 1024;
                byte[] buffer = new byte[bufferSize];

                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    byteBuffer.write(buffer, 0, len);
                }
                byte[] imageBytes = byteBuffer.toByteArray();
                inputStream.close();

                String mimeType = requireContext().getContentResolver().getType(imageUri);
                if (mimeType == null) mimeType = "image/jpeg";

                OkHttpClient client = new OkHttpClient();
                RequestBody fileBody = RequestBody.create(imageBytes, MediaType.parse(mimeType));

                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("file", "profile.jpg", fileBody)
                        .addFormDataPart("upload_preset", UPLOAD_PRESET)
                        .build();

                Request request = new Request.Builder()
                        .url("https://api.cloudinary.com/v1_1/" + CLOUD_NAME + "/image/upload")
                        .post(requestBody)
                        .build();

                okhttp3.Response response = client.newCall(request).execute();
                String responseBody = response.body().string();

                if (response.isSuccessful()) {
                    JSONObject json = new JSONObject(responseBody);
                    String imageUrl = json.getString("secure_url");
                    handler.post(() -> saveImageUrlToFirestore(imageUrl));
                } else {
                    handler.post(() -> resetUploadUI("Upload failed"));
                }

            } catch (Exception e) {
                handler.post(() -> resetUploadUI("Error: " + e.getMessage()));
            }
        });
    }

    private void resetUploadUI(String message) {
        if (binding == null) return;
        binding.progressAvatar.setVisibility(View.GONE);
        binding.btnEditAvatar.setVisibility(View.VISIBLE);
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void saveImageUrlToFirestore(String imageUrl) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) return;

        db.collection("users")
                .document(firebaseUser.getUid())
                .update("profileImage", imageUrl)
                .addOnCompleteListener(task -> {
                    if (binding == null) return;
                    binding.progressAvatar.setVisibility(View.GONE);
                    binding.btnEditAvatar.setVisibility(View.VISIBLE);

                    if (task.isSuccessful()) {
                        loadProfileImage(imageUrl);
                        Toast.makeText(getContext(), "Profile photo updated!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadProfileImage(String imageUrl) {
        if (binding == null || imageUrl == null || imageUrl.isEmpty()) return;

        binding.imgAvatar.setVisibility(View.VISIBLE);
        binding.layoutAvatarInitials.setVisibility(View.GONE);

        Glide.with(this)
                .load(imageUrl)
                .transform(new CircleCrop())
                .placeholder(R.drawable.bg_avatar_circle)
                .into(binding.imgAvatar);
    }

    private void loadUserData() {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) return;

        binding.tvUserEmail.setText(firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "");

        db.collection("users")
                .document(firebaseUser.getUid())
                .get()
                .addOnCompleteListener(task -> {
                    if (binding == null) return;
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        String name = task.getResult().getString("name");
                        String memberTag = task.getResult().getString("memberTag");
                        String memberSince = task.getResult().getString("memberSince");
                        String profileImage = task.getResult().getString("profileImage");

                        binding.tvUserName.setText(name != null ? name : "User");
                        binding.tvMemberTag.setText(memberTag != null ? memberTag : "#RT-00000");
                        binding.tvMemberSince.setText("★ Since " + memberSince);

                        if (profileImage != null && !profileImage.isEmpty()) {
                            loadProfileImage(profileImage);
                        } else {
                            binding.tvAvatarInitials.setText(getInitials(name).toUpperCase());
                        }
                    }
                });

        loadBidStats(firebaseUser.getUid());
    }

    private void loadBidStats(String uid) {
        long now = System.currentTimeMillis();
        RetrofitClient.getApiService()
                .getBidsByUser(uid)
                .enqueue(new Callback<List<Bid>>() {
                    @Override
                    public void onResponse(Call<List<Bid>> call, Response<List<Bid>> response) {
                        if (binding == null || !response.isSuccessful() || response.body() == null) return;

                        List<Bid> allBids = response.body();
                        java.util.Set<String> itemIds = new java.util.HashSet<>();
                        for (Bid bid : allBids) if (bid.getItemId() != null) itemIds.add(bid.getItemId());

                        if (itemIds.isEmpty()) {
                            binding.tvActiveBids.setText("0");
                            binding.tvWonAuctions.setText("0");
                            return;
                        }

                        final int[] activeCount = {0}, wonCount = {0}, checked = {0};
                        int total = itemIds.size();

                        for (String itemId : itemIds) {
                            RetrofitClient.getApiService().getAuctionById(itemId).enqueue(new Callback<Auction>() {
                                @Override
                                public void onResponse(Call<Auction> call, Response<Auction> resp) {
                                    if (binding == null) return;
                                    checked[0]++;
                                    if (resp.isSuccessful() && resp.body() != null) {
                                        Auction a = resp.body();
                                        if (a.getEndTime() != null && a.getEndTime().getTime() > now) {
                                            activeCount[0]++;
                                        } else {
                                            wonCount[0]++;
                                        }
                                    }
                                    if (checked[0] == total) {
                                        binding.tvActiveBids.setText(String.valueOf(activeCount[0]));
                                        binding.tvWonAuctions.setText(String.valueOf(wonCount[0]));
                                    }
                                }
                                @Override public void onFailure(Call<Auction> call, Throwable t) { checked[0]++; }
                            });
                        }
                    }
                    @Override public void onFailure(Call<List<Bid>> call, Throwable t) { }
                });
    }

    private void setupClickListeners() {
        binding.switchDarkMode.setChecked(sessionManager.isDarkMode());
        binding.switchDarkMode.setOnCheckedChangeListener((btn, isChecked) -> {
            sessionManager.saveTheme(isChecked);
            AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
            Intent intent = new Intent(requireContext(), HomeActivity.class);
            intent.putExtra(HomeActivity.EXTRA_START_TAB, R.id.nav_profile);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });

        binding.layoutChangePhoto.setOnClickListener(v -> openImagePicker());
        binding.btnEditAvatar.setOnClickListener(v -> openImagePicker());

        binding.layoutWatchlist.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new WatchlistFragment())
                    .addToBackStack(null)
                    .commit();
        });

        binding.layoutChangeUsername.setOnClickListener(v -> showChangeUsernameDialog());
        binding.layoutChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        binding.btnSignOut.setOnClickListener(v -> {
            auth.signOut();
            sessionManager.clearSession();
            startActivity(new Intent(getContext(), SignInActivity.class));
            requireActivity().finish();
        });
    }

    private void showChangeUsernameDialog() {  }
    private void showChangePasswordDialog() {  }
    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split(" ");
        if (parts.length >= 2) return (String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0))).toUpperCase();
        return String.valueOf(parts[0].charAt(0)).toUpperCase();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}