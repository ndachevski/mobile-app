package com.foodis.recipies.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

public final class NetworkUtils {   // one question does this device have internet right now every viewmodel calls this before firing a request to avoid wasting battery on a call we already know will fail NET_CAPABILITY_INTERNET means actaully connected to the internet and not just connected to a wifi access point with no internet behind it

    private NetworkUtils() {
    }// static only utility never instantiated

    public static boolean isOnline(Context context) {   // true if device has a validated internet connection
        ConnectivityManager cm =
                (ConnectivityManager) context.getApplicationContext()
                        .getSystemService(Context.CONNECTIVITY_SERVICE);// use application context so we dont accidentally leak an activity
        if (cm == null) {
            return false;// extremely unlikely but safer to treat as offline than crash
        }
        Network network = cm.getActiveNetwork();
        if (network == null) {
            return false;// no network at all airplane mode no sim and no wifi etc
        }
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);// capabilities can be null briefly during a network switch
    }
}
