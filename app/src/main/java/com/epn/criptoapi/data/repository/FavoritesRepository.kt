package com.epn.criptoapi.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repositorio para gestionar criptomonedas favoritas usando SharedPreferences
 * 
 * Almacena los IDs de las cryptos favoritas en un Set<String>
 */
class FavoritesRepository(context: Context) {

    companion object {
        private const val PREFS_NAME = "crypto_favorites"
        private const val KEY_FAVORITES = "favorite_crypto_ids"
        
        @Volatile
        private var INSTANCE: FavoritesRepository? = null
        
        /**
         * Singleton para asegurar una única instancia del repositorio
         */
        fun getInstance(context: Context): FavoritesRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FavoritesRepository(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    // StateFlow para observar cambios en favoritos
    private val _favorites = MutableStateFlow<Set<String>>(loadFavorites())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    /**
     * Carga los favoritos desde SharedPreferences
     */
    private fun loadFavorites(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }

    /**
     * Guarda los favoritos en SharedPreferences
     */
    private fun saveFavorites(favorites: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply()
        _favorites.value = favorites
    }

    /**
     * Agrega una crypto a favoritos
     */
    fun addFavorite(cryptoId: String) {
        val currentFavorites = _favorites.value.toMutableSet()
        currentFavorites.add(cryptoId)
        saveFavorites(currentFavorites)
    }

    /**
     * Elimina una crypto de favoritos
     */
    fun removeFavorite(cryptoId: String) {
        val currentFavorites = _favorites.value.toMutableSet()
        currentFavorites.remove(cryptoId)
        saveFavorites(currentFavorites)
    }

    /**
     * Alterna el estado de favorito de una crypto
     */
    fun toggleFavorite(cryptoId: String) {
        if (isFavorite(cryptoId)) {
            removeFavorite(cryptoId)
        } else {
            addFavorite(cryptoId)
        }
    }

    /**
     * Verifica si una crypto está en favoritos
     */
    fun isFavorite(cryptoId: String): Boolean {
        return _favorites.value.contains(cryptoId)
    }

    /**
     * Obtiene la lista de IDs favoritos
     */
    fun getFavoriteIds(): Set<String> {
        return _favorites.value
    }
}
