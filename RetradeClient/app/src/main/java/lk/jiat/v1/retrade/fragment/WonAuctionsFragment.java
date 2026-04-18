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
import lk.jiat.v1.retrade.databinding.FragmentWonAuctionsBinding;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.model.Bid;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WonAuctionsFragment extends Fragment {

    private FragmentWonAuctionsBinding binding;
    private FirebaseAuth auth;
    private MyBidAdapter adapter;
    private List<Auction> wonList = new ArrayList<>();
    private Map<String, List<Bid>> bidsMap = new HashMap<>();
    private Map<String, Double> highestBidMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentWonAuctionsBinding.inflate(
                inflater, container, false);
        auth = FirebaseAuth.getInstance();

        binding.recyclerWonAuctions.setLayoutManager(
                new LinearLayoutManager(getContext()));

        adapter = new MyBidAdapter(getContext(),
                wonList, bidsMap, highestBidMap,
                (auction, isWinning, myHighestBid) -> {
                    PickupFragment pickupFragment =
                            new PickupFragment();
                    Bundle bundle = new Bundle();
                    bundle.putString("itemId",
                            auction.getItemId());
                    bundle.putString("itemTitle",
                            auction.getTitle());
                    bundle.putString("itemCategory",
                            auction.getCategory());
                    bundle.putString("itemImage",
                            auction.getImageUrl());
                    bundle.putString("itemCondition",
                            auction.getCondition());
                    bundle.putString("itemSerial",
                            auction.getSerialNumber());
                    bundle.putDouble("winningBid",
                            myHighestBid);
                    pickupFragment.setArguments(bundle);
                    requireActivity()
                            .getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer,
                                    pickupFragment)
                            .addToBackStack(null)
                            .commit();
                });

        binding.recyclerWonAuctions.setAdapter(adapter);
        loadWonAuctions();

        return binding.getRoot();
    }

    private void loadWonAuctions() {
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

                            loadEndedAuctions(itemIds, now);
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

    private void loadEndedAuctions(List<String> itemIds,
                                   long now) {
        wonList.clear();

        if (itemIds.isEmpty()) {
            if (binding == null) return;
            binding.layoutEmptyWon.setVisibility(View.VISIBLE);
            binding.recyclerWonAuctions.setVisibility(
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
                                Double myHighest =
                                        highestBidMap.get(
                                                auction.getItemId());
                                if (auction.getEndTime() != null && auction.getEndTime().getTime() <= now
                                        && myHighest != null
                                        && auction.getCurrentBid() != null
                                        && myHighest >=
                                        auction.getCurrentBid()) {
                                    wonList.add(auction);

                                    binding.tvWonCount.setText(
                                            "Won Auctions: " +
                                                    wonList.size());

                                    if (wonList.isEmpty()) {
                                        binding.layoutEmptyWon
                                                .setVisibility(
                                                        View.VISIBLE);
                                        binding.recyclerWonAuctions
                                                .setVisibility(
                                                        View.GONE);
                                    } else {
                                        binding.layoutEmptyWon
                                                .setVisibility(
                                                        View.GONE);
                                        binding.recyclerWonAuctions
                                                .setVisibility(
                                                        View.VISIBLE);
                                    }
                                    adapter.updateData(
                                            wonList,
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