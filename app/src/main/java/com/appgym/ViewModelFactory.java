package com.appgym;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.appgym.data.Repository;

/**
 * Fábrica manual de ViewModels.
 *
 * ¿Por qué no usar Hilt/Dagger? ADR-2 decidió inyección manual porque la app tiene pocos
 * ViewModels (~5) y un solo Repository; un framework añadiría ~200 líneas de ceremonia.
 *
 * Esta fábrica recibe el Repository desde AppApplication y lo inyecta en el constructor de
 * cada ViewModel que lo necesite. De este modo los ViewModels no saben de Android (salvo
 * Lifecycle), lo que facilita las pruebas.
 */
public class ViewModelFactory implements ViewModelProvider.Factory {

    // Repository único compartido por todos los ViewModels.
    private final Repository repository;

    public ViewModelFactory(Application application) {
        // Recuperamos el Repository global desde nuestra Application personalizada.
        AppApplication app = (AppApplication) application;
        this.repository = app.getRepository();
    }

    /**
     * Crea una instancia del ViewModel solicitado.
     *
     * Convención de la app: todo ViewModel que necesite Repository debe tener un constructor
     * público que reciba Repository.class como único parámetro.
     */
    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        try {
            return modelClass.getConstructor(Repository.class).newInstance(repository);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo crear el ViewModel: " + modelClass.getName(), e);
        }
    }
}
