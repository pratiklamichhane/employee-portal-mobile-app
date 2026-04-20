package com.example.q5emp.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.q5emp.R
import com.example.q5emp.model.Employee
import com.example.q5emp.viewmodel.EmployeeViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class EmployeeMapFragment : Fragment(R.layout.fragment_employee_map) {
    private val viewModel: EmployeeViewModel by activityViewModels()

    private var mapView: MapView? = null
    private var latestEmployees: List<Employee> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Configuration.getInstance().userAgentValue = requireContext().packageName

        mapView = view.findViewById<MapView>(R.id.employeeMapView).apply {
            this?.setTileSource(TileSourceFactory.MAPNIK)
            this?.setMultiTouchControls(true)
            this?.controller?.setZoom(3.5)
        }

        viewModel.employees.observe(viewLifecycleOwner) { employees ->
            latestEmployees = employees
            renderMarkers()
        }
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        mapView?.onPause()
        super.onPause()
    }

    override fun onDestroyView() {
        mapView = null
        super.onDestroyView()
    }

    private fun renderMarkers() {
        val map = mapView ?: return

        map.overlays.removeAll { overlay -> overlay is Marker }

        if (latestEmployees.isEmpty()) {
            map.invalidate()
            return
        }

        latestEmployees.forEach { employee ->
            val marker = Marker(map).apply {
                position = GeoPoint(employee.latitude, employee.longitude)
                title = employee.name
                snippet = getString(R.string.department_prefix, employee.department)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }

            map.overlays.add(marker)
        }

        val firstEmployee = latestEmployees.first()
        map.controller.setCenter(GeoPoint(firstEmployee.latitude, firstEmployee.longitude))
        map.invalidate()
    }
}