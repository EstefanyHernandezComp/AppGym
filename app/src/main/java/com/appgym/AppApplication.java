package com.appgym;

import android.app.Application;

import com.appgym.data.AppDatabase;
import com.appgym.data.Repository;

/**
 * Clase Application personalizada.
 *
 * ¿Por qué existe? Necesitamos un punto único y global donde crear la base de datos y el
 * Repository. Así, cualquier Activity o Fragment puede recuperar el mismo Repository sin
 * depender de un framework de inyección de dependencias (decisión ADR-2: DI manual).
 */
public class AppApplication extends Application {

    // Única instancia del repositorio para toda la app.
    private Repository repository;

    @Override
    public void onCreate() {
        super.onCreate();
        // Creamos la base de datos (singleton) y el repositorio al arrancar la app.
        repository = new Repository(AppDatabase.getInstance(this));
    }

    /**
     * Expone el Repository para que MainActivity/Fragments lo usen con ViewModelFactory.
     */
    public Repository getRepository() {
        return repository;
    }
}
