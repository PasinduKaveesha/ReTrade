package lk.jiat.v1.retrade.fragment;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import java.text.NumberFormat;
import java.util.Locale;
import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.databinding.FragmentPickupBinding;
import lk.jiat.v1.retrade.model.Payment;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PickupFragment extends Fragment {

    private FragmentPickupBinding binding;
    private CountDownTimer pickupCountdown;
    private MapView mapView;
    private FirebaseAuth auth;
    private ActivityResultLauncher<Intent> paymentLauncher;

    private double winningBid;
    private String itemId;
    private String itemTitle;

    private static final double WAREHOUSE_LAT = 6.9271;
    private static final double WAREHOUSE_LNG = 79.8612;
    private static final String MERCHANT_ID = "1234512";
    private static final String MERCHANT_SECRET =
            "MjAzOTI2MTQ5MzMzNDIwNDExMTIwNTA0MTExMTA5Njc5MDE3Mw==";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentPickupBinding.inflate(
                inflater, container, false);
        auth = FirebaseAuth.getInstance();

        itemTitle = getArguments() != null ?
                getArguments().getString("itemTitle") : "";
        String itemCategory = getArguments() != null ?
                getArguments().getString("itemCategory") : "";
        String itemImage = getArguments() != null ?
                getArguments().getString("itemImage") : "";
        String itemCondition = getArguments() != null ?
                getArguments().getString("itemCondition") : "";
        String itemSerial = getArguments() != null ?
                getArguments().getString("itemSerial") : "";
        winningBid = getArguments() != null ?
                getArguments().getDouble("winningBid") : 0;
        itemId = getArguments() != null ?
                getArguments().getString("itemId") : "";

        String uiOrderId = "#RT-" +
                (itemId != null && itemId.length() > 6 ?
                        itemId.substring(0, 6).toUpperCase() :
                        "ITEM") +
                "-" + System.currentTimeMillis() % 10000;

        binding.pickupTvItemTitle.setText(itemTitle);
        binding.pickupTvCategory.setText(itemCategory);
        binding.pickupTvCondition.setText(
                itemCondition != null &&
                        !itemCondition.isEmpty() ?
                        itemCondition : "N/A");
        binding.pickupTvSerial.setText(
                itemSerial != null &&
                        !itemSerial.isEmpty() ?
                        itemSerial : "N/A");
        binding.pickupTvOrderId.setText(uiOrderId);
        binding.pickupTvAddress.setText(
                "123 Tech Boulevard, Colombo 03, Sri Lanka");

        NumberFormat formatter =
                NumberFormat.getNumberInstance(Locale.US);
        binding.pickupTvWinningBid.setText(
                "LKR " + formatter.format(winningBid));
        binding.pickupBtnPayCard.setText(
                "Pay with Card — LKR " +
                        formatter.format(winningBid));

        Glide.with(this)
                .load(itemImage)
                .placeholder(R.color.md_theme_surfaceVariant)
                .centerCrop()
                .into(binding.pickupImgItem);

        binding.pickupLottieConfetti.playAnimation();
        binding.pickupLottieConfetti.postDelayed(() -> {
            if (binding != null) {
                binding.pickupLottieConfetti
                        .setVisibility(View.GONE);
            }
        }, 4000);

        startPickupCountdown(itemId);

        setupMap();

        checkPaymentStatus();

        paymentLauncher = registerForActivityResult(
                new ActivityResultContracts
                        .StartActivityForResult(),
                result -> {
                    if (result.getResultCode() ==
                            Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            PHResponse response =
                                    (PHResponse) data
                                            .getSerializableExtra(
                                                    PHConstants.INTENT_EXTRA_RESULT);
                            if (response != null &&
                                    response.isSuccess()) {
                                savePaymentToBackend("paid");
                            } else {
                                Toast.makeText(getContext(),
                                        "Payment failed. Try again.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    } else {
                        Toast.makeText(getContext(),
                                "Payment cancelled.",
                                Toast.LENGTH_SHORT).show();
                    }
                });

        binding.pickupToolbar.setNavigationOnClickListener(
                v -> requireActivity()
                        .getSupportFragmentManager()
                        .popBackStack());

        binding.pickupBtnPayCard.setOnClickListener(v ->
                startPayHerePayment());

        binding.pickupBtnDirections.setOnClickListener(v -> {
            Uri mapUri = Uri.parse(
                    "https://www.google.com/maps/dir/?api=1" +
                            "&destination=" + WAREHOUSE_LAT +
                            "," + WAREHOUSE_LNG +
                            "&travelmode=driving");
            Intent mapIntent = new Intent(
                    Intent.ACTION_VIEW, mapUri);
            mapIntent.setPackage(
                    "com.google.android.apps.maps");
            if (mapIntent.resolveActivity(
                    requireActivity()
                            .getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                startActivity(new Intent(
                        Intent.ACTION_VIEW, mapUri));
            }
        });

        binding.pickupBtnCall.setOnClickListener(v -> {
            Intent callIntent = new Intent(
                    Intent.ACTION_DIAL);
            callIntent.setData(
                    Uri.parse("tel:0112345678"));
            startActivity(callIntent);
        });

        return binding.getRoot();
    }

    private void checkPaymentStatus() {
        if (itemId == null || itemId.isEmpty()) return;
        String userId = auth.getCurrentUser().getUid();

        RetrofitClient.getApiService()
                .checkPickupPayment(userId, itemId)
                .enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(
                            Call<Boolean> call,
                            Response<Boolean> response) {
                        if (binding == null) return;
                        if (response.isSuccessful() &&
                                Boolean.TRUE.equals(
                                        response.body())) {
                            showPaymentDone();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Boolean> call,
                            Throwable t) {
                    }
                });
    }

    private void startPayHerePayment() {
        if (itemId == null ||
                itemId.isEmpty() ||
                winningBid <= 0) {
            Toast.makeText(getContext(),
                    "Invalid payment details",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

        InitRequest request = new InitRequest();
        request.setMerchantId(MERCHANT_ID);
        request.setMerchantSecret(MERCHANT_SECRET);
        request.setCurrency("LKR");
        request.setAmount(winningBid);

        request.setOrderId("ORDER-" + itemId + "-" +
                auth.getCurrentUser().getUid()
                        .substring(0, 6));

        request.setItemsDescription(
                "ReTrade Auction Payment - " + itemTitle);

        request.setNotifyUrl(
                "https://sandbox.payhere.lk/notify");

        request.getCustomer().setFirstName(
                auth.getCurrentUser().getDisplayName() != null ?
                        auth.getCurrentUser().getDisplayName() : "User");
        request.getCustomer().setLastName("");
        request.getCustomer().setEmail(
                auth.getCurrentUser().getEmail() != null ?
                        auth.getCurrentUser().getEmail() : "");
        request.getCustomer().setPhone("0771234567");
        request.getCustomer().getAddress()
                .setAddress("Colombo");
        request.getCustomer().getAddress()
                .setCity("Colombo");
        request.getCustomer().getAddress()
                .setCountry("Sri Lanka");

        Intent intent = new Intent(
                getContext(), PHMainActivity.class);
        intent.putExtra(
                PHConstants.INTENT_EXTRA_DATA, request);
        paymentLauncher.launch(intent);
    }

    private void showCashConfirmation() {
        NumberFormat formatter =
                NumberFormat.getNumberInstance(Locale.US);

        new AlertDialog.Builder(requireContext())
                .setTitle("Pay Cash at Warehouse")
                .setMessage(
                        "You have selected to pay cash " +
                                "at the warehouse.\n\n" +
                                "Please bring the exact amount of\n" +
                                "LKR " + formatter.format(winningBid) +
                                "\n\nBring your Order ID and " +
                                "valid photo ID.")
                .setPositiveButton("Confirm",
                        (dialog, which) ->
                                savePaymentToBackend("cash_pending"))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void savePaymentToBackend(String status) {
        String userId = auth.getCurrentUser().getUid();
        String orderId = "WIN-" + itemId + "-" +
                userId.substring(0, 6);

        Payment payment = new Payment(
                null,
                userId,
                itemId,
                winningBid,
                status,
                orderId,
                null,
                "win"
        );

        RetrofitClient.getApiService()
                .savePayment(payment)
                .enqueue(new Callback<Payment>() {
                    @Override
                    public void onResponse(
                            Call<Payment> call,
                            Response<Payment> response) {
                        if (binding == null) return;
                        if (response.isSuccessful()) {
                            showPaymentDone();
                            if ("cash_pending"
                                    .equals(status)) {
                                Toast.makeText(getContext(),
                                        "Cash payment registered!" +
                                                " Pay at warehouse counter.",
                                        Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(getContext(),
                                        "Payment successful! ✅",
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getContext(),
                                    "Failed to record payment",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Payment> call,
                            Throwable t) {
                        if (binding == null) return;
                        Toast.makeText(getContext(),
                                "Network error: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showPaymentDone() {
        if (binding == null) return;
        binding.layoutPaymentStatus
                .setVisibility(View.VISIBLE);
        binding.pickupBtnPayCard.setEnabled(false);
        binding.pickupBtnPayCard.setText(
                "Payment Done ✓");
    }

    private void setupMap() {
        Configuration.getInstance()
                .setUserAgentValue(
                        requireContext().getPackageName());

        mapView = binding.pickupMap;
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);

        GeoPoint warehousePoint = new GeoPoint(
                WAREHOUSE_LAT, WAREHOUSE_LNG);
        mapView.getController()
                .setCenter(warehousePoint);

        Marker marker = new Marker(mapView);
        marker.setPosition(warehousePoint);
        marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM);
        marker.setTitle(
                "ReTrade Certification Center");
        marker.setSnippet(
                "123 Tech Boulevard, Colombo 03");
        mapView.getOverlays().add(marker);
        mapView.invalidate();
    }

    private void startPickupCountdown(String itemId) {
        if (itemId == null || itemId.isEmpty()) return;

        android.content.SharedPreferences prefs =
                requireContext().getSharedPreferences(
                        "pickup_prefs",
                        android.content.Context.MODE_PRIVATE);

        String key = "win_time_" + itemId;
        long winTime = prefs.getLong(key, 0);

        if (winTime == 0) {
            winTime = System.currentTimeMillis();
            prefs.edit().putLong(key, winTime).apply();
        }

        long deadline = winTime +
                (7L * 24 * 60 * 60 * 1000);
        long timeLeft = deadline -
                System.currentTimeMillis();

        if (timeLeft <= 0) {
            binding.pickupTvCountdown.setText("EXPIRED");
            return;
        }

        pickupCountdown = new CountDownTimer(
                timeLeft, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long days = millisUntilFinished /
                        (1000 * 60 * 60 * 24);
                long hours = (millisUntilFinished %
                        (1000 * 60 * 60 * 24)) /
                        (1000 * 60 * 60);
                long minutes = (millisUntilFinished %
                        (1000 * 60 * 60)) / (1000 * 60);
                long seconds = (millisUntilFinished %
                        (1000 * 60)) / 1000;

                if (binding != null) {
                    binding.pickupTvCountdown.setText(
                            days + "d " + hours + "h " +
                                    minutes + "m " + seconds + "s");
                }
            }

            @Override
            public void onFinish() {
                if (binding != null) {
                    binding.pickupTvCountdown
                            .setText("EXPIRED");
                }
            }
        }.start();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pickupCountdown != null)
            pickupCountdown.cancel();
        if (mapView != null) mapView.onDetach();
        binding = null;
    }
}