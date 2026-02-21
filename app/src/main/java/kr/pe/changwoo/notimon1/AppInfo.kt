package kr.pe.changwoo.notimon1

import android.graphics.drawable.Drawable

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable,
    val isChecked: Boolean,
)
