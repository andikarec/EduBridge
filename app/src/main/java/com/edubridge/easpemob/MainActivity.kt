package com.edubridge.easpemob

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        val sessionManager = SessionManager(this)
        
        binding.bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                // Menu khusus Siswa
                R.id.studentHomeFragment, R.id.materialListFragment, R.id.assignmentListFragment, 
                R.id.quizListFragment -> {
                    binding.cardBottomNav.visibility = View.VISIBLE
                    updateMenu(R.menu.student_bottom_menu, R.id.studentHomeFragment)
                }
                // Menu khusus Instruktur
                R.id.instructorHomeFragment, R.id.instructorMaterialFragment, 
                R.id.instructorAssignmentFragment, R.id.instructorQuizFragment -> {
                    binding.cardBottomNav.visibility = View.VISIBLE
                    updateMenu(R.menu.instructor_bottom_menu, R.id.instructorHomeFragment)
                }
                // Halaman Profil (Tampil di kedua role)
                R.id.profileFragment -> {
                    binding.cardBottomNav.visibility = View.VISIBLE
                    val role = sessionManager.getUserRole()
                    if (role == "Instructor") {
                        updateMenu(R.menu.instructor_bottom_menu, R.id.instructorHomeFragment)
                    } else {
                        updateMenu(R.menu.student_bottom_menu, R.id.studentHomeFragment)
                    }
                }
                else -> {
                    binding.cardBottomNav.visibility = View.GONE
                }
            }
        }
    }

    private fun updateMenu(menuRes: Int, checkId: Int) {
        if (binding.bottomNav.menu.findItem(checkId) == null) {
            binding.bottomNav.menu.clear()
            binding.bottomNav.inflateMenu(menuRes)
        }
    }
}
