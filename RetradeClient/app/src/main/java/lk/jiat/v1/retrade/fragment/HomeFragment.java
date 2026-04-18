package lk.jiat.v1.retrade.fragment;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import java.util.Objects;
import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.adapter.AuctionAdapter;
import lk.jiat.v1.retrade.databinding.FragmentHomeBinding;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements SensorEventListener {

    private FragmentHomeBinding binding;
    private AuctionAdapter adapter;
    private final List<Auction> fullList = new ArrayList<>();
    private final List<Auction> auctionList = new ArrayList<>();
    private String activeCategory = "All";

    private SensorManager sensorManager;
    private float acceleration;
    private float currentAcceleration;
    private float lastAcceleration;
    private static final int SHAKE_THRESHOLD = 12;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        Objects.requireNonNull(sensorManager).registerListener(this,
                sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                SensorManager.SENSOR_DELAY_NORMAL);
        acceleration = 10f;
        currentAcceleration = SensorManager.GRAVITY_EARTH;
        lastAcceleration = SensorManager.GRAVITY_EARTH;

        binding.recyclerAuctions.setLayoutManager(
                new LinearLayoutManager(getContext()));
        adapter = new AuctionAdapter(getContext(), auctionList, auction -> {
            ProductDetailFragment fragment = new ProductDetailFragment();
            Bundle bundle = new Bundle();
            bundle.putString("itemId", auction.getItemId());
            fragment.setArguments(bundle);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .addToBackStack(null)
                    .commit();
        });
        binding.recyclerAuctions.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::loadAuctions);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start,
                                      @NonNull CharSequence before, int count) {
                applyFilters(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.chipGroup.setOnCheckedStateChangeListener(
                (group, checkedIds) -> {
                    if (checkedIds.isEmpty()) return;
                    int id = checkedIds.get(0);
                    if (id == R.id.chipAll) activeCategory = "All";
                    else if (id == R.id.chipGPU) activeCategory = "GPU";
                    else if (id == R.id.chipCPU) activeCategory = "CPU";
                    else if (id == R.id.chipRAM) activeCategory = "RAM";
                    else if (id == R.id.chipStorage) activeCategory = "Storage";

                    binding.etSearch.setText("");
                    applyFilters("");
                });

        loadAuctions();
        return binding.getRoot();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        lastAcceleration = currentAcceleration;
        currentAcceleration = (float) Math.sqrt(x * x + y * y + z * z);
        float delta = currentAcceleration - lastAcceleration;
        acceleration = acceleration * 0.9f + delta;
        if (acceleration > SHAKE_THRESHOLD) {
            if (!binding.swipeRefresh.isRefreshing()) {
                Toast.makeText(getContext(), "Refreshing auctions...", Toast.LENGTH_SHORT).show();
                loadAuctions();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public void onResume() {
        super.onResume();
        if (sensorManager != null) {
            sensorManager.registerListener(this,
                    sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                    SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    private void applyFilters(String query) {
        auctionList.clear();
        String lower = query.toLowerCase().trim();

        for (Auction a : fullList) {
            boolean categoryMatch = activeCategory.equals("All") ||
                    (a.getCategory() != null &&
                            a.getCategory().equalsIgnoreCase(activeCategory));

            boolean searchMatch = lower.isEmpty() ||
                    (a.getTitle() != null &&
                            a.getTitle().toLowerCase().contains(lower)) ||
                    (a.getCategory() != null &&
                            a.getCategory().toLowerCase().contains(lower));

            if (categoryMatch && searchMatch) {
                auctionList.add(a);
            }
        }

        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (auctionList.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.recyclerAuctions.setVisibility(View.GONE);
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.recyclerAuctions.setVisibility(View.VISIBLE);
        }
    }

    private void loadAuctions() {
        binding.swipeRefresh.setRefreshing(true);

        RetrofitClient.getApiService().getAllAuctions()
                .enqueue(new Callback<List<Auction>>() {
                    @Override
                    public void onResponse(Call<List<Auction>> call,
                                           Response<List<Auction>> response) {
                        if (binding == null) return;
                        binding.swipeRefresh.setRefreshing(false);

                        if (response.isSuccessful() &&
                                response.body() != null &&
                                !response.body().isEmpty()) {

                            fullList.clear();
                            fullList.addAll(response.body());

                            String currentSearch = binding.etSearch
                                    .getText().toString();
                            applyFilters(currentSearch);

                        } else {
                            fullList.clear();
                            auctionList.clear();
                            adapter.notifyDataSetChanged();
                            updateEmptyState();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Auction>> call,
                                          Throwable t) {
                        if (binding == null) return;
                        binding.swipeRefresh.setRefreshing(false);
                        updateEmptyState();
                        Toast.makeText(getContext(),
                                "Failed to load: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (adapter != null) adapter.cancelAllTimers();
        binding = null;
    }
}