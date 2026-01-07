package com.example.finalprojectappsnativas.ui.directory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finalprojectappsnativas.data.model.Institution
import com.example.finalprojectappsnativas.databinding.FragmentDirectoryBinding

class DirectoryFragment : Fragment() {

    private var _binding: FragmentDirectoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DirectoryViewModel by viewModels()
    private lateinit var adapter: InstitutionAdapter
    private var allInstitutions: List<Institution> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDirectoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupFilter()
        observeViewModel()
        
        viewModel.fetchInstitutions()
    }

    private fun setupRecyclerView() {
        adapter = InstitutionAdapter(emptyList())
        binding.rvInstitutions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvInstitutions.adapter = adapter
    }

    private fun setupFilter() {
        val categories = arrayOf("Todas", "Seguridad", "Salud", "Género", "Agua", "Justicia")
        val filterAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding.filterCategory.setAdapter(filterAdapter)

        binding.filterCategory.setOnItemClickListener { _, _, position, _ ->
            val selected = categories[position]
            filterData(selected)
        }
    }

    private fun filterData(category: String) {
        if (category == "Todas") {
            adapter.updateData(allInstitutions)
        } else {
            val filtered = allInstitutions.filter { it.category.contains(category, ignoreCase = true) }
            adapter.updateData(filtered)
        }
    }

    private fun observeViewModel() {
        viewModel.institutions.observe(viewLifecycleOwner) { institutions ->
            allInstitutions = institutions
            adapter.updateData(institutions)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
