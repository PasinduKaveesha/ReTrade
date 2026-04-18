package lk.jiat.v1.retradeadmin.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import lk.jiat.v1.retradeadmin.adapter.UserAdapter;
import lk.jiat.v1.retradeadmin.databinding.FragmentUsersBinding;
import lk.jiat.v1.retradeadmin.model.User;

public class UsersFragment extends Fragment {

    private static final String TAG = "UsersFragment";
    private FragmentUsersBinding binding;
    private UserAdapter adapter;
    private List<User> userList = new ArrayList<>();
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentUsersBinding.inflate(
                inflater, container, false);
        db = FirebaseFirestore.getInstance();

        binding.recyclerUsers.setLayoutManager(
                new LinearLayoutManager(getContext()));

        adapter = new UserAdapter(
                getContext(), userList);
        binding.recyclerUsers.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(
                this::loadUsers);

        loadUsers();

        return binding.getRoot();
    }

    private void loadUsers() {
        if (binding == null) return;
        binding.swipeRefresh.setRefreshing(true);
        
        db.collection("users")
                .whereEqualTo("role", "client")
                .get()
                .addOnCompleteListener(task -> {
                    if (binding == null) return;
                    binding.swipeRefresh.setRefreshing(false);
                    
                    if (task.isSuccessful()) {
                        userList.clear();
                        if (task.getResult() != null) {
                            for (QueryDocumentSnapshot doc : task.getResult()) {
                                User user = new User();
                                user.setUserId(doc.getString("userId"));
                                
                                if (user.getUserId() == null) {
                                    user.setUserId(doc.getId());
                                }

                                user.setName(doc.getString("name"));
                                user.setEmail(doc.getString("email"));
                                user.setMemberTag(doc.getString("memberTag"));
                                user.setMemberSince(doc.getString("memberSince"));
                                user.setPhone(doc.getString("phone"));
                                user.setRole(doc.getString("role"));
                                
                                Long activeBids = doc.getLong("activeBids");
                                user.setActiveBids(activeBids != null ? activeBids.intValue() : 0);
                                
                                Long wonAuctions = doc.getLong("wonAuctions");
                                user.setWonAuctions(wonAuctions != null ? wonAuctions.intValue() : 0);

                                userList.add(user);
                            }
                        }
                        
                        adapter.notifyDataSetChanged();
                        binding.tvUserCount.setText("Total Clients: " + userList.size());
                        
                        if (userList.isEmpty()) {
                            Toast.makeText(getContext(), "No clients found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getContext(),
                                "Failed to load users: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}