package com.appgym;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Única Activity de la aplicación (patrón Single Activity).
 *
 * ¿Por qué una sola Activity? Según ADR-3, Navigation Component gestiona todos los fragments
 * dentro de un NavHostFragment. Esto mantiene una sola pila de retroceso y simplifica el paso
 * de argumentos entre pantallas.
 *
 * El layout activity_main.xml contiene el NavHostFragment; Navigation Component se encarga del
 * resto.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Asigna el layout que contiene el NavHostFragment.
        setContentView(R.layout.activity_main);
    }
}
