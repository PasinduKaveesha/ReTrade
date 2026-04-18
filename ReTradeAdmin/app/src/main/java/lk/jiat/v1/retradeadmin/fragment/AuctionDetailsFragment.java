package lk.jiat.v1.retradeadmin.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lk.jiat.v1.retradeadmin.databinding.FragmentAuctionDetailsBinding;
import lk.jiat.v1.retradeadmin.model.Bid;
import lk.jiat.v1.retradeadmin.model.Payment;
import lk.jiat.v1.retradeadmin.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuctionDetailsFragment extends Fragment {

    private FragmentAuctionDetailsBinding binding;
    private String itemId;
    private String itemTitle;
    private Bid winningBid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuctionDetailsBinding.inflate(inflater, container, false);

        if (getArguments() != null) {
            itemId = getArguments().getString("itemId");
            itemTitle = getArguments().getString("title");
            binding.tvItemTitle.setText(itemTitle);
        }

        binding.toolbar.setNavigationOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());

        fetchAuctionResults();

        return binding.getRoot();
    }

    private void fetchAuctionResults() {
        RetrofitClient.getApiService().getBidsForAuction(itemId).enqueue(new Callback<List<Bid>>() {
            @Override
            public void onResponse(@NonNull Call<List<Bid>> call, @NonNull Response<List<Bid>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    List<Bid> bids = response.body();
                    winningBid = Collections.max(bids, Comparator.comparing(Bid::getAmount));
                    
                    binding.tvWinnerName.setText("Winner ID: " + winningBid.getUserId());
                    binding.tvWinningBid.setText("Winning Bid: LKR " + 
                            NumberFormat.getNumberInstance(Locale.US).format(winningBid.getAmount()));
                    
                    checkPaymentStatus();
                } else {
                    binding.tvWinnerName.setText("No bids for this auction");
                    binding.tvWinningBid.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Bid>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Error fetching bids", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkPaymentStatus() {
        RetrofitClient.getApiService().getAllPayments().enqueue(new Callback<List<Payment>>() {
            @Override
            public void onResponse(@NonNull Call<List<Payment>> call, @NonNull Response<List<Payment>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    boolean paid = false;
                    for (Payment p : response.body()) {
                        if (itemId.equals(p.getItemId())) {
                            String status = p.getStatus() != null ? p.getStatus().toLowerCase() : "";
                            if (status.contains("completed") || status.contains("paid") || status.contains("success")) {
                                paid = true;
                                break;
                            }
                        }
                    }
                    
                    if (binding == null) return;
                    binding.tvPaymentStatus.setText(paid ? "Payment: RECEIVED" : "Payment: PENDING");
                    binding.tvPaymentStatus.setTextColor(paid ? 0xFF4CAF50 : 0xFFE53935);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Payment>> call, @NonNull Throwable t) {}
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}