package com.example.myapplication.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.example.myapplication.databinding.BottomSheetDesignIdeasBinding
import com.example.myapplication.viewmodel.MainViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class DesignIdeasBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetDesignIdeasBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetDesignIdeasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val size = arguments?.getDouble(ARG_SIZE) ?: 0.0
        val material = arguments?.getString(ARG_MATERIAL) ?: ""

        binding.progressBar.visibility = View.VISIBLE
        viewModel.getDesignIdeas(size, material)

        viewModel.designIdeas.observe(viewLifecycleOwner) { ideas ->
            binding.progressBar.visibility = View.GONE
            binding.tvIdeasContent.text = ideas
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_SIZE = "size"
        private const val ARG_MATERIAL = "material"

        fun newInstance(size: Double, material: String): DesignIdeasBottomSheet {
            val fragment = DesignIdeasBottomSheet()
            val args = Bundle()
            args.putDouble(ARG_SIZE, size)
            args.putString(ARG_MATERIAL, material)
            fragment.arguments = args
            return fragment
        }
    }
}
