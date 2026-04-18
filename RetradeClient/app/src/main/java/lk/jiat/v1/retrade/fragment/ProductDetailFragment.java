package lk.jiat.v1.retrade.fragment;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.databinding.FragmentProductDetailBinding;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.model.Watchlist;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import lk.jiat.v1.retrade.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailFragment extends Fragment {

    private FragmentProductDetailBinding binding;
    private Auction currentAuction;
    private CountDownTimer countDownTimer;
    private SessionManager sessionManager;
    private boolean isWatched = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentProductDetailBinding.inflate(
                inflater, container, false);

        sessionManager = new SessionManager(requireContext());

        String itemId = getArguments().getString("itemId");

        binding.detailToolbar.setNavigationOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        loadItemDetails(itemId);
        checkWatchlistStatus(itemId);

        binding.btnWatch.setOnClickListener(v ->
                toggleWatchlist(sessionManager.getUserId(), itemId));

        return binding.getRoot();
    }

    private void loadItemDetails(String itemId) {
        if (itemId == null) {
            Toast.makeText(getContext(),
                    "Item ID is null!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitClient.getApiService().getAuctionById(itemId)
                .enqueue(new Callback<Auction>() {
                    @Override
                    public void onResponse(Call<Auction> call,
                                           Response<Auction> response) {
                        if (response.isSuccessful() &&
                                response.body() != null) {
                            currentAuction = response.body();
                            populateUI();
                        } else {
                            Toast.makeText(getContext(),
                                    "Auction not found",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Auction> call, Throwable t) {
                        Toast.makeText(getContext(),
                                "Failed to load: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkWatchlistStatus(String itemId) {
        String userId = sessionManager.getUserId();
        if (userId == null || itemId == null) return;

        RetrofitClient.getApiService().checkWatchlist(userId, itemId)
                .enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(Call<Boolean> call,
                                           Response<Boolean> response) {
                        if (binding == null) return;
                        boolean watched = response.isSuccessful() &&
                                Boolean.TRUE.equals(response.body());
                        updateHeartButton(watched);
                    }

                    @Override
                    public void onFailure(Call<Boolean> call, Throwable t) {
                    }
                });
    }

    private void updateHeartButton(boolean watched) {
        isWatched = watched;
        binding.btnWatch.setIconResource(watched ?
                R.drawable.ic_favorite_filled :
                R.drawable.ic_favorite_border);
        binding.btnWatch.setText(watched ? "Saved" : "Save");
    }

    private void toggleWatchlist(String userId, String itemId) {
        if (userId == null || itemId == null) return;

        if (isWatched) {
            RetrofitClient.getApiService()
                    .removeFromWatchlist(userId, itemId)
                    .enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call,
                                               Response<Void> response) {
                            if (binding == null) return;
                            updateHeartButton(false);
                            Toast.makeText(getContext(),
                                    "Removed from watchlist",
                                    Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(getContext(),
                                    "Failed to remove",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            Watchlist entry = new Watchlist(userId, itemId);
            RetrofitClient.getApiService()
                    .addToWatchlist(entry)
                    .enqueue(new Callback<Watchlist>() {
                        @Override
                        public void onResponse(Call<Watchlist> call,
                                               Response<Watchlist> response) {
                            if (binding == null) return;
                            updateHeartButton(true);
                            Toast.makeText(getContext(),
                                    "Added to watchlist ♥",
                                    Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(Call<Watchlist> call,
                                              Throwable t) {
                            Toast.makeText(getContext(),
                                    "Failed to save",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void populateUI() {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);

        binding.detailTvTitle.setText(currentAuction.getTitle());
        binding.detailTvCategory.setText(currentAuction.getCategory());
        binding.detailTvCurrentBid.setText(
                "LKR " + formatter.format(currentAuction.getCurrentBid()));
        binding.detailTvBidsCount.setText(
                currentAuction.getBidsCount() + " bids");
        binding.detailTvTemp.setText(
                currentAuction.getOperatingTemp() != null ?
                        currentAuction.getOperatingTemp() : "N/A");
        binding.detailTvClock.setText(
                currentAuction.getClockSpeed() != null ?
                        currentAuction.getClockSpeed() : "N/A");
        binding.detailTvBenchmark.setText(
                currentAuction.getBenchmarkScore() != null ?
                        currentAuction.getBenchmarkScore() : "N/A");
        binding.detailTvCondition.setText(
                currentAuction.getCondition() != null ?
                        currentAuction.getCondition() : "N/A");
        binding.detailTvSerial.setText(
                currentAuction.getSerialNumber() != null ?
                        currentAuction.getSerialNumber() : "N/A");

        Glide.with(this)
                .load(currentAuction.getImageUrl())
                .placeholder(R.color.md_theme_surfaceVariant)
                .centerCrop()
                .into(binding.detailImgHardware);

        if (currentAuction.getEndTime() != null) {
            long timeLeft = currentAuction.getEndTime().getTime() -
                    System.currentTimeMillis();
            if (timeLeft > 0) {
                countDownTimer = new CountDownTimer(timeLeft, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        long days = TimeUnit.MILLISECONDS.toDays(millisUntilFinished);
                        long hours = TimeUnit.MILLISECONDS.toHours(millisUntilFinished) % 24;
                        long minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60;
                        long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60;

                        String timeLeftStr = "";
                        if (days > 0) {
                            timeLeftStr = String.format("%dd %02dh %02dm %02ds", days, hours, minutes, seconds);
                        } else {
                            timeLeftStr = String.format("%02dh %02dm %02ds", hours, minutes, seconds);
                        }
                        binding.detailTvTimer.setText(timeLeftStr);
                    }
                    @Override
                    public void onFinish() {
                        binding.detailTvTimer.setText("Ended");
                        binding.detailBtnPlaceBid.setEnabled(false);
                        binding.detailBtnPlaceBid.setText("Auction Ended");
                    }
                }.start();
            } else {
                binding.detailTvTimer.setText("Ended");
                binding.detailBtnPlaceBid.setEnabled(false);
                binding.detailBtnPlaceBid.setText("Auction Ended");
            }
        } else {
            binding.detailTvTimer.setText("No End Time");
        }

        binding.detailBtnPlaceBid.setOnClickListener(v -> {
            BiddingFragment biddingFragment = new BiddingFragment();
            Bundle bundle = new Bundle();
            bundle.putString("itemId", currentAuction.getItemId());
            bundle.putDouble("currentBid", currentAuction.getCurrentBid());
            bundle.putString("title", currentAuction.getTitle());
            biddingFragment.setArguments(bundle);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, biddingFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) countDownTimer.cancel();
        binding = null;
    }
}