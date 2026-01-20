package com.epn.criptoapi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.epn.criptoapi.data.model.Crypto
import com.epn.criptoapi.data.repository.CryptoRepository
import com.epn.criptoapi.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estados de la UI para Favoritos
 */
sealed class FavoritesUiState {
    object Loading : FavoritesUiState()
    data class Success(val cryptos: List<Crypto>) : FavoritesUiState()
    data class Error(val message: String) : FavoritesUiState()
    object Empty : FavoritesUiState()
}

/**
 * ViewModel para la pantalla de Favoritos
 */
class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val cryptoRepository = CryptoRepository()

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    val favorites: StateFlow<Set<String>> = favoritesRepository.favorites

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = FavoritesUiState.Loading
            
            val favoriteIds = favoritesRepository.getFavoriteIds()
            
            if (favoriteIds.isEmpty()) {
                _uiState.value = FavoritesUiState.Empty
                return@launch
            }

            // Buscar las cryptos favoritas directamente por sus IDs
            // Esto funciona para cualquier crypto (mercado o trending)
            val idsString = favoriteIds.joinToString(",")
            
            cryptoRepository.searchCrypto(idsString)
                .onSuccess { favoriteCryptos ->
                    if (favoriteCryptos.isEmpty()) {
                        _uiState.value = FavoritesUiState.Empty
                    } else {
                        _uiState.value = FavoritesUiState.Success(favoriteCryptos)
                    }
                }
                .onFailure { error ->
                    _uiState.value = FavoritesUiState.Error(
                        error.message ?: "Error al cargar favoritos"
                    )
                }
        }
    }

    fun toggleFavorite(cryptoId: String) {
        favoritesRepository.toggleFavorite(cryptoId)
        loadFavorites() // Recargar lista después de cambiar
    }

    fun isFavorite(cryptoId: String): Boolean {
        return favoritesRepository.isFavorite(cryptoId)
    }

    fun refresh() {
        loadFavorites()
    }

    /**
     * Factory para crear el ViewModel con el repositorio de favoritos
     */
    class Factory(private val favoritesRepository: FavoritesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {
                return FavoritesViewModel(favoritesRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
