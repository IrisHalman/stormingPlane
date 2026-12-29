package com.example.firstapp.frags

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.firstapp.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {


    private var googleMap: GoogleMap? = null
    private var pendingTarget: LatLng? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_map, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map_FRAGMENT) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        pendingTarget?.let { target ->
            pendingTarget = null
            showTarget(map, target)
        }
    }

    fun zoom(lat: Double, lng: Double) {
        val target = LatLng(lat, lng)
        val map = googleMap
        if (map == null) {
            pendingTarget = target
            return
        }
        showTarget(map, target)
    }

    private fun showTarget(map: GoogleMap, target: LatLng) {
        map.clear()
        map.addMarker(
            MarkerOptions()
                .position(target)
                .title("Selected Score")
        )
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 15f))
    }
}