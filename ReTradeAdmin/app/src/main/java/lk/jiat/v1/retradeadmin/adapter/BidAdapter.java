package lk.jiat.v1.retradeadmin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import lk.jiat.v1.retradeadmin.R;
import lk.jiat.v1.retradeadmin.model.Bid;

public class BidAdapter extends
        RecyclerView.Adapter<BidAdapter.ViewHolder> {

    private List<Bid> list;
    private Context context;

    public BidAdapter(Context context, List<Bid> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_bid_admin,
                        parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {
        Bid bid = list.get(position);
        NumberFormat formatter =
                NumberFormat.getNumberInstance(Locale.US);

        holder.tvUserId.setText(
                "User: " + bid.getUserId());
        holder.tvAmount.setText(
                "LKR " + formatter.format(bid.getAmount()));
        holder.tvTimestamp.setText(
                bid.getTimestamp() != null ?
                        bid.getTimestamp() : "");


        if (position == 0) {
            holder.tvUserId.setTextColor(0xFF8F4C38);
            holder.tvAmount.setTextColor(0xFF8F4C38);
        } else {
            holder.tvUserId.setTextColor(0xFF1A110F);
            holder.tvAmount.setTextColor(0xFF85736E);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {
        TextView tvUserId, tvAmount, tvTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserId = itemView.findViewById(
                    R.id.tvUserId);
            tvAmount = itemView.findViewById(
                    R.id.tvAmount);
            tvTimestamp = itemView.findViewById(
                    R.id.tvTimestamp);
        }
    }
}