package com.echolens.app.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.updateLayoutParams
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.echolens.app.R
import com.echolens.app.databinding.ActivityMainBinding
import com.echolens.app.ui.base.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {

    private lateinit var navController: NavController

    override fun inflateBinding(inflater: LayoutInflater) =
        ActivityMainBinding.inflate(inflater)

    override fun onViewReady(savedInstanceState: Bundle?) {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)

        // Push fragment container above the bottom nav (which includes system nav bar padding)
        binding.bottomNav.doOnLayout {
            binding.navHostFragment.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = binding.bottomNav.height
            }
        }

        // Hide bottom nav on Detail screen; show it everywhere else
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.detailFragment) {
                binding.bottomNav.visibility = View.GONE
                binding.navHostFragment.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = 0
                }
            } else {
                binding.bottomNav.visibility = View.VISIBLE
                binding.navHostFragment.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = binding.bottomNav.height
                }
            }
        }

        // Handle deep links from geofence notifications
        intent?.getLongExtra(EXTRA_ECHO_ID, -1L)?.let { echoId ->
            if (echoId != -1L) {
                val args = Bundle().apply { putLong("echoId", echoId) }
                navController.navigate(R.id.detailFragment, args)
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        intent.getLongExtra(EXTRA_ECHO_ID, -1L).let { echoId ->
            if (echoId != -1L) {
                val args = Bundle().apply { putLong("echoId", echoId) }
                navController.navigate(R.id.detailFragment, args)
            }
        }
    }

    companion object {
        const val EXTRA_ECHO_ID = "extra_echo_id"
    }
}
