package lk.jiat.v1.retradeadmin.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.List;
import lk.jiat.v1.retradeadmin.adapter.BidAdapter;
import lk.jiat.v1.retradeadmin.databinding.FragmentBidsBinding;
import lk.jiat.v1.retradeadmin.model.Bid;
import lk.jiat.v1.retradeadmin.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BidsFragment extends Fragment {

    private FragmentBidsBinding binding;
    private BidAdapter adapter;
    private List<Bid> bidList = new ArrayList<>();
    private String itemId;
    private String auctionTitle;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBidsBinding.inflate(inflater, container, false);

        itemId = getArguments() != null ? getArguments().getString("itemId") : "";
        auctionTitle = getArguments() != null ? getArguments().getString("title") : "Auction";

        binding.toolbar.setTitle("Bids — " + auctionTitle);
        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        binding.recyclerBids.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BidAdapter(getContext(), bidList);
        binding.recyclerBids.setAdapter(adapter);

        loadBids();

        return binding.getRoot();
    }

    private void loadBids() {
        RetrofitClient.getApiService()
                .getBidsForAuction(itemId)
                .enqueue(new Callback<List<Bid>>() {
                    @Override
                    public void onResponse(Call<List<Bid>> call, Response<List<Bid>> response) {
                        if (binding == null) return;

                        if (response.isSuccessful() && response.body() != null) {
                            bidList.clear();
                            bidList.addAll(response.body());

                            bidList.sort((a, b) -> Double.compare(b.getAmount(), a.getAmount()));

                            adapter.notifyDataSetChanged();

                            if (!bidList.isEmpty()) {
                                Bid winner = bidList.get(0);
                                binding.tvWinner.setText(
                                        "🏆 Winner: " + winner.getUserId() + " — LKR " + winner.getAmount());
                                binding.tvWinner.setVisibility(View.VISIBLE);
                            } else {
                                binding.tvWinner.setVisibility(View.GONE);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Bid>> call, Throwable t) {
                        if (binding == null) return;
                        Toast.makeText(getContext(), "Failed to load bids", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}