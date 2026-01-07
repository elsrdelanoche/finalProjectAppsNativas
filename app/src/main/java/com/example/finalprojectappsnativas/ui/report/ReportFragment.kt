package com.example.finalprojectappsnativas.ui.report

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.finalprojectappsnativas.data.model.Report
import com.example.finalprojectappsnativas.databinding.FragmentReportBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReportViewModel by viewModels()

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentUri: Uri? = null
    private var lastLocation: Location? = null

    private val categories = arrayOf(
        "Servicios Públicos", "Robo o Asalto", "Corrupción u Omisión",
        "Violencia de Género", "Narcomenudeo", "Reporte General"
    )

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            currentUri = it
            binding.ivPreview.setImageURI(it)
            binding.ivPreview.visibility = View.VISIBLE
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            getLocation()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding.spinnerCategory.setAdapter(adapter)

        binding.spinnerCategory.setOnItemClickListener { _, _, position, _ ->
            updateDynamicFields(categories[position])
        }

        binding.btnPickLocation.setOnClickListener {
            checkLocationPermissions()
        }

        binding.btnAddPhoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnSubmit.setOnClickListener {
            validateAndSubmit()
        }
    }

    private fun updateDynamicFields(category: String) {
        binding.inputExtraLayout.visibility = View.VISIBLE
        when (category) {
            "Servicios Públicos" -> binding.inputExtraLayout.hint = "¿Tipo de falla? (Bache, fuga, etc)"
            "Robo o Asalto" -> binding.inputExtraLayout.hint = "Objetos sustraídos"
            "Corrupción u Omisión" -> binding.inputExtraLayout.hint = "Dependencia o Servidor Público"
            "Violencia de Género" -> binding.inputExtraLayout.hint = "Relación con el agresor"
            "Narcomenudeo" -> binding.inputExtraLayout.hint = "Descripción de sospechosos/vehículos"
            else -> binding.inputExtraLayout.visibility = View.GONE
        }
    }

    private fun checkLocationPermissions() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getLocation()
        } else {
            requestPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    private fun getLocation() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    lastLocation = location
                    binding.tvLocationStatus.text = "Ubicación: ${location.latitude}, ${location.longitude}"
                } else {
                    Toast.makeText(requireContext(), "No se pudo obtener la ubicación. Activa el GPS.", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun validateAndSubmit() {
        val category = binding.spinnerCategory.text.toString()
        val description = binding.etDescription.text.toString()
        val alias = binding.etAlias.text.toString().ifEmpty { "Anónimo" }
        val extra = binding.etExtra.text.toString()

        if (category.isEmpty() || description.isEmpty() || lastLocation == null) {
            Toast.makeText(requireContext(), "Por favor completa los campos y captura la ubicación", Toast.LENGTH_SHORT).show()
            return
        }

        val extraData = if (extra.isNotEmpty()) mapOf("detalle_especifico" to extra) else emptyMap()

        val report = Report(
            type = category,
            description = description,
            latitude = lastLocation!!.latitude,
            longitude = lastLocation!!.longitude,
            alias = alias,
            extraData = extraData
        )

        binding.btnSubmit.isEnabled = false
        // Pasamos el ContentResolver para procesar la imagen de forma segura
        viewModel.sendReport(report, currentUri, requireContext().contentResolver)
    }

    private fun observeViewModel() {
        viewModel.uploadStatus.observe(viewLifecycleOwner) { result ->
            result?.let {
                if (it.isSuccess) {
                    Toast.makeText(requireContext(), "Reporte enviado con éxito", Toast.LENGTH_LONG).show()
                    clearForm()
                } else {
                    Toast.makeText(requireContext(), "Error al enviar: ${it.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                    binding.btnSubmit.isEnabled = true
                }
                viewModel.resetStatus()
            }
        }
    }

    private fun clearForm() {
        binding.etDescription.text?.clear()
        binding.etAlias.text?.clear()
        binding.etExtra.text?.clear()
        binding.ivPreview.visibility = View.GONE
        currentUri = null
        binding.btnSubmit.isEnabled = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
