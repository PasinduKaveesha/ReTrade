package lk.jiat.v1.retradeadmin.fragment;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import lk.jiat.v1.retradeadmin.databinding.FragmentAddEditAuctionBinding;
import lk.jiat.v1.retradeadmin.model.Auction;
import lk.jiat.v1.retradeadmin.network.RetrofitClient;
import lk.jiat.v1.retradeadmin.utils.SessionManager;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditAuctionFragment extends Fragment {

    private FragmentAddEditAuctionBinding binding;
    private String itemId;
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat sdf = new SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss", Locale.US);
    private SessionManager sessionManager;

    public AddEditAuctionFragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            itemId = getArguments().getString("itemId");
        }
        sessionManager = new SessionManager(requireContext());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentAddEditAuctionBinding.inflate(inflater, container, false);

        setupDropdowns();
        setupDateTimePickers();

        binding.toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                requireActivity().getOnBackPressedDispatcher().onBackPressed();
            }
        });

        if (itemId != null) {
            binding.toolbar.setTitle("Edit Auction");
            binding.btnDelete.setVisibility(View.VISIBLE);
            fetchAuctionDetails();
        } else {
            binding.toolbar.setTitle("Add Auction");
            binding.btnDelete.setVisibility(View.GONE);
        }

        binding.btnSave.setOnClickListener(v -> saveAuction());
        binding.btnDelete.setOnClickListener(v -> confirmDelete());

        return binding.getRoot();
    }

    private void setupDropdowns() {
        String[] categories = {"GPU", "CPU", "RAM", "Storage", "Motherboard", "PSU", "Case"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, categories);
        binding.autoCategory.setAdapter(catAdapter);

        String[] conditions = {"New", "Like New", "Refurbished", "Used - Good", "Used - Acceptable"};
        ArrayAdapter<String> condAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, conditions);
        binding.autoCondition.setAdapter(condAdapter);
    }

    private void setupDateTimePickers() {
        binding.btnPickDateTime.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                        new TimePickerDialog(requireContext(), (view1, hourOfDay, minute) -> {
                            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                            calendar.set(Calendar.MINUTE, minute);
                            calendar.set(Calendar.SECOND, 0);
                            binding.tvEndTime.setText(sdf.format(calendar.getTime()));
                        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
                    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void fetchAuctionDetails() {
        RetrofitClient.getApiService().getAllAuctions().enqueue(new Callback<List<Auction>>() {
            @Override
            public void onResponse(@NonNull Call<List<Auction>> call, @NonNull Response<List<Auction>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Auction a : response.body()) {
                        if (itemId.equals(a.getItemId())) {
                            populateFields(a);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Auction>> call, @NonNull Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Failed to fetch details", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void populateFields(Auction auction) {
        binding.etTitle.setText(auction.getTitle());
        binding.autoCategory.setText(auction.getCategory(), false);
        binding.etStartingBid.setText(String.valueOf(auction.getCurrentBid()));
        binding.tvEndTime.setText(auction.getEndTime());
        binding.etImageUrl.setText(auction.getImageUrl());
        binding.etVideoUrl.setText(auction.getVideoUrl());
        binding.autoCondition.setText(auction.getConditionStatus(), false);
        binding.etSerial.setText(auction.getSerialNumber());

        String temp = auction.getOperatingTemp();
        if (temp != null) binding.etTemp.setText(temp.replace("°C", ""));

        String clock = auction.getClockSpeed();
        if (clock != null) binding.etClock.setText(clock.replace("GHz", ""));

        String benchmark = auction.getBenchmarkScore();
        if (benchmark != null) binding.etBenchmark.setText(benchmark.replace(",", ""));
    }

    private void saveAuction() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
        String category = binding.autoCategory.getText() != null ? binding.autoCategory.getText().toString().trim() : "";
        String startingBidStr = binding.etStartingBid.getText() != null ? binding.etStartingBid.getText().toString().trim() : "";
        String endTime = binding.tvEndTime.getText().toString().trim();
        String imageUrl = binding.etImageUrl.getText() != null ? binding.etImageUrl.getText().toString().trim() : "";
        String videoUrl = binding.etVideoUrl.getText() != null ? binding.etVideoUrl.getText().toString().trim() : "";
        String condition = binding.autoCondition.getText() != null ? binding.autoCondition.getText().toString().trim() : "";

        String serialNumber = binding.etSerial.getText() != null ? binding.etSerial.getText().toString().trim() : "";
        String operatingTempInput = binding.etTemp.getText() != null ? binding.etTemp.getText().toString().trim() : "";
        String clockSpeedInput = binding.etClock.getText() != null ? binding.etClock.getText().toString().trim() : "";
        String benchmarkScoreInput = binding.etBenchmark.getText() != null ? binding.etBenchmark.getText().toString().trim() : "";

        if (title.isEmpty() || category.isEmpty() || startingBidStr.isEmpty() ||
                endTime.equals("Not selected") || condition.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!serialNumber.isEmpty() && !serialNumber.matches("\\d+")) {
            binding.etSerial.setError("Numbers only allowed");
            return;
        }

        if (!operatingTempInput.isEmpty()) {
            try {
                Double.parseDouble(operatingTempInput);
            } catch (NumberFormatException e) {
                binding.etTemp.setError("Valid number required");
                return;
            }
        }

        if (!clockSpeedInput.isEmpty()) {
            try {
                Double.parseDouble(clockSpeedInput);
            } catch (NumberFormatException e) {
                binding.etClock.setError("Valid number required");
                return;
            }
        }

        if (!benchmarkScoreInput.isEmpty() && !benchmarkScoreInput.matches("\\d+")) {
            binding.etBenchmark.setError("Numbers only allowed");
            return;
        }

        if (imageUrl.isEmpty() && videoUrl.isEmpty()) {
            Toast.makeText(getContext(), "Please provide either an Image URL or a Video URL", Toast.LENGTH_SHORT).show();
            return;
        }

        double startingBid;
        try {
            startingBid = Double.parseDouble(startingBidStr);
        } catch (NumberFormatException e) {
            binding.etStartingBid.setError("Invalid starting bid");
            return;
        }

        String operatingTemp = operatingTempInput.isEmpty() ? null : operatingTempInput + "°C";
        String clockSpeed = clockSpeedInput.isEmpty() ? null : clockSpeedInput + "GHz";
        
        String benchmarkScore = benchmarkScoreInput;
        if (!benchmarkScore.isEmpty()) {
            try {
                long score = Long.parseLong(benchmarkScore.replace(",", ""));
                benchmarkScore = NumberFormat.getNumberInstance(Locale.US).format(score);
            } catch (NumberFormatException ignored) {}
        }

        Auction auction = new Auction();
        auction.setTitle(title);
        auction.setCategory(category);
        auction.setCurrentBid(startingBid);
        auction.setEndTime(endTime);
        auction.setImageUrl(imageUrl);
        auction.setVideoUrl(videoUrl);
        auction.setConditionStatus(condition);
        auction.setSerialNumber(serialNumber);
        auction.setOperatingTemp(operatingTemp);
        auction.setClockSpeed(clockSpeed);
        auction.setBenchmarkScore(benchmarkScore);
        auction.setStatus("active");
        auction.setBidsCount(0);

        binding.btnSave.setEnabled(false);
        binding.btnSave.setText("Saving...");

        if (itemId == null) {
            RetrofitClient.getApiService().createAuction(auction).enqueue(new Callback<Auction>() {
                @Override
                public void onResponse(@NonNull Call<Auction> call, @NonNull Response<Auction> response) {
                    if (binding == null) return;
                    binding.btnSave.setEnabled(true);
                    binding.btnSave.setText("Save Auction");

                    if (response.isSuccessful() && response.body() != null) {
                        Auction created = response.body();
                        sendNewAuctionNotification(created.getTitle(), created.getCategory());
                        Toast.makeText(getContext(), "Auction created! Users notified 🔔", Toast.LENGTH_SHORT).show();
                        if (getActivity() != null) {
                            requireActivity().getOnBackPressedDispatcher().onBackPressed();
                        }
                    } else {
                        Toast.makeText(getContext(), "Failed to save auction", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Auction> call, @NonNull Throwable t) {
                    if (binding == null) return;
                    binding.btnSave.setEnabled(true);
                    binding.btnSave.setText("Save Auction");
                    Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            auction.setItemId(itemId);
            RetrofitClient.getApiService().updateAuction(itemId, auction).enqueue(new Callback<Auction>() {
                @Override
                public void onResponse(@NonNull Call<Auction> call, @NonNull Response<Auction> response) {
                    if (binding == null) return;
                    binding.btnSave.setEnabled(true);
                    binding.btnSave.setText("Save Auction");

                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Auction updated!", Toast.LENGTH_SHORT).show();
                        if (getActivity() != null) {
                            requireActivity().getOnBackPressedDispatcher().onBackPressed();
                        }
                    } else {
                        Toast.makeText(getContext(), "Failed to update", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Auction> call, @NonNull Throwable t) {
                    if (binding == null) return;
                    binding.btnSave.setEnabled(true);
                    binding.btnSave.setText("Save Auction");
                    Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void sendNewAuctionNotification(String title, String category) {
        RetrofitClient.getApiService().notifyNewAuction(title, category).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {}

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {}
        });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Auction")
                .setMessage("Are you sure you want to delete this auction? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteAuction())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAuction() {
        if (itemId == null) return;

        RetrofitClient.getApiService().deleteAuction(itemId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Auction deleted", Toast.LENGTH_SHORT).show();
                    if (getActivity() != null) {
                        requireActivity().getOnBackPressedDispatcher().onBackPressed();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Delete failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}