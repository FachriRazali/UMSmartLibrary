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

/**
 * Single-activity host using Android Navigation Component and BottomNavigationView.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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
}
