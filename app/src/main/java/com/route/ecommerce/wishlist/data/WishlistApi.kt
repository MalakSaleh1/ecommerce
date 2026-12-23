package com.route.ecommerce.wishlist.data

import com.google.gson.annotations.SerializedName
import com.route.ecommerce.wishlist.domain.WishlistProduct
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface WishlistApi {
    @GET("api/v1/wishlist")
    suspend fun getWishlist(): WishlistResponse

    @DELETE("api/v1/wishlist/{id}")
    suspend fun remove(@Path("id") productId: String): MessageResponse

    @POST("api/v1/cart")
    suspend fun addToCart(@Body body: AddToCartRequest): MessageResponse
}

data class WishlistResponse(val data: List<ProductDto>?)
data class MessageResponse(val status: String?, val message: String?)
data class AddToCartRequest(val productId: String)
data class BrandDto(val name: String?)

// Gson ignores Kotlin null-safety, so every field coming from the server is nullable.
data class ProductDto(
    @SerializedName("_id") val id: String?,
    val title: String?,
    val imageCover: String?,
    val brand: BrandDto?,
    val price: Double?,
    val priceAfterDiscount: Double?,
)

fun ProductDto.toDomain(): WishlistProduct? {
    val productId = id ?: return null
    val original = price ?: return null
    val discounted = priceAfterDiscount?.takeIf { it < original }
    return WishlistProduct(
        id = productId,
        title = title.orEmpty(),
        imageUrl = imageCover.orEmpty(),
        brand = brand?.name,
        price = discounted ?: original,
        oldPrice = if (discounted != null) original else null,
    )
}
