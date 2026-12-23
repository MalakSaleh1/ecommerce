package com.route.ecommerce

import com.route.ecommerce.wishlist.di.TokenProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object TokenModule {
    @Provides
    fun tokenProvider() = TokenProvider { BuildConfig.TEST_TOKEN.ifBlank { null } }
}
