package com.route.ecommerce.wishlist.domain

import javax.inject.Inject

data class WishlistProduct(
    val id: String,
    val title: String,
    val imageUrl: String,
    val brand: String?,
    val price: Double,
    val oldPrice: Double?,
)

sealed interface AppError {
    data object NoInternet : AppError
    data object Timeout : AppError
    data object Unauthorized : AppError
    data class Server(val code: Int, val message: String?) : AppError
    data object Unknown : AppError
}

sealed interface Outcome<out T> {
    data class Success<T>(val data: T) : Outcome<T>
    data class Failure(val error: AppError) : Outcome<Nothing>
}

interface WishlistRepository {
    suspend fun getWishlist(): Outcome<List<WishlistProduct>>
    suspend fun remove(productId: String): Outcome<Unit>
    suspend fun addToCart(productId: String): Outcome<Unit>
}

class GetWishlistUseCase @Inject constructor(private val repo: WishlistRepository) {
    suspend operator fun invoke() = repo.getWishlist()
}

class RemoveFromWishlistUseCase @Inject constructor(private val repo: WishlistRepository) {
    suspend operator fun invoke(productId: String) = repo.remove(productId)
}

class AddToCartUseCase @Inject constructor(private val repo: WishlistRepository) {
    suspend operator fun invoke(productId: String) = repo.addToCart(productId)
}
