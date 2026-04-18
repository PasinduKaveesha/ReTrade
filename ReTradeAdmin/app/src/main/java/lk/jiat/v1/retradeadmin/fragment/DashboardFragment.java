package lk.jiat.v1.retradeadmin.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import lk.jiat.v1.retradeadmin.R;
import lk.jiat.v1.retradeadmin.adapter.PaymentAdapter;
import lk.jiat.v1.retradeadmin.databinding.FragmentDashboardBinding;
import lk.jiat.v1.retradeadmin.model.Payment;
import lk.jiat.v1.retradeadmin.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private PaymentAdapter winnersAdapter;
    private final List<Payment> recentWinners = new ArrayList<>();
    private final String[] monthLabels = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentDashboardBinding.inflate(
                inflater, container, false);

        setupBarChart();
        setupWinnersList();
        loadStats();
        loadRecentWinners();

        binding.swipeRefresh.setOnRefreshListener(() -> {
            loadStats();
            loadRecentWinners();
        });

        binding.tvViewAllWinners.setOnClickListener(v -> {
            if (getActivity() != null) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new PaymentFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });

        return binding.getRoot();
    }

    private void setupBarChart() {
        binding.barChart.setDrawBarShadow(false);
        binding.barChart.setDrawValueAboveBar(true);
        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.setMaxVisibleValueCount(60);
        binding.barChart.setPinchZoom(false);
        binding.barChart.setDrawGridBackground(false);

        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(12);

        binding.barChart.getAxisLeft().setDrawGridLines(false);
        binding.barChart.getAxisRight().setEnabled(false);
        binding.barChart.getLegend().setEnabled(false);
    }

    private void setupWinnersList() {
        binding.recyclerRecentWinners.setLayoutManager(new LinearLayoutManager(getContext()));
        winnersAdapter = new PaymentAdapter(getContext(), recentWinners, this::markAsPaid);
        binding.recyclerRecentWinners.setAdapter(winnersAdapter);
    }

    private void loadStats() {
        binding.swipeRefresh.setRefreshing(true);

        RetrofitClient.getApiService().getStats()
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<Map<String, Object>> call,
                            @NonNull Response<Map<String, Object>> response) {
                        if (binding == null) return;
                        binding.swipeRefresh.setRefreshing(false);
                        if (response.isSuccessful() && response.body() != null) {
                            updateUI(response.body());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                        if (binding == null) return;
                        binding.swipeRefresh.setRefreshing(false);
                    }
                });
    }

    private void loadRecentWinners() {
        RetrofitClient.getApiService().getAllPayments().enqueue(new Callback<List<Payment>>() {
            @Override
            public void onResponse(@NonNull Call<List<Payment>> call, @NonNull Response<List<Payment>> response) {
                if (binding == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    List<Payment> allPayments = response.body();
                    
                    updateChart(allPayments);

                    recentWinners.clear();
                    int count = 0;
                    for (Payment p : allPayments) {
                        if ("win".equalsIgnoreCase(p.getType())) {
                            recentWinners.add(p);
                            count++;
                        }
                        if (count == 5) break;
                    }
                    winnersAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Payment>> call, @NonNull Throwable t) {
            }
        });
    }

    private void markAsPaid(Payment payment) {
        RetrofitClient.getApiService().markPaymentPaid(payment.getId()).enqueue(new Callback<Payment>() {
            @Override
            public void onResponse(@NonNull Call<Payment> call, @NonNull Response<Payment> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Payment updated", Toast.LENGTH_SHORT).show();
                    loadRecentWinners();
                    loadStats();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Payment> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Update failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(Map<String, Object> stats) {
        if (stats.get("totalAuctions") != null) {
            binding.tvTotalAuctions.setText(String.valueOf(((Double) stats.get("totalAuctions")).intValue()));
        }
        if (stats.get("activeAuctions") != null) {
            binding.tvActiveAuctions.setText(String.valueOf(((Double) stats.get("activeAuctions")).intValue()));
        }
        if (stats.get("totalBids") != null) {
            binding.tvTotalBids.setText(String.valueOf(((Double) stats.get("totalBids")).intValue()));
        }
        if (stats.get("totalRevenue") != null) {
            double revenue = (Double) stats.get("totalRevenue");
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
            binding.tvTotalRevenue.setText("LKR " + formatter.format(revenue));
        }
    }

    private void updateChart(List<Payment> payments) {
        TreeMap<Integer, Double> monthlyIncome = new TreeMap<>();
        for (int i = 0; i < 12; i++) {
            monthlyIncome.put(i, 0.0);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Calendar cal = Calendar.getInstance();

        for (Payment p : payments) {
            if (!"paid".equalsIgnoreCase(p.getStatus()) && !"cash_paid".equalsIgnoreCase(p.getStatus())) {
                continue;
            }

            try {
                String timestamp = p.getTimestamp();
                if (timestamp != null && !timestamp.isEmpty()) {
                    Date date = sdf.parse(timestamp.split(" ")[0]);
                    if (date != null) {
                        cal.setTime(date);
                        int month = cal.get(Calendar.MONTH);
                        if (monthlyIncome.containsKey(month)) {
                            double amount = p.getAmount() != null ? p.getAmount() : 0.0;
                            monthlyIncome.put(month, monthlyIncome.get(month) + amount);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        
        for (Map.Entry<Integer, Double> entry : monthlyIncome.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue().floatValue()));
            labels.add(monthLabels[entry.getKey()]);
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Monthly Income");
        dataSet.setColor(Color.parseColor("#6200EE"));
        dataSet.setValueTextSize(9f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value == 0) return "";
                return String.valueOf((int) value);
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.7f);

        binding.barChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int i = (int) value;
                if (i >= 0 && i < labels.size()) {
                    return labels.get(i);
                }
                return "";
            }
        });

        binding.barChart.setData(barData);
        binding.barChart.invalidate();
        binding.barChart.animateY(1000);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}