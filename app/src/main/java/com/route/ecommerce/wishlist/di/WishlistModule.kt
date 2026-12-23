package com.route.ecommerce.wishlist.di

import com.route.ecommerce.wishlist.data.WishlistApi
import com.route.ecommerce.wishlist.data.WishlistRepositoryImpl
import com.route.ecommerce.wishlist.domain.WishlistRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** The app supplies the implementation: return the token saved after login. */
fun interface TokenProvider {
    fun token(): String?
}

@Module
@InstallIn(SingletonComponent::class)
abstract class WishlistBindings {
    @Binds
    abstract fun repository(impl: WishlistRepositoryImpl): WishlistRepository
}

@Module
@InstallIn(SingletonComponent::class)
object WishlistNetworkModule {
    @Provides
    @Singleton
    fun api(tokens: TokenProvider): WishlistApi {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                tokens.token()?.let { request.header("token", it) }
                chain.proceed(request.build())
            }
            .build()
        return Retrofit.Builder()
            .baseUrl("https://ecommerce.routemisr.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WishlistApi::class.java)
    }
}
