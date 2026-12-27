package com.northfield.waxmatrix.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.ui.graphics.vector.ImageVector
import com.northfield.waxmatrix.R

enum class WaxDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
) {
    DECK("deck", R.string.nav_deck, Icons.Outlined.Album, "nav_deck"),
    GRADER("grader", R.string.nav_grader, Icons.Outlined.Verified, "nav_grader"),
    VAULT("vault", R.string.nav_vault, Icons.Outlined.Inventory2, "nav_vault"),
}
