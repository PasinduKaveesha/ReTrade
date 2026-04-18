package lk.jiat.v1.retrade.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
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
import com.google.firebase.auth.FirebaseAuth;
import java.text.NumberFormat;
import java.util.Locale;
import lk.jiat.v1.retrade.databinding.FragmentBiddingBinding;
import lk.jiat.v1.retrade.model.Bid;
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

public class BiddingFragment extends Fragment {

    private FragmentBiddingBinding binding;
    private FirebaseAuth auth;
    private double currentBid;
    private double myBidAmount;
    private String itemId;
    private String itemTitle;
    private boolean feePaid = false;

    private static final String MERCHANT_ID = "1234512";
    private static final String MERCHANT_SECRET = "MjAzOTI2MTQ5MzMzNDIwNDExMTIwNTA0MTExMTA5Njc5MDE3Mw==";

    private ActivityResultLauncher<Intent> paymentLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentBiddingBinding.inflate(inflater, container, false);
        auth = FirebaseAuth.getInstance();

        itemId = getArguments().getString("itemId");
        currentBid = getArguments().getDouble("currentBid");
        itemTitle = getArguments().getString("title");
        myBidAmount = currentBid + 200;

        paymentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            PHResponse response = (PHResponse) data
                                    .getSerializableExtra(
                                            PHConstants.INTENT_EXTRA_RESULT);
                            if (response != null && response.isSuccess()) {
                                savePaymentToBackend();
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

        binding.biddingTvTitle.setText(itemTitle);
        updateBidDisplay();

        binding.biddingToolbar.setNavigationOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        checkFeePaid();

        binding.biddingBtnPayFee.setOnClickListener(v ->
                startPayHerePayment());

        binding.biddingBtnMinus.setOnClickListener(v -> {
            if (myBidAmount > currentBid + 200) {
                myBidAmount -= 200;
                updateBidDisplay();
            } else {
                Toast.makeText(getContext(),
                        "Minimum bid is LKR " +
                                NumberFormat.getNumberInstance(Locale.US)
                                        .format(currentBid + 200),
                        Toast.LENGTH_SHORT).show();
            }
        });

        binding.biddingBtnPlus.setOnClickListener(v -> {
            myBidAmount += 200;
            updateBidDisplay();
        });

        binding.biddingBtnPlus500.setOnClickListener(v -> {
            myBidAmount += 500;
            updateBidDisplay();
        });

        binding.biddingBtnPlus1000.setOnClickListener(v -> {
            myBidAmount += 1000;
            updateBidDisplay();
        });

        binding.biddingBtnPlus2000.setOnClickListener(v -> {
            myBidAmount += 2000;
            updateBidDisplay();
        });

        binding.biddingBtnSubmit.setOnClickListener(v ->
                showBidConfirmationDialog());

        return binding.getRoot();
    }

    private void showBidConfirmationDialog() {
        if (!feePaid) {
            Toast.makeText(getContext(),
                    "Please pay the commitment fee first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (myBidAmount <= currentBid) {
            Toast.makeText(getContext(),
                    "Bid must be higher than current bid of LKR " +
                            NumberFormat.getNumberInstance(Locale.US)
                                    .format(currentBid),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirm Your Bid")
                .setMessage("You are about to place a bid of\n\n" +
                        "LKR " + formatter.format(myBidAmount) +
                        "\n\non " + itemTitle +
                        "\n\nThis action cannot be undone.")
                .setPositiveButton("Place Bid", (dialog, which) ->
                        submitBid())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void startPayHerePayment() {
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

        InitRequest request = new InitRequest();
        request.setMerchantId(MERCHANT_ID);
        request.setMerchantSecret(MERCHANT_SECRET);
        request.setCurrency("LKR");
        request.setAmount(200.00);
        request.setOrderId("ORDER-" + itemId + "-" +
                auth.getCurrentUser().getUid().substring(0, 6));
        request.setItemsDescription(
                "ReTrade Commitment Fee - " + itemTitle);
        request.setNotifyUrl("https://sandbox.payhere.lk/notify");

        request.getCustomer().setFirstName(
                auth.getCurrentUser().getDisplayName() != null ?
                        auth.getCurrentUser().getDisplayName() : "User");
        request.getCustomer().setLastName("");
        request.getCustomer().setEmail(
                auth.getCurrentUser().getEmail() != null ?
                        auth.getCurrentUser().getEmail() : "");
        request.getCustomer().setPhone("0771234567");
        request.getCustomer().getAddress().setAddress("Colombo");
        request.getCustomer().getAddress().setCity("Colombo");
        request.getCustomer().getAddress().setCountry("Sri Lanka");

        Intent intent = new Intent(getContext(), PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, request);
        paymentLauncher.launch(intent);
    }

    private void savePaymentToBackend() {
        String userId = auth.getCurrentUser().getUid();

        Payment payment = new Payment(
                null, userId, itemId, 200.0,
                "paid",
                "ORDER-" + itemId + "-" +
                        userId.substring(0, 6),
                null,
                "commitment"
        );

        RetrofitClient.getApiService().savePayment(payment)
                .enqueue(new Callback<Payment>() {
                    @Override
                    public void onResponse(Call<Payment> call,
                                           Response<Payment> response) {
                        if (response.isSuccessful()) {
                            unlockBidding();
                            Toast.makeText(getContext(),
                                    "Payment successful! You can now bid.",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getContext(),
                                    "Payment record failed. Contact support.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Payment> call, Throwable t) {
                        Toast.makeText(getContext(),
                                "Network error: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkFeePaid() {
        String userId = auth.getCurrentUser().getUid();
        RetrofitClient.getApiService()
                .checkFeePaid(userId, itemId)
                .enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(Call<Boolean> call,
                                           Response<Boolean> response) {
                        if (response.isSuccessful() &&
                                Boolean.TRUE.equals(response.body())) {
                            unlockBidding();
                        }
                    }

                    @Override
                    public void onFailure(Call<Boolean> call, Throwable t) {}
                });
    }

    private void updateBidDisplay() {
        NumberFormat formatter =
                NumberFormat.getNumberInstance(Locale.US);
        binding.biddingTvCurrentBid.setText(
                "LKR " + formatter.format(currentBid));
        binding.biddingTvBidAmount.setText(
                "LKR " + formatter.format(myBidAmount));
    }

    private void unlockBidding() {
        feePaid = true;
        binding.biddingLayoutFee.setVisibility(View.GONE);
        binding.biddingLayoutInput.setVisibility(View.VISIBLE);
    }

    private void submitBid() {
        binding.biddingBtnSubmit.setEnabled(false);
        binding.biddingBtnSubmit.setText("Submitting...");

        String userId = auth.getCurrentUser().getUid();

        Bid bid = new Bid(null, userId, itemId, myBidAmount, null);

        RetrofitClient.getApiService().placeBid(bid)
                .enqueue(new Callback<Bid>() {
                    @Override
                    public void onResponse(Call<Bid> call,
                                           Response<Bid> response) {
                        if (binding == null) return;
                        if (response.isSuccessful()) {
                            binding.biddingBtnSubmit.setEnabled(true);
                            binding.biddingBtnSubmit.setText("Submit Bid");
                            currentBid = myBidAmount;
                            myBidAmount = currentBid + 200;
                            updateBidDisplay();
                            Toast.makeText(getContext(),
                                    "Bid placed successfully! 🎉",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            binding.biddingBtnSubmit.setEnabled(true);
                            binding.biddingBtnSubmit.setText("Submit Bid");
                            Toast.makeText(getContext(),
                                    "Failed to place bid",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Bid> call, Throwable t) {
                        if (binding == null) return;
                        binding.biddingBtnSubmit.setEnabled(true);
                        binding.biddingBtnSubmit.setText("Submit Bid");
                        Toast.makeText(getContext(),
                                "Network error: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}