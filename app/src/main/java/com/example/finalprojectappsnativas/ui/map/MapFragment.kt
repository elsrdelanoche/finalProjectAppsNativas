package com.example.finalprojectappsnativas.ui.map

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.finalprojectappsnativas.R
import com.example.finalprojectappsnativas.data.model.Report
import com.example.finalprojectappsnativas.databinding.FragmentMapBinding
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MapViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext().applicationContext
        val sharedPrefs = ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        Configuration.getInstance().load(ctx, sharedPrefs)
        Configuration.getInstance().userAgentValue = ctx.packageName
        
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupMap()
        observeViewModel()
    }

    private fun setupMap() {
        binding.mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.ALWAYS)
            
            val mapController = controller
            mapController.setZoom(12.0)
            val cdmxCenter = GeoPoint(19.4326, -99.1332)
            mapController.setCenter(cdmxCenter)
        }
        
        viewModel.fetchReports()
    }

    private fun observeViewModel() {
        viewModel.reports.observe(viewLifecycleOwner) { reports ->
            Log.d("MapFragment", "Recibidos ${reports?.size ?: 0} reportes")
            
            binding.mapView.overlays.clear()
            
            if (!reports.isNullOrEmpty()) {
                addHeatmapPolygons(reports)
                addMarkers(reports)
            }
            
            binding.mapView.post { binding.mapView.invalidate() }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun addMarkers(reports: List<Report>) {
        reports.forEach { report ->
            try {
                val marker = Marker(binding.mapView)
                marker.position = GeoPoint(report.latitude, report.longitude)
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marker.title = report.type
                
                marker.icon = ContextCompat.getDrawable(requireContext(), org.osmdroid.library.R.drawable.marker_default)
                
                // Al hacer clic, mostramos el diálogo detallado con imagen
                marker.setOnMarkerClickListener { m, _ ->
                    showReportDetail(report)
                    true
                }
                
                binding.mapView.overlays.add(marker)
            } catch (e: Exception) {
                Log.e("MapFragment", "Error al crear marcador: ${e.message}")
            }
        }
    }

    private fun showReportDetail(report: Report) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_report_detail, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<TextView>(R.id.tv_detail_type).text = report.type
        dialogView.findViewById<TextView>(R.id.tv_detail_alias).text = "Por: ${report.alias}"
        dialogView.findViewById<TextView>(R.id.tv_detail_description).text = report.description
        
        val imageView = dialogView.findViewById<ImageView>(R.id.iv_detail_image)
        
        if (report.imageUrl.isNotEmpty()) {
            imageView.visibility = View.VISIBLE
            Glide.with(this)
                .load(report.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(imageView)
        } else {
            imageView.visibility = View.GONE
        }

        dialogView.findViewById<View>(R.id.btn_close).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun addHeatmapPolygons(reports: List<Report>) {
        val zones = reports.groupBy { 
            "${String.format("%.2f", it.latitude)},${String.format("%.2f", it.longitude)}" 
        }

        zones.forEach { (_, zoneReports) ->
            val count = zoneReports.size
            val center = zoneReports.first()
            
            val color = when {
                count >= 5 -> Color.argb(80, 255, 0, 0)      // Rojo (Alta)
                count >= 2 -> Color.argb(80, 255, 255, 0)    // Amarillo (Media)
                else -> Color.argb(80, 0, 255, 0)            // Verde (Baja)
            }

            val circlePoints = Polygon.pointsAsCircle(
                GeoPoint(center.latitude, center.longitude), 
                800.0
            )
            
            val polygon = Polygon(binding.mapView)
            polygon.points = circlePoints
            polygon.fillPaint.color = color
            polygon.outlinePaint.color = color
            polygon.outlinePaint.strokeWidth = 1f
            
            binding.mapView.overlays.add(0, polygon)
        }
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
