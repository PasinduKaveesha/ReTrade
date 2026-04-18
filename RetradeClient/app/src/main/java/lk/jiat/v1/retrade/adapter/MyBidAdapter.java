package lk.jiat.v1.retrade.adapter;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.model.Bid;

public class MyBidAdapter extends RecyclerView.Adapter<MyBidAdapter.MyBidViewHolder> {

    private List<Auction> auctionList;
    private Map<String, List<Bid>> bidsMap;
    private Map<String, Double> highestBidMap;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Auction auction, boolean isWinning,
                         double myHighestBid);
    }

    public MyBidAdapter(Context context,
                        List<Auction> auctionList,
                        Map<String, List<Bid>> bidsMap,
                        Map<String, Double> highestBidMap,
                        OnItemClickListener listener) {
        this.context = context;
        this.auctionList = auctionList;
        this.bidsMap = bidsMap;
        this.highestBidMap = highestBidMap;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MyBidViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                              int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_my_bid_card, parent, false);
        return new MyBidViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyBidViewHolder holder,
                                 int position) {
        Auction auction = auctionList.get(position);
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);

        holder.tvTitle.setText(auction.getTitle());
        holder.tvCategory.setText(auction.getCategory());
        holder.tvCurrentBid.setText(
                "LKR " + formatter.format(auction.getCurrentBid()));

        Glide.with(context)
                .load(auction.getImageUrl())
                .placeholder(R.color.md_theme_surfaceVariant)
                .centerCrop()
                .into(holder.imgHardware);

        Double myHighestBid = highestBidMap.get(auction.getItemId());
        boolean isWinning = false;

        if (myHighestBid != null) {
            if (myHighestBid >= auction.getCurrentBid()) {
                isWinning = true;
                holder.tvStatus.setText("🏆 Winning");
                holder.tvStatus.setBackgroundResource(
                        R.drawable.bg_status_winning);
                holder.tvStatus.setTextColor(
                        context.getColor(R.color.md_theme_primary));
            } else {
                holder.tvStatus.setText("⚡ Outbid");
                holder.tvStatus.setBackgroundResource(
                        R.drawable.bg_status_outbid);
                holder.tvStatus.setTextColor(0xFFFF9800);
            }
        } else {
            holder.tvStatus.setText("Active");
            holder.tvStatus.setBackgroundResource(
                    R.drawable.bg_status_active);
            holder.tvStatus.setTextColor(0xFF4CAF50);
        }

        holder.layoutBids.removeAllViews();
        List<Bid> myBids = bidsMap.get(auction.getItemId());
        if (myBids != null) {
            for (int i = 0; i < myBids.size(); i++) {
                Bid bid = myBids.get(i);
                View bidRow = LayoutInflater.from(context)
                        .inflate(android.R.layout.simple_list_item_1,
                                holder.layoutBids, false);

                TextView bidText = bidRow.findViewById(android.R.id.text1);
                bidText.setTextSize(13);

                boolean isHighest = bid.getAmount() >=
                        auction.getCurrentBid();
                boolean isMyHighest = bid.getAmount().equals(myHighestBid);

                if (isMyHighest && isHighest) {
                    bidText.setText("• LKR " +
                            formatter.format(bid.getAmount()) +
                            " ✅ highest");
                    bidText.setTextColor(
                            context.getColor(R.color.md_theme_primary));
                } else if (isMyHighest) {
                    bidText.setText("• LKR " +
                            formatter.format(bid.getAmount()) +
                            " — outbid");
                    bidText.setTextColor(0xFFFF9800);
                } else {
                    bidText.setText("• LKR " +
                            formatter.format(bid.getAmount()));
                    bidText.setTextColor(
                            context.getColor(R.color.md_theme_outline));
                }

                holder.layoutBids.addView(bidRow);
            }
        }

        boolean finalIsWinning = isWinning;
        double finalHighestBid = myHighestBid != null ? myHighestBid : 0;
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(auction,
                        finalIsWinning, finalHighestBid);
            }
        });
    }

    @Override
    public int getItemCount() {
        return auctionList.size();
    }

    public void updateData(List<Auction> auctions,
                           Map<String, List<Bid>> bids,
                           Map<String, Double> highest) {
        this.auctionList = auctions;
        this.bidsMap = bids;
        this.highestBidMap = highest;
        notifyDataSetChanged();
    }

    public static class MyBidViewHolder
            extends RecyclerView.ViewHolder {
        ImageView imgHardware;
        TextView tvTitle, tvCategory,
                tvCurrentBid, tvStatus;
        LinearLayout layoutBids;

        public MyBidViewHolder(@NonNull View itemView) {
            super(itemView);
            imgHardware = itemView.findViewById(
                    R.id.mybid_img_hardware);
            tvTitle = itemView.findViewById(
                    R.id.mybid_tv_title);
            tvCategory = itemView.findViewById(
                    R.id.mybid_tv_category);
            tvCurrentBid = itemView.findViewById(
                    R.id.mybid_tv_current_bid);
            tvStatus = itemView.findViewById(
                    R.id.mybid_tv_status);
            layoutBids = itemView.findViewById(
                    R.id.mybid_layout_bids);
        }
    }
}