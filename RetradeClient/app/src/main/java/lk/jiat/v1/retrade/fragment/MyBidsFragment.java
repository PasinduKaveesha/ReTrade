package lk.jiat.v1.retrade.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import lk.jiat.v1.retrade.adapter.MyBidsPagerAdapter;
import lk.jiat.v1.retrade.databinding.FragmentMyBidsBinding;

public class MyBidsFragment extends Fragment {

    private FragmentMyBidsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentMyBidsBinding.inflate(
                inflater, container, false);

        MyBidsPagerAdapter pagerAdapter =
                new MyBidsPagerAdapter(
                        getChildFragmentManager(),
                        getLifecycle());

        binding.viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(
                binding.tabLayout,
                binding.viewPager,
                (tab, position) -> {
                    if (position == 0) {
                        tab.setText("Active Bids");
                    } else {
                        tab.setText("Won Auctions");
                    }
                }).attach();

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}