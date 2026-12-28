package com.northfield.baitlog.shortcuts

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.northfield.baitlog.MainActivity
import com.northfield.baitlog.R
import com.northfield.baitlog.domain.ChemicalCatalog

object DynamicShortcutManager {
    const val EXTRA_PRESET_ID = "extra_preset_id"

    fun publishMixShortcuts(context: Context) {
        val icon = IconCompat.createWithResource(context, R.drawable.ic_shortcut_mix)
        val shortcuts = listOf(
            ShortcutInfoCompat.Builder(context, ChemicalCatalog.SHORTCUT_TERMITICIDE)
                .setShortLabel(context.getString(R.string.shortcut_termiticide_short))
                .setLongLabel(context.getString(R.string.shortcut_termiticide_long))
                .setIcon(icon)
                .setIntent(
                    Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_VIEW
                        putExtra(EXTRA_PRESET_ID, "termiticide_trench")
                    },
                )
                .build(),
            ShortcutInfoCompat.Builder(context, ChemicalCatalog.SHORTCUT_BIFENTHRIN)
                .setShortLabel(context.getString(R.string.shortcut_bifenthrin_short))
                .setLongLabel(context.getString(R.string.shortcut_bifenthrin_long))
                .setIcon(icon)
                .setIntent(
                    Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_VIEW
                        putExtra(EXTRA_PRESET_ID, "perimeter_bifenthrin")
                    },
                )
                .build(),
            ShortcutInfoCompat.Builder(context, ChemicalCatalog.SHORTCUT_INTERIOR_GEL)
                .setShortLabel(context.getString(R.string.shortcut_gel_short))
                .setLongLabel(context.getString(R.string.shortcut_gel_long))
                .setIcon(icon)
                .setIntent(
                    Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_VIEW
                        putExtra(EXTRA_PRESET_ID, "interior_gel")
                    },
                )
                .build(),
        )
        runCatching {
            ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
        }
    }
}
