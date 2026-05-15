package com.example.myapplication.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.myapplication.R
import com.example.myapplication.adapter.FabricScrapAdapter
import com.example.myapplication.databinding.FragmentHomeBinding
import com.example.myapplication.viewmodel.MainViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: FabricScrapAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FabricScrapAdapter(emptyList()) { scrap ->
            val action = HomeFragmentDirections.actionHomeFragmentToScrapDetailFragment(scrap.id)
            findNavController().navigate(action)
        }

        binding.recyclerView.layoutManager = GridLayoutManager(context, 2)
        binding.recyclerView.adapter = adapter

        viewModel.scraps.observe(viewLifecycleOwner) { scraps ->
            adapter.updateData(scraps)
            if (scraps.isEmpty()) {
                // You might want to show a "No data" message here
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, "Error: $it", Toast.LENGTH_LONG).show()
            }
        }

        binding.filterChipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chip_silk -> "SILK"
                R.id.chip_cotton -> "COTTON"
                R.id.chip_wool -> "WOOL"
                else -> "All"
            }
            viewModel.loadScraps(if (filter == "All") null else filter)
        }

        viewModel.loadScraps()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
