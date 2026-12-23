package com.route.ecommerce.wishlist.data

import com.google.gson.Gson
import com.route.ecommerce.wishlist.domain.AppError
import com.route.ecommerce.wishlist.domain.Outcome
import com.route.ecommerce.wishlist.domain.WishlistRepository
import java.io.IOException
import java.io.InterruptedIOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

class WishlistRepositoryImpl @Inject constructor(
    private val api: WishlistApi,
) : WishlistRepository {

    override suspend fun getWishlist() = safeCall {
        api.getWishlist().data.orEmpty().mapNotNull { it.toDomain() }
    }

    override suspend fun remove(productId: String) = safeCall<Unit> {
        api.remove(productId)
    }

    override suspend fun addToCart(productId: String) = safeCall<Unit> {
        api.addToCart(AddToCartRequest(productId))
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Outcome<T> = try {
        Outcome.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Outcome.Failure(e.toAppError())
    } catch (e: InterruptedIOException) {
        Outcome.Failure(AppError.Timeout)
    } catch (e: IOException) {
        Outcome.Failure(AppError.NoInternet)
    } catch (e: Exception) {
        Outcome.Failure(AppError.Unknown)
    }

    private fun HttpException.toAppError(): AppError {
        if (code() == 401) return AppError.Unauthorized
        val message = runCatching {
            Gson().fromJson(response()?.errorBody()?.string(), MessageResponse::class.java)?.message
        }.getOrNull()
        return AppError.Server(code(), message)
    }
}
