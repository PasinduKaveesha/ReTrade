package lk.jiat.v1.retrade.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.model.Watchlist;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import lk.jiat.v1.retrade.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuctionAdapter extends RecyclerView.Adapter<AuctionAdapter.AuctionViewHolder> {

    private List<Auction> itemList;
    private Context context;
    private OnItemClickListener listener;

    private final HashMap<Integer, CountDownTimer> timerMap = new HashMap<>();

    public interface OnItemClickListener {
        void onViewDetailsClick(Auction auction);
    }

    public AuctionAdapter(Context context, List<Auction> itemList,
                          OnItemClickListener listener) {
        this.context = context;
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AuctionViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_auction_card, parent, false);
        return new AuctionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AuctionViewHolder holder,
                                 int position) {
        Auction auction = itemList.get(position);

        holder.tvItemTitle.setText(auction.getTitle());
        holder.tvCategory.setText(auction.getCategory());

        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        holder.tvCurrentBid.setText(
                "LKR " + formatter.format(auction.getCurrentBid()));
        holder.tvBidsCount.setText(auction.getBidsCount() + " bids");

        Glide.with(context)
                .load(auction.getImageUrl())
                .placeholder(R.color.md_theme_surfaceVariant)
                .centerCrop()
                .into(holder.imgHardware);

        int adapterPosition = holder.getAdapterPosition();
        if (timerMap.containsKey(adapterPosition)) {
            timerMap.get(adapterPosition).cancel();
            timerMap.remove(adapterPosition);
        }

        if (auction.getEndTime() != null) {
            long timeLeft = auction.getEndTime().getTime() - System.currentTimeMillis();
            if (timeLeft > 0) {
                CountDownTimer timer = new CountDownTimer(timeLeft, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        long days = TimeUnit.MILLISECONDS.toDays(millisUntilFinished);
                        long hours = TimeUnit.MILLISECONDS.toHours(millisUntilFinished) % 24;
                        long minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60;
                        long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60;

                        String timeLeftStr = "";
                        if (days > 0) {
                            timeLeftStr = String.format("%dd %02dh %02dm %02ds", days, hours, minutes, seconds);
                        } else {
                            timeLeftStr = String.format("%02dh %02dm %02ds", hours, minutes, seconds);
                        }
                        holder.tvTimer.setText(timeLeftStr);
                    }

                    @Override
                    public void onFinish() {
                        holder.tvTimer.setText("Ended");
                        int pos = holder.getAdapterPosition();
                        if (pos != RecyclerView.NO_ID) timerMap.remove(pos);
                    }
                }.start();
                timerMap.put(adapterPosition, timer);
            } else {
                holder.tvTimer.setText("Ended");
            }
        } else {
            holder.tvTimer.setText("No End Time");
        }

        holder.btnViewDetails.setOnClickListener(v ->
                listener.onViewDetailsClick(auction));

        String userId = new SessionManager(context).getUserId();
        String itemId = auction.getItemId();

        updateCardHeart(holder, false);

        RetrofitClient.getApiService()
                .checkWatchlist(userId, itemId)
                .enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(@NonNull Call<Boolean> call,
                                           @NonNull Response<Boolean> response) {
                        boolean watched = response.isSuccessful() &&
                                Boolean.TRUE.equals(response.body());
                        updateCardHeart(holder, watched);
                    }
                    @Override
                    public void onFailure(@NonNull Call<Boolean> call, @NonNull Throwable t) {}
                });

        holder.btnCardWatch.setOnClickListener(v -> {
            boolean currentlyWatched = holder.btnCardWatch.getTag() != null
                    && (boolean) holder.btnCardWatch.getTag();

            if (currentlyWatched) {
                RetrofitClient.getApiService()
                        .removeFromWatchlist(userId, itemId)
                        .enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(@NonNull Call<Void> call,
                                                   @NonNull Response<Void> response) {
                                updateCardHeart(holder, false);
                            }
                            @Override
                            public void onFailure(@NonNull Call<Void> call,
                                                  @NonNull Throwable t) {}
                        });
            } else {
                Watchlist entry = new Watchlist(userId, itemId);
                RetrofitClient.getApiService()
                        .addToWatchlist(entry)
                        .enqueue(new Callback<Watchlist>() {
                            @Override
                            public void onResponse(@NonNull Call<Watchlist> call,
                                                   @NonNull Response<Watchlist> response) {
                                updateCardHeart(holder, true);
                            }
                            @Override
                            public void onFailure(@NonNull Call<Watchlist> call,
                                                  @NonNull Throwable t) {}
                        });
            }
        });
    }

    @Override
    public void onViewRecycled(@NonNull AuctionViewHolder holder) {
        super.onViewRecycled(holder);
        int pos = holder.getAdapterPosition();
        if (pos != RecyclerView.NO_ID && timerMap.containsKey(pos)) {
            timerMap.get(pos).cancel();
            timerMap.remove(pos);
        }
    }

    private void updateCardHeart(AuctionViewHolder holder, boolean watched) {
        holder.btnCardWatch.setTag(watched);
        holder.btnCardWatch.setIconResource(watched ?
                R.drawable.ic_favorite_filled :
                R.drawable.ic_favorite_border);
        holder.btnCardWatch.setIconTint(ColorStateList.valueOf(
                watched ? 0xFFE53935 : 0xFFFFFFFF));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public void updateList(List<Auction> newList) {
        this.itemList = newList;
        notifyDataSetChanged();
    }

    public void cancelAllTimers() {
        for (CountDownTimer timer : timerMap.values()) {
            timer.cancel();
        }
        timerMap.clear();
    }

    public static class AuctionViewHolder extends RecyclerView.ViewHolder {
        ImageView imgHardware;
        TextView tvItemTitle, tvCategory, tvCurrentBid,
                tvTimer, tvBidsCount, tvCertified;
        MaterialButton btnViewDetails, btnCardWatch;

        public AuctionViewHolder(@NonNull View itemView) {
            super(itemView);
            imgHardware = itemView.findViewById(R.id.imgHardware);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvCurrentBid = itemView.findViewById(R.id.tvCurrentBid);
            tvTimer = itemView.findViewById(R.id.tvTimer);
            tvBidsCount = itemView.findViewById(R.id.tvBidsCount);
            tvCertified = itemView.findViewById(R.id.tvCertified);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
            btnCardWatch = itemView.findViewById(R.id.btnCardWatch);
        }
    }
}