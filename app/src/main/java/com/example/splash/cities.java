package com.example.splash;

import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;
import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Locale;

import javax.net.ssl.HttpsURLConnection;

public class cities extends AppCompatActivity {

    private MapView map;                    // Main map view using osmdroid
    private Marker marker;                  // Marker that shows the selected property location
    private double selectedLat, selectedLng; // Currently selected latitude and longitude

    // Geographic bounds for Oman to restrict scrolling and taps to Oman only
    private static final BoundingBox OMAN_BOUNDS = new BoundingBox(26.5, 60.0, 16.5, 52.0);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize osmdroid configuration (must be called before setContentView)
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
        Configuration.getInstance().getAdditionalHttpRequestProperties().put("Accept-Language", "en");

        setContentView(R.layout.activity_cities);

        // Find the map view from layout
        map = findViewById(R.id.map);

        // Custom tile source for ESRI World Imagery (satellite view)
        XYTileSource esriSatellite = new XYTileSource("ESRI_Satellite",
                6, 18, 256, ".jpg", new String[]{
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/"}) {
            @Override
            public String getTileURLString(long pMapTileIndex) {
                int zoom = MapTileIndex.getZoom(pMapTileIndex);
                int x = MapTileIndex.getX(pMapTileIndex);
                int y = MapTileIndex.getY(pMapTileIndex);
                return getBaseUrl() + zoom + "/" + y + "/" + x;
            }
        };

        // Apply tile source and basic map settings
        map.setTileSource(esriSatellite);
        map.setMultiTouchControls(true);         // Enable pinch-to-zoom
        map.setBuiltInZoomControls(true);        // Show built-in zoom buttons
        map.setScrollableAreaLimitDouble(OMAN_BOUNDS);  // Restrict scrolling outside Oman bounds
        map.setMinZoomLevel(6.0);                // Minimum zoom level
        map.setMaxZoomLevel(18.0);               // Maximum zoom level
        map.setMapOrientation(0.0f);             // Normal orientation (no rotation)

        // Find buttons from layout
        Button btnSave = findViewById(R.id.btnSave);
        Button btnLogout = findViewById(R.id.btnLogout);

        // Logout button: show toast, go to SplashActivity, and finish current activity
        btnLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(cities.this, SplashActivity.class));
            finish();
        });

        // Save button: show toast with selected coordinates (currently only displays, no actual save)
        btnSave.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Property location saved\n" +
                            "Latitude: " + String.format("%.6f", selectedLat) + "\n" +
                            "Longitude: " + String.format("%.6f", selectedLng),
                    Toast.LENGTH_LONG).show();
        });

        // Default location centered on Muscat
        GeoPoint targetLocation = new GeoPoint(23.5859, 58.4059);
        double zoomLevel = 11.0;

        // Retrieve governorate and property title passed via Intent
        String governorate = getIntent().getStringExtra("gov");
        String propertyTitle = getIntent().getStringExtra("title");

        // If a governorate was provided, move map to its center
        if (governorate != null && !governorate.trim().isEmpty()) {
            governorate = governorate.trim().toLowerCase();  // Clean and normalize
            boolean found = true;

            switch (governorate) {
                case "muscat":
                    targetLocation = new GeoPoint(23.5859, 58.4059); zoomLevel = 11;
                    Toast.makeText(this, "Moved to Muscat", Toast.LENGTH_SHORT).show(); break;
                case "dhofar":
                    targetLocation = new GeoPoint(17.0190, 54.0920); zoomLevel = 10;
                    Toast.makeText(this, "Moved to Dhofar", Toast.LENGTH_SHORT).show(); break;
                case "musandam":
                    targetLocation = new GeoPoint(25.9954, 56.3456); zoomLevel = 10;
                    Toast.makeText(this, "Moved to Musandam", Toast.LENGTH_SHORT).show(); break;
                case "al buraimi":
                case "buraimi":
                    targetLocation = new GeoPoint(24.2510, 55.7930); zoomLevel = 11;
                    Toast.makeText(this, "Moved to Al Buraimi", Toast.LENGTH_SHORT).show(); break;
                case "ad dakhiliyah":
                case "dakhiliyah":
                    targetLocation = new GeoPoint(22.9147, 57.5358); zoomLevel = 10;
                    Toast.makeText(this, "Moved to Ad Dakhiliyah", Toast.LENGTH_SHORT).show(); break;
                case "north al batinah":
                case "north batinah":
                    targetLocation = new GeoPoint(24.3500, 56.7000); zoomLevel = 10;
                    Toast.makeText(this, "Moved to North Al Batinah", Toast.LENGTH_SHORT).show(); break;
                case "south al batinah":
                case "south batinah":
                    targetLocation = new GeoPoint(23.3900, 57.5900); zoomLevel = 10;
                    Toast.makeText(this, "Moved to South Al Batinah", Toast.LENGTH_SHORT).show(); break;
                case "north ash sharqiyah":
                case "north sharqiyah":
                    targetLocation = new GeoPoint(22.8840, 58.5290); zoomLevel = 10;
                    Toast.makeText(this, "Moved to North Ash Sharqiyah", Toast.LENGTH_SHORT).show(); break;
                case "south ash sharqiyah":
                case "south sharqiyah":
                    targetLocation = new GeoPoint(22.3030, 59.5160); zoomLevel = 10;
                    Toast.makeText(this, "Moved to South Ash Sharqiyah", Toast.LENGTH_SHORT).show(); break;
                case "ad dhahirah":
                case "dhahirah":
                    targetLocation = new GeoPoint(23.2167, 56.5167); zoomLevel = 10;
                    Toast.makeText(this, "Moved to Ad Dhahirah", Toast.LENGTH_SHORT).show(); break;
                case "al wusta":
                case "wusta":
                    targetLocation = new GeoPoint(20.5667, 57.4333); zoomLevel = 9;
                    Toast.makeText(this, "Moved to Al Wusta", Toast.LENGTH_SHORT).show(); break;
                default:
                    found = false;
                    Toast.makeText(this, "Unknown governorate: '" + governorate + "'. Showing Muscat.", Toast.LENGTH_LONG).show();
            }

            if (!found) {
                targetLocation = new GeoPoint(23.5859, 58.4059); zoomLevel = 11;
            }
        } else {
            Toast.makeText(this, "No governorate selected. Showing Muscat.", Toast.LENGTH_SHORT).show();
        }

        // Animate map to target location with appropriate zoom
        IMapController controller = map.getController();
        controller.setZoom(zoomLevel);
        controller.animateTo(targetLocation);

        // Create and configure the marker
        marker = new Marker(map);
        marker.setPosition(targetLocation);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(propertyTitle != null && !propertyTitle.isEmpty() ? propertyTitle : "Property Location");
        marker.setSnippet("Drag or tap to select location");
        marker.setDraggable(true);
        map.getOverlays().add(marker);

        // Initialize selected coordinates
        selectedLat = targetLocation.getLatitude();
        selectedLng = targetLocation.getLongitude();

        // Handle marker drag end
        marker.setOnMarkerDragListener(new Marker.OnMarkerDragListener() {
            @Override public void onMarkerDragStart(Marker m) {}
            @Override public void onMarkerDrag(Marker m) {}
            @Override public void onMarkerDragEnd(Marker m) {
                updateLocation(m.getPosition());
            }
        });

        // Handle single tap on map
        MapEventsOverlay eventsOverlay = new MapEventsOverlay(new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                if (!OMAN_BOUNDS.contains(p)) {
                    Toast.makeText(cities.this, "Select location inside Oman only", Toast.LENGTH_SHORT).show();
                    return true;
                }
                marker.setPosition(p);
                updateLocation(p);
                return true;
            }
            @Override
            public boolean longPressHelper(GeoPoint p) { return false; }
        });
        map.getOverlays().add(0, eventsOverlay);

        // Initial address fetch for default location
        updateLocation(targetLocation);
        map.invalidate();
    }

    // Update selected coordinates and fetch reverse geocoding address
    private void updateLocation(GeoPoint point) {
        selectedLat = point.getLatitude();
        selectedLng = point.getLongitude();
        fetchAddress(selectedLat, selectedLng);
    }

    // Perform reverse geocoding using Nominatim to get human-readable address
    private void fetchAddress(double lat, double lng) {
        new Thread(() -> {
            try {
                String urlStr = String.format(Locale.US,
                        "https://nominatim.openstreetmap.org/reverse?format=json&lat=%.6f&lon=%.6f&zoom=18&addressdetails=1&accept-language=en",
                        lat, lng);
                URL url = new URL(urlStr);
                HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "RealTrackLand/1.0");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(sb.toString());
                JSONObject address = json.optJSONObject("address");
                String city = address != null ? address.optString("city",
                        address.optString("town",
                                address.optString("village", "Oman"))) : "Oman";
                String fullAddress = json.optString("display_name", "Unknown location");

                runOnUiThread(() -> {
                    marker.setTitle(city);
                    marker.setSnippet(fullAddress);
                    marker.showInfoWindow();
                    map.invalidate();
                });
            } catch (Exception e) {
                Log.e("ReverseGeocode", "Error: " + e.getMessage());
                runOnUiThread(() -> {
                    marker.setTitle("Lat: " + String.format("%.5f", lat));
                    marker.setSnippet("Lng: " + String.format("%.5f", lng));
                    marker.showInfoWindow();
                });
            }
        }).start();
    }

    // Resume map rendering when activity resumes
    @Override
    public void onResume() {
        super.onResume();
        map.onResume();
    }

    // Pause map rendering when activity pauses
    @Override
    public void onPause() {
        super.onPause();
        map.onPause();
    }
}