package ca.gbc.comp3074.mtatri.tasto

import android.location.Geocoder
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import ca.gbc.comp3074.mtatri.tasto.data.AppDatabase
import ca.gbc.comp3074.mtatri.tasto.data.Restaurant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class AddEditRestaurantActivity : AppCompatActivity() {
    private val db by lazy { AppDatabase.getDatabase(this) }
    private var existingRestaurant: Restaurant? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        @Suppress("DEPRECATION")
        existingRestaurant = intent.getSerializableExtra("RESTAURANT") as? Restaurant

        val etName = findViewById<EditText>(R.id.etName)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etTags = findViewById<EditText>(R.id.etTags)
        val etDesc = findViewById<EditText>(R.id.etDescription)
        val ratingBar = findViewById<RatingBar>(R.id.ratingBarInput)
        val btnSave = findViewById<Button>(R.id.btnSave)

        existingRestaurant?.let {
            etName.setText(it.name)
            etAddress.setText(it.address)
            etPhone.setText(it.phone)
            etTags.setText(it.tags)
            etDesc.setText(it.description)
            ratingBar.rating = it.rating.toFloat()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val address = etAddress.text.toString().trim()
            if (name.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Name and address are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val coords = getCoordinatesFromAddress(address)
                val restaurant = Restaurant(
                    id = existingRestaurant?.id ?: 0,
                    name = name,
                    address = address,
                    phone = etPhone.text.toString().trim(),
                    tags = etTags.text.toString().trim(),
                    description = etDesc.text.toString().trim(),
                    rating = ratingBar.rating.toInt().coerceIn(1, 5),
                    latitude = coords.first,
                    longitude = coords.second
                )

                if (existingRestaurant == null) {
                    db.restaurantDao().insert(restaurant)
                } else {
                    db.restaurantDao().update(restaurant)
                }
                finish()
            }
        }
    }

    private suspend fun getCoordinatesFromAddress(address: String): Pair<Double, Double> =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(this@AddEditRestaurantActivity, Locale.getDefault())
                @Suppress("DEPRECATION")
                val results = geocoder.getFromLocationName(address, 1)
                if (!results.isNullOrEmpty()) {
                    Pair(results[0].latitude, results[0].longitude)
                } else {
                    Pair(43.5890, -79.6441)
                }
            } catch (_: Exception) {
                Pair(43.5890, -79.6441)
            }
        }
}