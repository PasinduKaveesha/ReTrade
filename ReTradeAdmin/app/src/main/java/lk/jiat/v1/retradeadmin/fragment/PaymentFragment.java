package lk.jiat.v1.retradeadmin.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lk.jiat.v1.retradeadmin.adapter.PaymentAdapter;
import lk.jiat.v1.retradeadmin.databinding.FragmentPaymentsBinding;
import lk.jiat.v1.retradeadmin.model.Payment;
import lk.jiat.v1.retradeadmin.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentFragment extends Fragment {

    private FragmentPaymentsBinding binding;
    private PaymentAdapter adapter;
    private List<Payment> allPayments = new ArrayList<>();
    private List<Payment> filteredPayments = new ArrayList<>();
    private String currentSearch = "";
    private int currentTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentPaymentsBinding.inflate(inflater, container, false);

        binding.recyclerPayments.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PaymentAdapter(getContext(), filteredPayments, this::markAsPaid);
        binding.recyclerPayments.setAdapter(adapter);

        setupTabs();
        setupSearch();

        binding.swipeRefresh.setOnRefreshListener(this::loadPayments);
        loadPayments();

        return binding.getRoot();
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                applyFilters();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupSearch() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentSearch = newText.toLowerCase();
                applyFilters();
                return true;
            }
        });
    }

    private void applyFilters() {
        String targetType = (currentTab == 0) ? "commitment" : "win";
        
        List<Payment> result = allPayments.stream()
                .filter(p -> targetType.equalsIgnoreCase(p.getType()))
                .filter(p -> p.getOrderId() != null && p.getOrderId().toLowerCase().contains(currentSearch))
                .collect(Collectors.toList());

        filteredPayments.clear();
        filteredPayments.addAll(result);
        adapter.notifyDataSetChanged();
    }

    private void loadPayments() {
        binding.swipeRefresh.setRefreshing(true);
        RetrofitClient.getApiService().getAllPayments().enqueue(new Callback<List<Payment>>() {
            @Override
            public void onResponse(Call<List<Payment>> call, Response<List<Payment>> response) {
                if (binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    allPayments.clear();
                    allPayments.addAll(response.body());
                    applyFilters();
                }
            }

            @Override
            public void onFailure(Call<List<Payment>> call, Throwable t) {
                if (binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(getContext(), "Failed to load payments", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void markAsPaid(Payment payment) {
        RetrofitClient.getApiService().markPaymentPaid(payment.getId()).enqueue(new Callback<Payment>() {
            @Override
            public void onResponse(Call<Payment> call, Response<Payment> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Marked as paid", Toast.LENGTH_SHORT).show();
                    loadPayments();
                }
            }
            @Override
            public void onFailure(Call<Payment> call, Throwable t) {
                Toast.makeText(getContext(), "Failed to update", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}