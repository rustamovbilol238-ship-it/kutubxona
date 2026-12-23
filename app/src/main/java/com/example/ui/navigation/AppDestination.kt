package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Bosh", Icons.Rounded.Home, Icons.Outlined.Home),
    CATALOG("catalog", "Kitoblar", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    SAVED("saved", "Saqlangan", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
    CART("cart", "Savat", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
    PROFILE("profile", "Profil", Icons.Rounded.Person, Icons.Outlined.Person)
}
