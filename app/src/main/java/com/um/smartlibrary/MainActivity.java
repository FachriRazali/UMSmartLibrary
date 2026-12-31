package com.um.smartlibrary;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.firebase.auth.FirebaseAuth;
import com.um.smartlibrary.databinding.ActivityMainBinding;
import com.um.smartlibrary.utils.NetworkMonitor;

/**
 * Single-activity host using Android Navigation Component, BottomNavigationView,
 * and a live global offline banner backed by {@link NetworkMonitor}.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;
    private NetworkMonitor networkMonitor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        networkMonitor = new NetworkMonitor(this, this::updateOfflineBanner);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) {
            return;
        }
        navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            boolean isAuthScreen = id == R.id.loginFragment
                    || id == R.id.registerFragment
                    || id == R.id.forgotPasswordFragment;
            int visibility = isAuthScreen ? View.GONE : View.VISIBLE;
            binding.bottomNavigation.setVisibility(visibility);
            binding.bottomNavDivider.setVisibility(visibility);
        });

        // If student is already authenticated, jump directly to Occupancy Dashboard.
        if (savedInstanceState == null && FirebaseAuth.getInstance().getCurrentUser() != null) {
            NavOptions options = new NavOptions.Builder()
                    .setPopUpTo(R.id.loginFragment, true)
                    .build();
            navController.navigate(R.id.dashboardFragment, null, options);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (networkMonitor != null) {
            networkMonitor.start();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (networkMonitor != null) {
            networkMonitor.stop();
        }
    }

    private void updateOfflineBanner(boolean isOnline) {
        if (binding == null) return;
        int visibility = isOnline ? View.GONE : View.VISIBLE;
        binding.tvOfflineBanner.setVisibility(visibility);
        binding.offlineBannerDivider.setVisibility(visibility);
    }
}
