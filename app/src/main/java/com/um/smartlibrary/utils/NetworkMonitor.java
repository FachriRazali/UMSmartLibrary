package com.um.smartlibrary.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

/**
 * Monitors real-time network connectivity using {@link ConnectivityManager.NetworkCallback}
 * (API 24+) and dispatches changes on the main thread.
 */
public class NetworkMonitor {

    public interface ConnectivityListener {
        void onConnectivityChanged(boolean isOnline);
    }

    private final ConnectivityManager connectivityManager;
    private final ConnectivityListener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean registered = false;

    private final ConnectivityManager.NetworkCallback networkCallback =
            new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    notifyOnMain(true);
                }

                @Override
                public void onLost(@NonNull Network network) {
                    notifyOnMain(isCurrentlyOnline());
                }

                @Override
                public void onUnavailable() {
                    notifyOnMain(false);
                }

                @Override
                public void onCapabilitiesChanged(@NonNull Network network,
                                                  @NonNull NetworkCapabilities caps) {
                    boolean hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                    notifyOnMain(hasInternet);
                }
            };

    public NetworkMonitor(Context context, ConnectivityListener listener) {
        this.connectivityManager = (ConnectivityManager) context.getApplicationContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        this.listener = listener;
    }

    public void start() {
        notifyOnMain(isCurrentlyOnline());
        if (connectivityManager != null && !registered) {
            try {
                connectivityManager.registerDefaultNetworkCallback(networkCallback);
                registered = true;
            } catch (Exception e) {
                // Keep initial connectivity state if callback cannot be registered.
            }
        }
    }

    public void stop() {
        if (connectivityManager != null && registered) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (Exception e) {
                // Ignore if already unregistered.
            }
            registered = false;
        }
    }

    public boolean isCurrentlyOnline() {
        return isOnline(connectivityManager);
    }

    public static boolean isOnline(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getApplicationContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        return isOnline(cm);
    }

    private static boolean isOnline(ConnectivityManager cm) {
        if (cm == null) return false;
        Network active = cm.getActiveNetwork();
        if (active == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(active);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void notifyOnMain(boolean online) {
        mainHandler.post(() -> {
            if (listener != null) {
                listener.onConnectivityChanged(online);
            }
        });
    }
}
