package com.outstanding.essencesuperalarm.ui.theme

import android.annotation.SuppressLint
import android.app.Activity
import android.app.KeyguardManager
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.PixelFormat
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Environment
import android.view.View
import android.view.WindowManager
import androidx.core.content.edit
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColorInt
import androidx.core.view.WindowCompat
import com.outstanding.essencesuperalarm.R

enum class AppThemeMode(
    val id: String,
    val label: String,
    val subtitle: String,
) {
    DARK(
        id = "dark",
        label = "Dark",
        subtitle = "Default dark theme",
    ),
    TRANSPARENT(
        id = "transparent",
        label = "Transparent",
        subtitle = "Full device wallpaper",
    ),
    ;

    companion object {
        fun fromId(id: String?): AppThemeMode {
            return entries.firstOrNull { it.id == id } ?: DARK
        }
    }
}

object AppThemeManager {
    private const val PREFS_NAME = "essence_alarm_theme_prefs"
    private const val KEY_THEME_MODE = "pref_app_theme_mode"

    fun getThemeMode(context: Context): AppThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppThemeMode.fromId(prefs.getString(KEY_THEME_MODE, AppThemeMode.DARK.id))
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_THEME_MODE, mode.id) }
    }

    /**
     * Call BEFORE super.onCreate(savedInstanceState) so window wallpaper attributes are applied cleanly.
     */
    fun applyActivityTheme(activity: Activity): AppThemeMode {
        val mode = getThemeMode(activity)
        val styleRes = if (mode == AppThemeMode.TRANSPARENT) {
            R.style.Theme_EssenceSuperAlarm_Transparent
        } else {
            R.style.Theme_EssenceSuperAlarm
        }
        activity.setTheme(styleRes)
        return mode
    }

    /**
     * Call AFTER super.onCreate(savedInstanceState) to show the complete, undimmed live wallpaper
     * immediately without requiring Home -> Recents.
     */
    fun applyWindowWallpaperFlags(activity: Activity, mode: AppThemeMode) {
        val window = activity.window ?: return
        if (mode == AppThemeMode.TRANSPARENT) {
            window.setFormat(PixelFormat.TRANSLUCENT)
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            window.setBackgroundDrawable(android.graphics.Color.TRANSPARENT.toDrawable())
            window.decorView.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            window.findViewById<View>(android.R.id.content)?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            window.decorView.post {
                alignWallpaperToScreen(activity)
            }
        } else {
            window.setFormat(PixelFormat.OPAQUE)
            window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
            val darkBg = "#0D0D0D".toColorInt()
            window.setBackgroundDrawable(darkBg.toDrawable())
            window.decorView.setBackgroundColor(darkBg)
            window.findViewById<View>(android.R.id.content)?.setBackgroundColor(darkBg)
        }

        applySystemBarAppearance(activity, isLightBackground = false)
    }

    fun alignWallpaperToScreen(activity: Activity) {
        try {
            val token = activity.window?.decorView?.windowToken ?: return
            val wallpaperManager = WallpaperManager.getInstance(activity)
            wallpaperManager.setWallpaperOffsetSteps(0f, 0f)
            wallpaperManager.setWallpaperOffsets(token, 0f, 0f)
        } catch (_: Throwable) {
            // Ignore on launchers/OEMs that restrict offset changes
        }
    }

    fun applySystemBarAppearance(activity: Activity, isLightBackground: Boolean) {
        val window = activity.window ?: return
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = isLightBackground
        controller.isAppearanceLightNavigationBars = isLightBackground
    }

    fun isDeviceLocked(context: Context): Boolean {
        return try {
            val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            keyguardManager?.isKeyguardLocked == true
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Best-effort lookup for the dedicated lock-screen wallpaper image when the alarm rings on a locked device.
     * Requests no extra permissions: returns null if restricted by Android 13+/14+, falling back to
     * FLAG_SHOW_WALLPAPER (the live device wallpaper).
     */
    @SuppressLint("MissingPermission")
    fun loadLockScreenWallpaperBitmap(context: Context): Bitmap? {
        return try {
            val wallpaperManager = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                if (!Environment.isExternalStorageManager()) {
                    return null
                }
                val drawable = wallpaperManager.getDrawable(WallpaperManager.FLAG_LOCK)
                if (drawable is BitmapDrawable && (drawable.bitmap != null && !drawable.bitmap.isRecycled)) {
                    drawable.bitmap
                } else {
                    null
                }
            } else {
                val pfd = wallpaperManager.getWallpaperFile(WallpaperManager.FLAG_LOCK) ?: return null
                pfd.use { descriptor ->
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFileDescriptor(descriptor.fileDescriptor, null, boundsOpts)
                    val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight)
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    BitmapFactory.decodeFileDescriptor(descriptor.fileDescriptor, null, decodeOpts)
                }
            }
        } catch (_: SecurityException) {
            null
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Checks whether the current wallpaper is predominantly light using WallpaperColors
     * (requires no storage permissions). Used only to tune system bar icon contrast.
     */
    fun isWallpaperLight(context: Context, isLockScreen: Boolean): Boolean {
        return try {
            val wallpaperManager = WallpaperManager.getInstance(context)
            val which = if (isLockScreen) WallpaperManager.FLAG_LOCK else WallpaperManager.FLAG_SYSTEM
            val colors = wallpaperManager.getWallpaperColors(which)
                ?: if (isLockScreen) wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) else null
            colors != null && isWallpaperColorsLight(colors)
        } catch (_: Throwable) {
            false
        }
    }

    private fun isWallpaperColorsLight(colors: WallpaperColors): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if ((colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0) {
                return true
            }
        }
        val primary = colors.primaryColor.toArgb()
        val lum = relativeLuminance(primary)
        val secondary = colors.secondaryColor?.toArgb()
        val combinedLum = if (secondary != null) {
            lum * 0.65f + relativeLuminance(secondary) * 0.35f
        } else {
            lum
        }
        return combinedLum > 0.55f
    }

    private fun relativeLuminance(argb: Int): Float {
        val r = android.graphics.Color.red(argb) / 255f
        val g = android.graphics.Color.green(argb) / 255f
        val b = android.graphics.Color.blue(argb) / 255f
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }

    private fun calculateInSampleSize(
        rawWidth: Int,
        rawHeight: Int,
        reqWidth: Int = 1080,
        reqHeight: Int = 2400,
    ): Int {
        var inSampleSize = 1
        if (rawHeight > reqHeight || rawWidth > reqWidth) {
            val halfHeight = rawHeight / 2
            val halfWidth = rawWidth / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
