package com.example.finalprojectappsnativas.ui.directory

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.finalprojectappsnativas.data.model.Institution
import com.example.finalprojectappsnativas.databinding.ItemInstitutionBinding

class InstitutionAdapter(private var institutions: List<Institution>) :
    RecyclerView.Adapter<InstitutionAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemInstitutionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemInstitutionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = institutions[position]
        holder.binding.apply {
            tvName.text = item.name
            tvCategory.text = item.category
            tvAddress.text = item.address
            tvSchedule.text = "Horario: ${item.schedule}"

            btnCall.setOnClickListener {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.phone}"))
                root.context.startActivity(intent)
            }

            btnWeb.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.website))
                root.context.startActivity(intent)
            }
        }
    }

    override fun getItemCount() = institutions.size

    fun updateData(newItems: List<Institution>) {
        institutions = newItems
        notifyDataSetChanged()
    }
}
