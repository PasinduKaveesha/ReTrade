package lk.jiat.v1.retradeadmin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import lk.jiat.v1.retradeadmin.R;
import lk.jiat.v1.retradeadmin.model.Auction;
import lk.jiat.v1.retradeadmin.utils.DateUtils;

public class AuctionAdapter extends
        RecyclerView.Adapter<AuctionAdapter.ViewHolder> {

    private List<Auction> list;
    private Context context;
    private OnClickListener clickListener;
    private OnClickListener longClickListener;

    public interface OnClickListener {
        void onClick(Auction auction);
    }

    public AuctionAdapter(Context context,
                          List<Auction> list,
                          OnClickListener click,
                          OnClickListener longClick) {
        this.context = context;
        this.list = list;
        this.clickListener = click;
        this.longClickListener = longClick;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_auction_admin,
                        parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {
        Auction auction = list.get(position);
        NumberFormat formatter =
                NumberFormat.getNumberInstance(Locale.US);

        holder.tvTitle.setText(auction.getTitle());
        holder.tvCategory.setText(auction.getCategory());
        holder.tvBid.setText(
                "LKR " + formatter.format(
                        auction.getCurrentBid()));
        holder.tvEndTime.setText(
                DateUtils.formatForDisplay(
                        auction.getEndTime()));

        boolean active = DateUtils.isAuctionActive(
                auction.getEndTime());
        holder.tvStatus.setText(
                active ? "Active" : "Ended");
        holder.tvStatus.setTextColor(
                active ? 0xFF4CAF50 : 0xFFE53935);

        Glide.with(context)
                .load(auction.getImageUrl())
                .placeholder(R.color.outline)
                .centerCrop()
                .into(holder.imgAuction);

        holder.itemView.setOnClickListener(v ->
                clickListener.onClick(auction));
        holder.itemView.setOnLongClickListener(v -> {
            longClickListener.onClick(auction);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {
        ImageView imgAuction;
        TextView tvTitle, tvCategory, tvBid,
                tvEndTime, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAuction = itemView.findViewById(
                    R.id.imgAuction);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(
                    R.id.tvCategory);
            tvBid = itemView.findViewById(R.id.tvBid);
            tvEndTime = itemView.findViewById(
                    R.id.tvEndTime);
            tvStatus = itemView.findViewById(
                    R.id.tvStatus);
        }
    }
}