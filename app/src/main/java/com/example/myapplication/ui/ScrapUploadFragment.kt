package com.example.myapplication.ui

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.myapplication.databinding.FragmentScrapUploadBinding
import com.example.myapplication.model.FabricScrap
import com.example.myapplication.model.MaterialType
import com.example.myapplication.viewmodel.MainViewModel

class ScrapUploadFragment : Fragment() {

    private var _binding: FragmentScrapUploadBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels()
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            selectedImageUri?.let { uri ->
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                binding.ivScrapPhoto.setImageBitmap(bitmap)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScrapUploadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val materials = MaterialType.values().map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, materials)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMaterial.adapter = adapter

        binding.btnPickPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
            pickImageLauncher.launch(intent)
        }

        binding.btnUpload.setOnClickListener {
            validateAndUpload()
        }
    }

    private fun validateAndUpload() {
        val size = binding.etSize.text.toString().toDoubleOrNull()
        val color = binding.etColor.text.toString()
        val material = MaterialType.valueOf(binding.spinnerMaterial.selectedItem.toString())
        val description = binding.etDescription.text.toString()

        if (selectedImageUri == null) {
            Toast.makeText(context, "Photo is required", Toast.LENGTH_SHORT).show()
            return
        }
        if (size == null) {
            binding.tilSize.error = "Enter fabric size"
            return
        } else {
            binding.tilSize.error = null
        }

        val scrap = FabricScrap(
            photoUri = selectedImageUri.toString(),
            sizeInMeters = size,
            materialType = material,
            color = color,
            description = description,
            latitude = 12.9716, // Default to Bangalore for demo
            longitude = 77.5946
        )

        viewModel.uploadScrap(scrap)
        Toast.makeText(context, "Uploading...", Toast.LENGTH_SHORT).show()
        findNavController().popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
