package ca.gbc.comp3074.mtatri.tasto

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.RatingBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import ca.gbc.comp3074.mtatri.tasto.data.AppDatabase
import ca.gbc.comp3074.mtatri.tasto.data.Restaurant
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class RestaurantDetailActivity : AppCompatActivity() {
    private lateinit var restaurant: Restaurant
    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restaurant_detail)

        @Suppress("DEPRECATION")
        restaurant = intent.getSerializableExtra("RESTAURANT") as Restaurant

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDetails)
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<TextView>(R.id.tvDetailName).text = restaurant.name
        findViewById<RatingBar>(R.id.ratingBarDetail).rating = restaurant.rating.toFloat()
        findViewById<TextView>(R.id.tvDetailAddress).text = "Address: ${restaurant.address}"
        findViewById<TextView>(R.id.tvDetailPhone).apply {
            text = restaurant.phone
            setOnClickListener {
                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${restaurant.phone}"))
                startActivity(dialIntent)
            }
        }
        findViewById<TextView>(R.id.tvDetailTags).text = restaurant.tags
        findViewById<TextView>(R.id.tvDetailDesc).text = restaurant.description

        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapPreview) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            val location = LatLng(restaurant.latitude, restaurant.longitude)
            googleMap.addMarker(MarkerOptions().position(location).title(restaurant.name))
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))

            googleMap.setOnMapClickListener {
                val intent = Intent(this, FullScreenMapActivity::class.java)
                intent.putExtra("RESTAURANT", restaurant)
                startActivity(intent)
            }
        }

        findViewById<Button>(R.id.btnDirection).setOnClickListener {
            val gmmIntentUri = Uri.parse("google.navigation:q=${restaurant.latitude},${restaurant.longitude}")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            startActivity(mapIntent)
        }

        findViewById<Button>(R.id.btnShare).setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_SUBJECT, "Restaurant Recommendation: ${restaurant.name}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Check out ${restaurant.name} (${restaurant.rating}/5 stars)!\n" +
                            "Address: ${restaurant.address}\n" +
                            "Tags: ${restaurant.tags}\n" +
                            "Notes: ${restaurant.description}"
                )
            }
            startActivity(Intent.createChooser(emailIntent, "Share via Email"))
        }

        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            val intent = Intent(this, AddEditRestaurantActivity::class.java)
            intent.putExtra("RESTAURANT", restaurant)
            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Restaurant")
                .setMessage("Remove ${restaurant.name} from your guide?")
                .setPositiveButton("Delete") { _, _ ->
                    lifecycleScope.launch {
                        db.restaurantDao().delete(restaurant)
                        finish()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}