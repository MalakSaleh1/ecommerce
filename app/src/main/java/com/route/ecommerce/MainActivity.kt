package com.route.ecommerce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.route.ecommerce.wishlist.presentation.WishlistRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // Only the wishlist screen is part of this task, so navigation is empty.
                WishlistRoute(onCartClick = {}, onTabClick = {}, onSessionExpired = {})
            }
        }
    }
}
