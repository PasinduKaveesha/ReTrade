package lk.jiat.v1.retradeadmin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import lk.jiat.v1.retradeadmin.R;
import lk.jiat.v1.retradeadmin.model.Payment;

public class PaymentAdapter extends
        RecyclerView.Adapter<PaymentAdapter.ViewHolder> {

    private List<Payment> list;
    private Context context;
    private OnMarkPaidListener listener;

    public interface OnMarkPaidListener {
        void onMarkPaid(Payment payment);
    }

    public PaymentAdapter(Context context,
                          List<Payment> list,
                          OnMarkPaidListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_payment_admin,
                        parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {
        Payment payment = list.get(position);
        NumberFormat formatter =
                NumberFormat.getNumberInstance(Locale.US);

        holder.tvOrderId.setText(
                payment.getOrderId() != null ?
                        payment.getOrderId() : "N/A");
        

        String displayUser = (payment.getUserName() != null && !payment.getUserName().isEmpty()) 
                ? payment.getUserName() 
                : "ID: " + payment.getUserId();
        holder.tvUserId.setText("User: " + displayUser);

        holder.tvType.setText(
                "Type: " + payment.getType());
        holder.tvTimestamp.setText(
                payment.getTimestamp() != null ?
                        payment.getTimestamp() : "");
        holder.tvAmount.setText(
                "LKR " + formatter.format(
                        payment.getAmount()));

        String status = payment.getStatus();
        holder.tvStatus.setText(status);

        if ("paid".equals(status)) {
            holder.tvStatus.setTextColor(0xFF4CAF50);
            holder.btnMarkPaid.setVisibility(View.GONE);
        } else if ("cash_pending".equals(status)) {
            holder.tvStatus.setTextColor(0xFFFF9800);
            holder.tvStatus.setText("Cash Pending");
            holder.btnMarkPaid.setVisibility(View.VISIBLE);
            holder.btnMarkPaid.setOnClickListener(v ->
                    listener.onMarkPaid(payment));
        } else {
            holder.tvStatus.setTextColor(0xFFE53935);
            holder.btnMarkPaid.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvUserId, tvType,
                tvTimestamp, tvAmount, tvStatus;
        MaterialButton btnMarkPaid;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(
                    R.id.tvOrderId);
            tvUserId = itemView.findViewById(
                    R.id.tvUserId);
            tvType = itemView.findViewById(R.id.tvType);
            tvTimestamp = itemView.findViewById(
                    R.id.tvTimestamp);
            tvAmount = itemView.findViewById(
                    R.id.tvAmount);
            tvStatus = itemView.findViewById(
                    R.id.tvStatus);
            btnMarkPaid = itemView.findViewById(
                    R.id.btnMarkPaid);
        }
    }
}