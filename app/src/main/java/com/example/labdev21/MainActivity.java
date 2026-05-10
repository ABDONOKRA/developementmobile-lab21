package com.example.labdev21;

import android.hardware.Sensor;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.labdev21.ui.fragments.DeviceSensorsFragment;
import com.example.labdev21.ui.fragments.FootstepCounterFragment;
import com.example.labdev21.ui.fragments.LiveMonitorFragment;
import com.example.labdev21.ui.fragments.MotionAnalysisFragment;
import com.example.labdev21.ui.fragments.MotionTrackerFragment;
import com.example.labdev21.ui.fragments.OrientationBoussoleFragment;
import com.google.android.material.navigation.NavigationView;

/**
 * Classe maîtresse de l'application.
 * Elle orchestre la navigation entre les différents modules de détection.
 */
public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout tiroirPrincipal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation de la barre d'outils personnalisée
        Toolbar barreAction = findViewById(R.id.app_toolbar);
        setSupportActionBar(barreAction);

        // Configuration du panneau latéral de navigation
        tiroirPrincipal = findViewById(R.id.drawer_layout);
        NavigationView menuNav = findViewById(R.id.nav_view);
        menuNav.setNavigationItemSelectedListener(this);

        // Animation du bouton "hamburger" du menu
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, tiroirPrincipal, barreAction,
                R.string.app_name, R.string.app_name);
        tiroirPrincipal.addDrawerListener(toggle);
        toggle.syncState();

        // Chargement du premier fragment (Liste des capteurs) par défaut
        if (savedInstanceState == null) {
            permuterFragment(new DeviceSensorsFragment());
            menuNav.setCheckedItem(R.id.nav_list);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // Logique de navigation personnalisée avec des noms de variables et fonctions modifiés
        if (id == R.id.nav_list) {
            permuterFragment(new DeviceSensorsFragment());
        } else if (id == R.id.nav_temp) {
            permuterFragment(LiveMonitorFragment.createInstance(
                    Sensor.TYPE_AMBIENT_TEMPERATURE, getString(R.string.menu_temp), "NORMAL"));
        } else if (id == R.id.nav_hum) {
            permuterFragment(LiveMonitorFragment.createInstance(
                    Sensor.TYPE_RELATIVE_HUMIDITY, getString(R.string.menu_hum), "NORMAL"));
        } else if (id == R.id.nav_prox) {
            permuterFragment(LiveMonitorFragment.createInstance(
                    Sensor.TYPE_PROXIMITY, getString(R.string.menu_prox), "NORMAL"));
        } else if (id == R.id.nav_mag) {
            permuterFragment(LiveMonitorFragment.createInstance(
                    Sensor.TYPE_MAGNETIC_FIELD, getString(R.string.menu_mag), "MAGNITUDE"));
        } else if (id == R.id.nav_accel) {
            permuterFragment(MotionTrackerFragment.newInstance(
                    Sensor.TYPE_ACCELEROMETER, getString(R.string.menu_accel)));
        } else if (id == R.id.nav_grav) {
            permuterFragment(MotionTrackerFragment.newInstance(
                    Sensor.TYPE_GRAVITY, getString(R.string.menu_grav)));
        } else if (id == R.id.nav_gyro) {
            permuterFragment(MotionTrackerFragment.newInstance(
                    Sensor.TYPE_GYROSCOPE, getString(R.string.menu_gyro)));
        } else if (id == R.id.nav_steps) {
            permuterFragment(new FootstepCounterFragment());
        } else if (id == R.id.nav_compass) {
            permuterFragment(new OrientationBoussoleFragment());
        } else if (id == R.id.nav_activity) {
            permuterFragment(new MotionAnalysisFragment());
        }

        // Fermeture automatique du menu après sélection
        tiroirPrincipal.closeDrawer(GravityCompat.START);
        return true;
    }

    /**
     * Méthode utilitaire pour changer le fragment affiché à l'écran.
     */
    private void permuterFragment(Fragment nouveauFrag) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, nouveauFrag)
                .commit();
    }

    @Override
    public void onBackPressed() {
        if (tiroirPrincipal.isDrawerOpen(GravityCompat.START)) {
            tiroirPrincipal.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}