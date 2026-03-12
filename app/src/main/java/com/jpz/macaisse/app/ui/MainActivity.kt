package com.jpz.macaisse.app.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jpz.macaisse.R
import com.jpz.macaisse.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)



        setupNavigation()
        setupDrawer()

    }

    private fun setupNavigation() {
        // Récupérer le NavController depuis le NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Définir les destinations de niveau supérieur (sans flèche retour)
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.articleListFragment,
                R.id.produitListFragment,
                R.id.commandeListFragment
            ),
            binding.drawerLayout
        )
        setSupportActionBar(binding.toolbar)
      //  setupToolbar()

        // Lier la Toolbar et le NavigationView avec le NavController
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.navView.setupWithNavController(navController)
    }

    private fun setupDrawer() {
        // Gérer les clics sur les items du menu de navigation
        binding.navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    navController.navigate(R.id.homeFragment)
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_articles -> {
                    navController.navigate(R.id.articleListFragment)
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_produits -> {
                    navController.navigate(R.id.produitListFragment)
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_commandes -> {
                    navController.navigate(R.id.commandeListFragment)
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_factures -> {
                    navController.navigate(R.id.factureListFragment)
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_settings -> {
                    Toast.makeText(this, "Paramètres", Toast.LENGTH_SHORT).show()
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_about -> {
                    showAboutDialog()
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)

        // Changer le titre selon le fragment actuel
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.toolbar.title = when (destination.id) {
                R.id.homeFragment -> "Accueil"
                R.id.articleListFragment -> "Articles"
                R.id.articleFormFragment -> "Article"
                R.id.produitListFragment -> "Produits"
                R.id.produitFormFragment -> "Produit"
                R.id.commandeListFragment -> "Commandes"
                R.id.commandeDetailFragment -> "Détails commande"
                R.id.commandeFormFragment -> "Commande"
                R.id.factureListFragment -> "Factures"
                R.id.factureDetailFragment -> "Facture"
                else -> "MACAISSE"
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        // Gérer le bouton retour de la Toolbar
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }


    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Fermer le drawer si ouvert, sinon comportement normal
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    private fun showAboutDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("À propos")
            .setMessage("Application de gestion de caisse\nVersion 1.0.0\n\n\n" +
                    "Réalisé par Jean Philippe ZOUGOU\n" +
                    "225 01 41 65 02 91")
            .setPositiveButton("OK", null)
            .show()
    }
}
