package com.example.myapplication.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentScrapDetailBinding
import com.example.myapplication.model.MaterialType
import com.example.myapplication.model.SwapStatus
import com.example.myapplication.viewmodel.MainViewModel

class ScrapDetailFragment : Fragment() {

    private var _binding: FragmentScrapDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels()
    private val args: ScrapDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScrapDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val scrapId = args.scrapId
        Log.d("ScrapDetail", "Loading details for ID: $scrapId")
        
        viewModel.setSelectedScrap(scrapId)

        viewModel.selectedScrap.observe(viewLifecycleOwner) { scrap ->
            if (scrap == null) {
                Log.d("ScrapDetail", "No scrap data found for ID: $scrapId")
                return@observe
            }

            Log.d("ScrapDetail", "Displaying details for: ${scrap.materialType}")
            
            binding.apply {
                tvDetailMaterial.text = scrap.materialType.name
                tvDetailSize.text = "Size: ${scrap.sizeInMeters}m"
                tvDetailColor.text = "Color: ${scrap.color}"
                binding.tvDetailDescription.text = scrap.description
                
                // Set background color for material badge
                val materialColor = when (scrap.materialType) {
                    MaterialType.SILK -> R.color.silk_color
                    MaterialType.COTTON -> R.color.cotton_color
                    MaterialType.WOOL -> R.color.wool_color
                }
                tvDetailMaterial.setBackgroundColor(ContextCompat.getColor(requireContext(), materialColor))

                tvStatusBadge.text = scrap.swapStatus.name
                val badgeColor = when (scrap.swapStatus) {
                    SwapStatus.PENDING -> R.color.pending_color
                    SwapStatus.ACCEPTED -> R.color.accepted_color
                    SwapStatus.DECLINED -> R.color.declined_color
                }
                tvStatusBadge.setBackgroundColor(ContextCompat.getColor(requireContext(), badgeColor))

                Glide.with(this@ScrapDetailFragment)
                    .load(scrap.photoUri)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(ivDetailPhoto)

                btnRequestTrade.setOnClickListener {
                    viewModel.requestTrade(scrap.id, "current_user_id")
                    Toast.makeText(context, "Trade request sent!", Toast.LENGTH_SHORT).show()
                }

                btnGetIdeas.setOnClickListener {
                    val bottomSheet = DesignIdeasBottomSheet.newInstance(scrap.sizeInMeters, scrap.materialType.name)
                    bottomSheet.show(childFragmentManager, "DesignIdeasBottomSheet")
                }
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Log.e("ScrapDetail", "Error loading details: $it")
                Toast.makeText(context, "Error: $it", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
