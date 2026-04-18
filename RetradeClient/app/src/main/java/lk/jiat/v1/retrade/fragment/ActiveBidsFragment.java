package lk.jiat.v1.retrade.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.adapter.MyBidAdapter;
import lk.jiat.v1.retrade.databinding.FragmentActiveBidsBinding;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.model.Bid;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActiveBidsFragment extends Fragment {

    private FragmentActiveBidsBinding binding;
    private FirebaseAuth auth;
    private MyBidAdapter adapter;
    private List<Auction> auctionList = new ArrayList<>();
    private Map<String, List<Bid>> bidsMap = new HashMap<>();
    private Map<String, Double> highestBidMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentActiveBidsBinding.inflate(
                inflater, container, false);
        auth = FirebaseAuth.getInstance();

        binding.recyclerActiveBids.setLayoutManager(
                new LinearLayoutManager(getContext()));

        adapter = new MyBidAdapter(getContext(),
                auctionList, bidsMap, highestBidMap, null);

        binding.recyclerActiveBids.setAdapter(adapter);
        loadActiveBids();

        return binding.getRoot();
    }

    private void loadActiveBids() {
        String userId = auth.getCurrentUser().getUid();
        long now = System.currentTimeMillis();

        RetrofitClient.getApiService()
                .getBidsByUser(userId)
                .enqueue(new Callback<List<Bid>>() {
                    @Override
                    public void onResponse(Call<List<Bid>> call,
                                           Response<List<Bid>> response) {
                        if (response.isSuccessful() &&
                                response.body() != null) {
                            List<Bid> allBids = response.body();

                            bidsMap.clear();
                            highestBidMap.clear();
                            List<String> itemIds = new ArrayList<>();

                            for (Bid bid : allBids) {
                                String itemId = bid.getItemId();
                                if (itemId == null) continue;
                                if (!bidsMap.containsKey(itemId)) {
                                    bidsMap.put(itemId,
                                            new ArrayList<>());
                                    itemIds.add(itemId);
                                }
                                bidsMap.get(itemId).add(bid);
                                if (!highestBidMap.containsKey(
                                        itemId) ||
                                        bid.getAmount() >
                                                highestBidMap.get(itemId)) {
                                    highestBidMap.put(itemId,
                                            bid.getAmount());
                                }
                            }

                            loadAuctions(itemIds, now);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Bid>> call,
                                          Throwable t) {
                        if (binding == null) return;
                        Toast.makeText(getContext(),
                                "Failed to load bids",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadAuctions(List<String> itemIds,
                              long now) {
        auctionList.clear();

        if (itemIds.isEmpty()) {
            if (binding == null) return;
            binding.layoutEmptyState.setVisibility(
                    View.VISIBLE);
            binding.recyclerActiveBids.setVisibility(
                    View.GONE);
            return;
        }

        for (String itemId : itemIds) {
            RetrofitClient.getApiService()
                    .getAuctionById(itemId)
                    .enqueue(new Callback<Auction>() {
                        @Override
                        public void onResponse(
                                Call<Auction> call,
                                Response<Auction> response) {
                            if (binding == null) return;
                            if (response.isSuccessful() &&
                                    response.body() != null) {
                                Auction auction =
                                        response.body();
                                if (auction.getEndTime() != null && auction.getEndTime().getTime() > now) {
                                    auctionList.add(auction);
                                    binding.tvActiveBidsCount
                                            .setText("Active Bids: " +
                                                    auctionList.size());

                                    if (auctionList.isEmpty()) {
                                        binding.layoutEmptyState
                                                .setVisibility(
                                                        View.VISIBLE);
                                        binding.recyclerActiveBids
                                                .setVisibility(
                                                        View.GONE);
                                    } else {
                                        binding.layoutEmptyState
                                                .setVisibility(
                                                        View.GONE);
                                        binding.recyclerActiveBids
                                                .setVisibility(
                                                        View.VISIBLE);
                                    }
                                    adapter.updateData(
                                            auctionList,
                                            bidsMap,
                                            highestBidMap);
                                }
                            }
                        }

                        @Override
                        public void onFailure(
                                Call<Auction> call,
                                Throwable t) {
                            if (binding == null) return;
                            Toast.makeText(getContext(),
                                    "Failed to load auction",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}