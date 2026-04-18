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
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;
import lk.jiat.v1.retradeadmin.activity.MainActivity;
import lk.jiat.v1.retradeadmin.adapter.AuctionAdapter;
import lk.jiat.v1.retradeadmin.databinding.FragmentAuctionsBinding;
import lk.jiat.v1.retradeadmin.model.Auction;
import lk.jiat.v1.retradeadmin.network.RetrofitClient;
import lk.jiat.v1.retradeadmin.utils.DateUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuctionsFragment extends Fragment {

    private FragmentAuctionsBinding binding;
    private AuctionAdapter adapter;
    private List<Auction> allAuctions = new ArrayList<>();
    private List<Auction> filteredList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentAuctionsBinding.inflate(inflater, container, false);

        binding.recyclerAuctions.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new AuctionAdapter(getContext(), filteredList,
            auction -> {
                if (DateUtils.isAuctionActive(auction.getEndTime())) {
                    AddEditAuctionFragment editFragment = new AddEditAuctionFragment();
                    Bundle bundle = new Bundle();
                    bundle.putString("itemId", auction.getItemId());
                    editFragment.setArguments(bundle);
                    ((MainActivity) requireActivity()).navigateTo(editFragment);
                } else {
                    AuctionDetailsFragment detailsFragment = new AuctionDetailsFragment();
                    Bundle bundle = new Bundle();
                    bundle.putString("itemId", auction.getItemId());
                    bundle.putString("title", auction.getTitle());
                    detailsFragment.setArguments(bundle);
                    ((MainActivity) requireActivity()).navigateTo(detailsFragment);
                }
            },
            auction -> {
                BidsFragment bidsFragment = new BidsFragment();
                Bundle bundle = new Bundle();
                bundle.putString("itemId", auction.getItemId());
                bundle.putString("title", auction.getTitle());
                bidsFragment.setArguments(bundle);
                ((MainActivity) requireActivity()).navigateTo(bidsFragment);
            });

        binding.recyclerAuctions.setAdapter(adapter);

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterAuctions();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        binding.swipeRefresh.setOnRefreshListener(this::loadAuctions);

        binding.fabAddAuction.setOnClickListener(v ->
            ((MainActivity) requireActivity()).navigateTo(new AddEditAuctionFragment()));

        loadAuctions();
        return binding.getRoot();
    }

    private void loadAuctions() {
        binding.swipeRefresh.setRefreshing(true);
        RetrofitClient.getApiService().getAllAuctions().enqueue(new Callback<List<Auction>>() {
            @Override
            public void onResponse(@NonNull Call<List<Auction>> call, @NonNull Response<List<Auction>> response) {
                if (binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    allAuctions.clear();
                    allAuctions.addAll(response.body());
                    filterAuctions();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Auction>> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(getContext(), "Failed to load", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterAuctions() {
        int tabPos = binding.tabLayout.getSelectedTabPosition();
        filteredList.clear();
        
        for (Auction a : allAuctions) {
            boolean active = DateUtils.isAuctionActive(a.getEndTime());
            if (tabPos == 0 && active) {
                filteredList.add(a);
            } else if (tabPos == 1 && !active) {
                filteredList.add(a);
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}