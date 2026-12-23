package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.fixpc.FixPcApplication
import com.example.fixpc.R
import com.example.fixpc.model.ComputerProfile
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class ComputerProfileFragment : Fragment() {

    private val viewModel: FixPcViewModel by viewModels {
        val app = requireActivity().application as FixPcApplication
        FixPcViewModelFactory(
            app.knowledgeRepository,
            app.historyRepository,
            app.aiRepository,
            app.computerProfileRepository,
            app.favoritesRepository
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_computer_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        val etCpu = view.findViewById<TextInputEditText>(R.id.et_cpu)
        val etGpu = view.findViewById<TextInputEditText>(R.id.et_gpu)
        val etRam = view.findViewById<TextInputEditText>(R.id.et_ram)
        val actvOs = view.findViewById<AutoCompleteTextView>(R.id.actv_os)
        val actvStorageType = view.findViewById<AutoCompleteTextView>(R.id.actv_storage_type)
        val etStorageCapacity = view.findViewById<TextInputEditText>(R.id.et_storage_capacity)
        val btnSave = view.findViewById<Button>(R.id.btn_save_profile)
        val btnClear = view.findViewById<Button>(R.id.btn_clear_profile)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Setup Dropdowns
        val osOptions = arrayOf("Windows 11", "Windows 10", "Windows 8.1", "Windows 7", "Другая")
        val osAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, osOptions)
        actvOs.setAdapter(osAdapter)

        val storageOptions = arrayOf("SSD", "NVMe SSD", "HDD", "Несколько накопителей (SSD+HDD)", "Другое")
        val storageAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, storageOptions)
        actvStorageType.setAdapter(storageAdapter)

        // Observe saved profile
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.computerProfile.collect { profile ->
                    if (profile != null) {
                        etCpu.setText(profile.cpu)
                        etGpu.setText(profile.gpu)
                        etRam.setText(profile.ram)
                        actvOs.setText(profile.windowsVersion, false)
                        actvStorageType.setText(profile.storageType, false)
                        etStorageCapacity.setText(profile.storageCapacity)
                    }
                }
            }
        }

        btnSave.setOnClickListener {
            val updatedProfile = ComputerProfile(
                id = "my_pc",
                cpu = etCpu.text.toString().trim(),
                gpu = etGpu.text.toString().trim(),
                ram = etRam.text.toString().trim(),
                windowsVersion = actvOs.text.toString().trim(),
                storageType = actvStorageType.text.toString().trim(),
                storageCapacity = etStorageCapacity.text.toString().trim()
            )
            viewModel.saveComputerProfile(updatedProfile)
            Toast.makeText(requireContext(), "Характеристики ПК сохранены", Toast.LENGTH_SHORT).show()
        }

        btnClear.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Очистить характеристики")
                .setMessage("Вы действительно хотите полностью очистить информацию о своём ПК?")
                .setPositiveButton("Очистить") { _, _ ->
                    viewModel.clearComputerProfile()
                    etCpu.setText("")
                    etGpu.setText("")
                    etRam.setText("")
                    actvOs.setText("", false)
                    actvStorageType.setText("", false)
                    etStorageCapacity.setText("")
                    Toast.makeText(requireContext(), "Данные ПК очищены", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }
}
