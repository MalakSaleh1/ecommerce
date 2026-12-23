package com.route.ecommerce.wishlist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.route.ecommerce.wishlist.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WishlistUiState(
    val isLoading: Boolean = false,
    val products: List<WishlistProduct> = emptyList(),
    val error: AppError? = null,
    val query: String = "",
    val busyIds: Set<String> = emptySet(),
    val message: UiMessage? = null,
) {
    val visibleProducts get() = products.filter { it.title.contains(query.trim(), ignoreCase = true) }
}

sealed interface UiMessage {
    data object AddedToCart : UiMessage
    data object Removed : UiMessage
    data class Failed(val error: AppError) : UiMessage
}

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val getWishlist: GetWishlistUseCase,
    private val removeFromWishlist: RemoveFromWishlistUseCase,
    private val addToCart: AddToCartUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(WishlistUiState())
    val state = _state.asStateFlow()

    fun load() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = getWishlist()) {
                is Outcome.Success -> _state.update { it.copy(isLoading = false, products = result.data) }
                is Outcome.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    fun onQueryChange(query: String) = _state.update { it.copy(query = query) }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    fun onRemove(id: String) = runItemAction(id, { removeFromWishlist(id) }) { state ->
        state.copy(products = state.products.filterNot { it.id == id }, message = UiMessage.Removed)
    }

    fun onAddToCart(id: String) = runItemAction(id, { addToCart(id) }) { state ->
        state.copy(message = UiMessage.AddedToCart)
    }

    private fun runItemAction(
        id: String,
        action: suspend () -> Outcome<Unit>,
        onSuccess: (WishlistUiState) -> WishlistUiState,
    ) {
        if (id in _state.value.busyIds) return // ignore double taps
        _state.update { it.copy(busyIds = it.busyIds + id) }
        viewModelScope.launch {
            val result = action()
            _state.update {
                val done = it.copy(busyIds = it.busyIds - id)
                when (result) {
                    is Outcome.Success -> onSuccess(done)
                    is Outcome.Failure -> done.copy(message = UiMessage.Failed(result.error))
                }
            }
        }
    }
}
