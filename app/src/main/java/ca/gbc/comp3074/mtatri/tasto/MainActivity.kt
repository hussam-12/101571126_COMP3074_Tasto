package ca.gbc.comp3074.mtatri.tasto

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ca.gbc.comp3074.mtatri.tasto.data.AppDatabase
import ca.gbc.comp3074.mtatri.tasto.data.Restaurant
import ca.gbc.comp3074.mtatri.tasto.databinding.ActivityMainBinding
import ca.gbc.comp3074.mtatri.tasto.databinding.ItemRestaurantBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class RestaurantAdapter(
    private var items: List<Restaurant>,
    private val onClick: (Restaurant) -> Unit
) : RecyclerView.Adapter<RestaurantAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemRestaurantBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRestaurantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvName.text = item.name
        holder.binding.ratingBarItem.rating = item.rating.toFloat()
        holder.binding.tvTags.text = item.tags
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<Restaurant>) {
        items = newItems
        notifyDataSetChanged()
    }
}

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: RestaurantAdapter
    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RestaurantAdapter(emptyList()) { restaurant ->
            val intent = Intent(this, RestaurantDetailActivity::class.java)
            intent.putExtra("RESTAURANT", restaurant)
            startActivity(intent)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        observeRestaurants("")

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                observeRestaurants(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.chipGroupTags.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip = checkedIds.firstOrNull()?.let { group.findViewById<Chip>(it) }
            val tag = chip?.text?.toString() ?: "All"
            observeRestaurants(if (tag == "All") "" else tag)
        }

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddEditRestaurantActivity::class.java))
        }
    }

    private fun observeRestaurants(query: String) {
        lifecycleScope.launch {
            val flow = if (query.isBlank()) {
                db.restaurantDao().getAllRestaurants()
            } else {
                db.restaurantDao().searchRestaurants(query)
            }
            flow.collect { list ->
                adapter.updateData(list)
            }
        }
    }
}