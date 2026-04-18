package lk.jiat.v1.retrade.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import lk.jiat.v1.retrade.fragment.ActiveBidsFragment;
import lk.jiat.v1.retrade.fragment.WonAuctionsFragment;

public class MyBidsPagerAdapter
        extends FragmentStateAdapter {

    public MyBidsPagerAdapter(
            @NonNull FragmentManager fragmentManager,
            @NonNull Lifecycle lifecycle) {
        super(fragmentManager, lifecycle);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return new ActiveBidsFragment();
        } else {
            return new WonAuctionsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}