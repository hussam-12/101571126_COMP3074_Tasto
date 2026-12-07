package ca.gbc.comp3074.mtatri.tasto.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String,
    val phone: String,
    val tags: String,
    val description: String,
    val rating: Int,
    val latitude: Double,
    val longitude: Double
) : Serializable