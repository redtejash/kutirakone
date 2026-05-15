package com.example.myapplication.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.databinding.ItemFabricScrapBinding
import com.example.myapplication.model.FabricScrap
import com.example.myapplication.model.MaterialType

class FabricScrapAdapter(
    private var scraps: List<FabricScrap>,
    private val onItemClick: (FabricScrap) -> Unit
) : RecyclerView.Adapter<FabricScrapAdapter.ScrapViewHolder>() {

    fun updateData(newScraps: List<FabricScrap>) {
        scraps = newScraps
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScrapViewHolder {
        val binding = ItemFabricScrapBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ScrapViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScrapViewHolder, position: Int) {
        holder.bind(scraps[position])
    }

    override fun getItemCount() = scraps.size

    inner class ScrapViewHolder(private val binding: ItemFabricScrapBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(scrap: FabricScrap) {
            binding.sizeText.text = "${scrap.sizeInMeters}m"
            binding.colorText.text = scrap.color
            binding.materialChip.text = scrap.materialType.name

            val chipColor = when (scrap.materialType) {
                MaterialType.SILK -> R.color.silk_color
                MaterialType.COTTON -> R.color.cotton_color
                MaterialType.WOOL -> R.color.wool_color
            }
            binding.materialChip.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(binding.root.context, chipColor))

            Glide.with(binding.root.context)
                .load(scrap.photoUri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.scrapImage)

            binding.root.setOnClickListener { onItemClick(scrap) }
        }
    }
}
