package com.example.fintechapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.fintechapp.databinding.ActivityMainBinding
import com.example.fintechapp.ui.accounts.AccountsViewModel
import com.google.firebase.auth.FirebaseAuth
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private val accountsViewModel: AccountsViewModel by viewModel()
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val tabs = setOf(R.id.accountsFragment, R.id.transactionHistoryFragment, R.id.usersFragment)
    private val appBarConfiguration by lazy { AppBarConfiguration(tabs + R.id.homeFragment) }
    private var activeUserId: String? = null
    private val sessionListener = FirebaseAuth.AuthStateListener { updateSession(it.currentUser?.uid) }

    override fun onCreate(savedInstanceState: Bundle?) {
        val userId = auth.currentUser?.uid
        val sessionState = savedInstanceState?.takeIf { it.getString(SESSION_USER) == userId }
        super.onCreate(sessionState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val host = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        navController = host.navController
        updateSession(userId)
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNav.setupWithNavController(navController)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNav.isVisible = activeUserId != null && destination.id in tabs
        }
    }

    override fun onStart() {
        super.onStart()
        auth.addAuthStateListener(sessionListener)
    }

    override fun onStop() {
        auth.removeAuthStateListener(sessionListener)
        super.onStop()
    }

    private fun updateSession(userId: String?) {
        if (navController.currentDestination != null && activeUserId == userId) return
        activeUserId = userId
        accountsViewModel.setCurrentUser(userId)
        navController.graph = navController.navInflater.inflate(R.navigation.nav_fin_app).apply {
            setStartDestination(if (userId == null) R.id.homeFragment else R.id.accountsFragment)
            id = if (userId == null) R.id.signed_out_graph else R.id.signed_in_graph
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(SESSION_USER, activeUserId)
        super.onSaveInstanceState(outState)
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()

    private companion object {
        const val SESSION_USER = "session-user"
    }
}
