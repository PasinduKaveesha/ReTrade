package lk.jiat.v1.retradeadmin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import lk.jiat.v1.retradeadmin.R;
import lk.jiat.v1.retradeadmin.model.User;

public class UserAdapter extends
        RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private List<User> list;
    private Context context;

    public UserAdapter(Context context,
                       List<User> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_user_admin,
                        parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {
        User user = list.get(position);

        holder.tvName.setText(
                user.getName() != null ?
                        user.getName() : "Unknown");
        holder.tvUserId.setText(
                user.getUserId() != null ?
                        "ID: " + user.getUserId() : "ID: N/A");
        holder.tvEmail.setText(
                user.getEmail() != null ?
                        user.getEmail() : "");
        holder.tvPhone.setText(
                user.getPhone() != null ?
                        user.getPhone() : "");
        holder.tvMemberTag.setText(
                user.getMemberTag() != null ?
                        user.getMemberTag() : "#RT-00000");
        holder.tvMemberSince.setText(
                "Since " + (user.getMemberSince() != null ?
                        user.getMemberSince() : "N/A"));


        String initials = getInitials(user.getName());
        holder.tvInitials.setText(initials);
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split(" ");
        if (parts.length >= 2) {
            return (String.valueOf(parts[0].charAt(0))
                    + String.valueOf(parts[1].charAt(0)))
                    .toUpperCase();
        }
        return String.valueOf(
                parts[0].charAt(0)).toUpperCase();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {
        TextView tvInitials, tvName, tvUserId, tvEmail,
                tvPhone, tvMemberTag, tvMemberSince;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(
                    R.id.tvInitials);
            tvName = itemView.findViewById(R.id.tvName);
            tvUserId = itemView.findViewById(R.id.tvUserId);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvMemberTag = itemView.findViewById(
                    R.id.tvMemberTag);
            tvMemberSince = itemView.findViewById(
                    R.id.tvMemberSince);
        }
    }
}