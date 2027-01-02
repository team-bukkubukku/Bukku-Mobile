package com.bukkubukku.presentation.dressup.model

import com.bukkubukku.resources.Res
import com.bukkubukku.resources.dressup_category_bottom
import com.bukkubukku.resources.dressup_category_outer
import com.bukkubukku.resources.dressup_category_shoes
import com.bukkubukku.resources.dressup_category_top
import com.bukkubukku.resources.ic_dressup_bottom_24
import com.bukkubukku.resources.ic_dressup_outer_24
import com.bukkubukku.resources.ic_dressup_shoes_24
import com.bukkubukku.resources.ic_dressup_top_24
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class ClothesCategory(
    val label: StringResource,
    val icon: DrawableResource,
) {
    Top(Res.string.dressup_category_top, Res.drawable.ic_dressup_top_24),
    Bottom(Res.string.dressup_category_bottom, Res.drawable.ic_dressup_bottom_24),
    Outer(Res.string.dressup_category_outer, Res.drawable.ic_dressup_outer_24),
    Shoes(Res.string.dressup_category_shoes, Res.drawable.ic_dressup_shoes_24),
}
