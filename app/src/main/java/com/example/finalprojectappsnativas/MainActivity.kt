package com.example.finalprojectappsnativas

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.finalprojectappsnativas.databinding.ActivityMainBinding
import com.example.finalprojectappsnativas.ui.directory.DirectoryFragment
import com.example.finalprojectappsnativas.ui.map.MapFragment
import com.example.finalprojectappsnativas.ui.report.ReportFragment
import com.example.finalprojectappsnativas.utils.DataSeeder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Seeding data to Firestore (Run once)
        //DataSeeder.seedData()

        setupNavigation()
        
        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(MapFragment())
        }
    }

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_map -> {
                    loadFragment(MapFragment())
                    true
                }
                R.id.nav_report -> {
                    loadFragment(ReportFragment())
                    true
                }
                R.id.nav_directory -> {
                    loadFragment(DirectoryFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
