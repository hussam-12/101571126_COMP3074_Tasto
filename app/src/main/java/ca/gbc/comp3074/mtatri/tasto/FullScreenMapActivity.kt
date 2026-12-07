package ca.gbc.comp3074.mtatri.tasto

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ca.gbc.comp3074.mtatri.tasto.data.Restaurant
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class FullScreenMapActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val fragment = SupportMapFragment.newInstance()
        supportFragmentManager.beginTransaction()
            .replace(android.R.id.content, fragment)
            .commit()

        @Suppress("DEPRECATION")
        val restaurant = intent.getSerializableExtra("RESTAURANT") as Restaurant

        fragment.getMapAsync { googleMap ->
            val location = LatLng(restaurant.latitude, restaurant.longitude)
            googleMap.addMarker(
                MarkerOptions()
                    .position(location)
                    .title(restaurant.name)
                    .snippet(restaurant.address)
            )
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 16f))
            googleMap.uiSettings.isZoomControlsEnabled = true
        }
    }
}