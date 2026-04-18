package lk.jiat.v1.retrade.fragment;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import lk.jiat.v1.retrade.R;
import lk.jiat.v1.retrade.adapter.AuctionAdapter;
import lk.jiat.v1.retrade.databinding.FragmentWatchListBinding;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.netowrk.RetrofitClient;
import lk.jiat.v1.retrade.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WatchlistFragment extends Fragment {

    private FragmentWatchListBinding binding;
    private AuctionAdapter adapter;
    private List<Auction> watchlist = new ArrayList<>();
    private SessionManager sessionManager;

    private final ColorDrawable deleteBackground = new ColorDrawable(Color.parseColor("#E53935"));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentWatchListBinding.inflate(inflater, container, false);
        sessionManager = new SessionManager(requireContext());

        binding.recyclerWatchlist.setLayoutManager(
                new LinearLayoutManager(getContext()));

        adapter = new AuctionAdapter(getContext(), watchlist, auction -> {
            ProductDetailFragment fragment = new ProductDetailFragment();
            Bundle bundle = new Bundle();
            bundle.putString("itemId", auction.getItemId());
            fragment.setArguments(bundle);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .addToBackStack(null)
                    .commit();
        });
        binding.recyclerWatchlist.setAdapter(adapter);

        setupSwipeToDelete();

        binding.watchlistToolbar.setNavigationOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        loadWatchlist();
        return binding.getRoot();
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                Auction auction = watchlist.get(position);
                removeFromWatchlist(auction, position);
            }

            @Override
            public void onChildDraw(@NonNull Canvas c,
                                    @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY,
                                    int actionState, boolean isCurrentlyActive) {

                View itemView = viewHolder.itemView;

                if (dX < 0) {
                    deleteBackground.setBounds(
                            itemView.getRight() + (int) dX,
                            itemView.getTop(),
                            itemView.getRight(),
                            itemView.getBottom()
                    );
                    deleteBackground.draw(c);
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        }).attachToRecyclerView(binding.recyclerWatchlist);
    }

    private void removeFromWatchlist(Auction auction, int position) {
        String userId = sessionManager.getUserId();
        RetrofitClient.getApiService()
                .removeFromWatchlist(userId, auction.getItemId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (binding == null) return;

                        watchlist.remove(position);
                        adapter.notifyItemRemoved(position);

                        Toast.makeText(getContext(), "Removed from watchlist", Toast.LENGTH_SHORT).show();

                        if (watchlist.isEmpty()) {
                            binding.layoutEmpty.setVisibility(View.VISIBLE);
                            binding.recyclerWatchlist.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        if (binding == null) return;
                        adapter.notifyItemChanged(position);
                        Toast.makeText(getContext(), "Failed to remove", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadWatchlist() {
        String userId = sessionManager.getUserId();
        if (userId == null) return;

        binding.progressWatchlist.setVisibility(View.VISIBLE);
        binding.recyclerWatchlist.setVisibility(View.GONE);
        binding.layoutEmpty.setVisibility(View.GONE);

        RetrofitClient.getApiService().getWatchlist(userId)
                .enqueue(new Callback<List<Auction>>() {
                    @Override
                    public void onResponse(Call<List<Auction>> call, Response<List<Auction>> response) {
                        if (binding == null) return;
                        binding.progressWatchlist.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            watchlist.clear();
                            watchlist.addAll(response.body());
                            adapter.notifyDataSetChanged();

                            if (watchlist.isEmpty()) {
                                binding.layoutEmpty.setVisibility(View.VISIBLE);
                            } else {
                                binding.recyclerWatchlist.setVisibility(View.VISIBLE);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Auction>> call, Throwable t) {
                        if (binding == null) return;
                        binding.progressWatchlist.setVisibility(View.GONE);
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                        Toast.makeText(getContext(), "Failed to load watchlist", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (adapter != null) adapter.cancelAllTimers();
        binding = null;
    }
}