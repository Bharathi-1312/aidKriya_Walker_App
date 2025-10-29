package com.example.walker;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class LocationHandler implements LocationListener {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 101;
    private static final long MIN_TIME = 1000; // 1 second
    private static final float MIN_DISTANCE = 10; // 10 meters
    private static final long LOCATION_TIMEOUT = 10000; // 10 seconds
    private static final float MIN_ACCURACY = 50; // 50 meters
    private static final long MAX_LOCATION_AGE = 60 * 1000; // 1 minute

    private Activity currentActivity;
    private LocationManager locationManager;
    private static LocationHandler instance;
    private Handler timeoutHandler;
    private Runnable timeoutRunnable;

    private LocationHandler(Activity activity) {
        this.currentActivity = activity;
        this.locationManager = (LocationManager) activity.getSystemService(Activity.LOCATION_SERVICE);
        this.timeoutHandler = new Handler(Looper.getMainLooper());
    }

    public static LocationHandler getInstance(Activity activity) {
        if (instance == null || instance.currentActivity != activity) {
            instance = new LocationHandler(activity);
        }
        return instance;
    }

    public void showCurrentLocation() {
        // Check if location services are enabled
        boolean isGPSEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        if (!isGPSEnabled && !isNetworkEnabled) {
            showToast("Please enable location services (High accuracy recommended)");
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            currentActivity.startActivity(intent);
            return;
        }

        // Check for location permissions
        if (ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(currentActivity,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        // Try last known location first
        Location lastLocation = getLastKnownLocation();
        if (isValidLocation(lastLocation)) {
            openMapWithLocation(lastLocation);
        } else {
            // Request fresh location
            requestFreshLocation();
        }
    }

    private Location getLastKnownLocation() {
        Location location = null;
        try {
            if (ActivityCompat.checkSelfPermission(currentActivity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                // Prioritize GPS for accuracy
                location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (location == null || !isValidLocation(location)) {
                    location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return location;
    }

    private boolean isValidLocation(Location location) {
        if (location == null) return false;
        // Check if location is recent and accurate
        long timeDelta = System.currentTimeMillis() - location.getTime();
        boolean isRecent = timeDelta <= MAX_LOCATION_AGE;
        boolean isAccurate = !location.hasAccuracy() || location.getAccuracy() <= MIN_ACCURACY;
        return isRecent && isAccurate;
    }

    private void requestFreshLocation() {
        try {
            if (ActivityCompat.checkSelfPermission(currentActivity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                // Request updates from GPS first, then Network
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, MIN_TIME, MIN_DISTANCE, this);
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, MIN_TIME, MIN_DISTANCE, this);
                showToast("Fetching accurate location...");

                // Set timeout to stop updates if no good location is found
                timeoutRunnable = () -> {
                    locationManager.removeUpdates(this);
                    showToast("Could not get accurate location. Try again or check GPS settings.");
                };
                timeoutHandler.postDelayed(timeoutRunnable, LOCATION_TIMEOUT);
            }
        } catch (Exception e) {
            showToast("Unable to request location");
            e.printStackTrace();
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        if (isValidLocation(location)) {
            // Got a good location, stop updates and open map
            locationManager.removeUpdates(this);
            timeoutHandler.removeCallbacks(timeoutRunnable);
            openMapWithLocation(location);
        }
        // Keep listening until we get an accurate location or timeout
    }

    private void openMapWithLocation(Location location) {
        if (location != null) {
            String latLong = location.getLatitude() + "," + location.getLongitude();
            Uri gmmIntentUri = Uri.parse("geo:" + latLong + "?q=" + latLong + "(My+Location)");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            try {
                currentActivity.startActivity(mapIntent);
            } catch (Exception e) {
                // Fallback to browser
                Uri uri = Uri.parse("https://www.google.com/maps/@" + latLong + ",15z");
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, uri);
                try {
                    currentActivity.startActivity(browserIntent);
                    showToast("Opening in browser (Google Maps app not found)");
                } catch (Exception browserEx) {
                    showToast("No browser found");
                }
            }
        } else {
            showToast("Could not get current location");
        }
    }

    @Override
    public void onProviderEnabled(String provider) {
        showToast("Location provider enabled: " + provider);
    }

    @Override
    public void onProviderDisabled(String provider) {
        showToast("Please enable GPS/Location services for better accuracy");
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {}

    private void showToast(String message) {
        Toast.makeText(currentActivity, message, Toast.LENGTH_SHORT).show();
    }

    public static void handlePermissionResult(Activity activity, int requestCode, int[] grantResults) {
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            LocationHandler.getInstance(activity).showCurrentLocation();
        } else {
            Toast.makeText(activity, "Location permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    public void stopLocationUpdates() {
        locationManager.removeUpdates(this);
        timeoutHandler.removeCallbacks(timeoutRunnable);
    }
}