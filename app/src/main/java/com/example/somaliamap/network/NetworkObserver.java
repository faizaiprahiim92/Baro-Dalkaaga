package com.example.somaliamap.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

public class NetworkObserver {
    private static final String TAG = "NetworkObserver";
    public interface NetworkChangeListener {
        void onNetworkChanged(boolean isConnected);
    }

    private final Context context;
    private final ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;
    private NetworkChangeListener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isConnected = false;
    private boolean isObserving = false;

    public NetworkObserver(Context context) {
        this.context = context.getApplicationContext();
        this.connectivityManager = (ConnectivityManager) this.context.getSystemService(Context.CONNECTIVITY_SERVICE);
        this.isConnected = checkInitialConnection();
    }

    public boolean isConnected() {
        return isConnected;
    }

    private boolean checkInitialConnection() {
        if (connectivityManager == null) return false;

        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) return false;

        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        return hasValidatedInternet(capabilities);
    }

    private boolean hasValidatedInternet(NetworkCapabilities capabilities) {
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    public void startObserving(NetworkChangeListener listener) {
        this.listener = listener;
        if (connectivityManager == null) return;

        if (isObserving) {
            notifyListener(isConnected);
            return;
        }

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                Log.d(TAG, "Network available: " + network);
                updateConnectionState(checkInitialConnection());
            }

            @Override
            public void onLost(Network network) {
                Log.d(TAG, "Network lost: " + network);
                updateConnectionState(false);
            }

            @Override
            public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
                boolean validated = hasValidatedInternet(capabilities);
                Log.d(TAG, "Network capabilities changed: validated=" + validated);
                updateConnectionState(validated);
            }
        };

        try {
            connectivityManager.registerDefaultNetworkCallback(networkCallback);
            isObserving = true;
            Log.d(TAG, "Started observing default network");
        } catch (Exception e) {
            Log.e(TAG, "Failed to register network callback", e);
            e.printStackTrace();
        }

        // Trigger initial state
        updateConnectionState(checkInitialConnection());
    }

    private void updateConnectionState(boolean connected) {
        if (isConnected == connected) return;
        isConnected = connected;
        notifyListener(connected);
    }

    public void stopObserving() {
        if (connectivityManager != null && networkCallback != null) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        networkCallback = null;
        isObserving = false;
        this.listener = null;
    }

    private void notifyListener(final boolean connected) {
        if (listener != null) {
            mainHandler.post(() -> {
                if (listener != null) {
                    listener.onNetworkChanged(connected);
                }
            });
        }
    }
}
