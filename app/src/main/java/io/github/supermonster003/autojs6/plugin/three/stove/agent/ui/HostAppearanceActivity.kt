package io.github.supermonster003.autojs6.plugin.three.stove.agent.ui

import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.*
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import io.github.supermonster003.autojs6.plugin.three.stove.agent.R
import io.github.supermonster003.autojs6.plugin.three.stove.agent.ui.kit.AgentPalette
import io.github.supermonster003.autojs6.plugin.three.stove.agent.ui.kit.Kit
import org.autojs.plugin.common.api.AutoJs6HostSettingsContract as C
import java.util.Locale
import java.util.concurrent.Executors

/** [followsSystem]: the night mode policy of AutoJs6 is to follow the system. */
internal data class HostAppearance(val language: String, val dark: Boolean, val primary: Int, val accent: Int, val followsSystem: Boolean = false) {
    fun wrap(context: Context): Context = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
        val locale = Locale.forLanguageTag(language)
        setLocales(LocaleList(locale)); setLayoutDirection(locale)
        uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
    })
    companion object {
        @Volatile var cached: HostAppearance? = null
        val worker = Executors.newSingleThreadExecutor()
        private var restored = false
        /** Replaced by instrumentation only. */
        @Volatile internal var reader: (Context) -> HostAppearance? = ::read
        /**
         * The last host appearance of the screens. Before the first read of a process this is the copy the previous
         * process stored, so a cold start draws its first frame in the last AutoJs6 language, night mode and theme.
         * Main thread of the UI process; the :agent floating window reads the provider itself.
         */
        fun known(context: Context): HostAppearance? {
            if (!restored) {
                restored = true
                if (cached == null) cached = HostAppearanceCopy.load(context)
            }
            return cached
        }
        /** A read accepted by a screen: kept for this process and stored for the next one. Main thread. */
        fun accept(context: Context, next: HostAppearance?) {
            val changed = known(context) != next
            cached = next
            if (changed) HostAppearanceCopy.store(context, next)
        }
        fun read(context: Context): HostAppearance? = runCatching {
            context.contentResolver.acquireUnstableContentProviderClient(Uri.parse(C.CONTENT_URI))?.use {
                it.call(C.METHOD_GET_SETTINGS, null, null)?.let(::decode)
            }
        }.getOrNull()
        fun decode(value: Bundle): HostAppearance? = runCatching {
            require(!value.hasFileDescriptors() && value.getInt(C.KEY_PROTOCOL_VERSION) == C.PROTOCOL_VERSION &&
                value.getString(C.KEY_HOST_PACKAGE_NAME) == C.HOST_PACKAGE_NAME)
            @Suppress("DEPRECATION")
            val typesValid = value.get(C.KEY_DARK_MODE_ACTIVE) is Boolean && value.get(C.KEY_THEME_COLOR_PRIMARY) is Int && value.get(C.KEY_THEME_COLOR_ACCENT) is Int
            require(typesValid)
            val tag = requireNotNull(value.getString(C.KEY_RESOLVED_LANGUAGE_TAG))
            require(tag.length in 2..80 && tag.matches(Regex("[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*")) && Locale.forLanguageTag(tag).language.isNotBlank())
            HostAppearance(tag, value.getBoolean(C.KEY_DARK_MODE_ACTIVE), value.getInt(C.KEY_THEME_COLOR_PRIMARY), value.getInt(C.KEY_THEME_COLOR_ACCENT),
                value.getString(C.KEY_DARK_MODE_POLICY) == C.DARK_MODE_FOLLOW_SYSTEM)
        }.getOrNull()
    }
}

/**
 * The last host appearance stored for the next process: a cache, not a user choice, so neither a
 * settings export nor a backup lists it. Pure JVM apart from the preferences.
 */
internal object HostAppearanceCopy {
    const val FILE = "host-appearance"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_DARK = "dark"
    private const val KEY_PRIMARY = "primary"
    private const val KEY_ACCENT = "accent"
    private const val KEY_FOLLOWS_SYSTEM = "followsSystem"

    fun entries(appearance: HostAppearance): Map<String, Any> = linkedMapOf(
        KEY_LANGUAGE to appearance.language,
        KEY_DARK to appearance.dark,
        KEY_PRIMARY to appearance.primary,
        KEY_ACCENT to appearance.accent,
        KEY_FOLLOWS_SYSTEM to appearance.followsSystem,
    )

    /** The stored copy, or null when a part is missing or malformed. */
    fun fromStored(values: Map<String, *>): HostAppearance? {
        return HostAppearance(
            language = (values[KEY_LANGUAGE] as? String)
                ?.takeIf { Locale.forLanguageTag(it).language.isNotBlank() } ?: return null,
            dark = values[KEY_DARK] as? Boolean ?: return null,
            primary = values[KEY_PRIMARY] as? Int ?: return null,
            accent = values[KEY_ACCENT] as? Int ?: return null,
            followsSystem = values[KEY_FOLLOWS_SYSTEM] as? Boolean ?: return null,
        )
    }

    /**
     * The copy for the first frame of a process. Of an AutoJs6 that follows the system only the
     * policy is kept: its night mode is the system's now, which may have changed since.
     */
    fun load(context: Context): HostAppearance? = runCatching { fromStored(preferences(context).all) }.getOrNull()
        ?.let { copy -> if (copy.followsSystem) copy.copy(dark = systemDark()) else copy }

    /** Stores [appearance]; null clears the copy, so a missing host falls back to the system. */
    fun store(context: Context, appearance: HostAppearance?) {
        val editor = preferences(context).edit().clear()
        appearance?.let(::entries)?.forEach { (key, value) ->
            when (value) {
                is Int -> editor.putInt(key, value)
                is Boolean -> editor.putBoolean(key, value)
                else -> editor.putString(key, value.toString())
            }
        }
        editor.apply()
    }

    private fun preferences(context: Context) =
        (context.applicationContext ?: context).getSharedPreferences(FILE, Context.MODE_PRIVATE)
}

/**
 * The night mode of the process: the system's, or the recorded one while there is one. The
 * configuration of an Activity can still carry the old mode while a recorded one is being replaced.
 */
internal fun systemDark(): Boolean = Resources.getSystem().configuration.uiMode and
    Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

/**
 * Base of every standalone screen (roadmap D45: AppCompat + Material 3). Provider IO stays off the
 * main thread; an unavailable snapshot restores system appearance. The night mode is fixed on the
 * delegate before the locale-wrapped base context is attached, so AppCompat never drops the locale.
 */
abstract class HostAppearanceActivity : AppCompatActivity() {
    protected open val dialogTheme = false
    /**
     * Dialog screens have no starting window of their own and do not record the night mode: a changed mode makes the
     * system relaunch the screen, and the other screens record it anyway.
     */
    private val recordsNightMode get() = !dialogTheme
    private var applied: HostAppearance? = null
    internal val appearance get() = applied
    /** Runtime palette and component builders for this screen. */
    internal val kit: Kit by lazy { Kit(this, AgentPalette.resolve(this, applied)) }
    internal val palette: AgentPalette get() = kit.palette
    private lateinit var systemContext: Context
    private var appearanceGeneration = 0
    private var interacted = false
    protected open fun hasUnconfirmedDialog(): Boolean = false
    private val processConfiguration = object : ComponentCallbacks {
        /**
         * The process can get its new night mode after a screen was recreated for it, with no further
         * callback to the screen.
         */
        override fun onConfigurationChanged(newConfig: Configuration) {
            val resumed = lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
            if (resumed && !hasUnconfirmedDialog() && appearanceChanged()) recreate()
        }

        @Deprecated("Deprecated in Java")
        override fun onLowMemory() = Unit
    }
    override fun onUserInteraction() { interacted = true; super.onUserInteraction() }
    override fun attachBaseContext(newBase: Context) {
        systemContext = newBase
        if (recordsNightMode) ApplicationNightModeSync.sync(newBase)
        applied = AppearancePreferences.screen(newBase)
        val dark = applied?.dark ?: (newBase.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
        delegate.localNightMode = if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        super.attachBaseContext(applied?.wrap(newBase) ?: newBase)
    }
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        val dark = applied?.dark ?: (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
        setTheme(if (dialogTheme) {
            if (dark) R.style.Theme_ThreeStoveAgent_Dialog_Dark else R.style.Theme_ThreeStoveAgent_Dialog_Light
        } else if (dark) R.style.Theme_ThreeStoveAgent_Dark else R.style.Theme_ThreeStoveAgent_Light)
        super.onCreate(savedInstanceState)
        LauncherIcons.normalizeAsync(this)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { navigateBack() }
        })
        // PhoneWindow.getInsetsController() on Android 13 dereferences its decor directly.
        // Materialize it before querying the controller, even before setContentView().
        val decor = window.decorView
        val background = if (dialogTheme) palette.surface else palette.background
        // Dialog screens get a rounded, inset surface like Material dialogs; full screens a flat background.
        window.setBackgroundDrawable(if (dialogTheme) android.graphics.drawable.InsetDrawable(
            kit.roundedFill(palette.surface, io.github.supermonster003.autojs6.plugin.three.stove.agent.ui.kit.Ui.RADIUS_SHEET), kit.dp(16))
            else android.graphics.drawable.ColorDrawable(palette.background))
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = background
        window.navigationBarColor = if (Build.VERSION.SDK_INT >= 26) background else 0xff121212.toInt()
        if (Build.VERSION.SDK_INT >= 30) window.insetsController?.setSystemBarsAppearance(
            if (dark) 0 else android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
            android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS)
        else decor.systemUiVisibility = if (dark) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            if (Build.VERSION.SDK_INT >= 26) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
    }
    override fun onResume() {
        super.onResume()
        interacted = false
        if (!hasUnconfirmedDialog() && appearanceChanged()) {
            recreate()
            return
        }
        val expected = ++appearanceGeneration
        HostAppearance.worker.execute {
            val next = HostAppearance.reader(applicationContext)
            runOnUiThread {
                if (expected == appearanceGeneration && !isFinishing && !isDestroyed) {
                    HostAppearance.accept(applicationContext, next)
                    if (!interacted && !hasUnconfirmedDialog() && appearanceChanged()) recreate()
                }
            }
        }
    }
    override fun onPause() { appearanceGeneration++; super.onPause() }
    override fun onStart() { super.onStart(); applicationContext.registerComponentCallbacks(processConfiguration) }
    override fun onStop() { applicationContext.unregisterComponentCallbacks(processConfiguration); super.onStop() }
    /**
     * A process started under a recorded night mode sees that mode as the system's, so AutoJs6 beginning to follow the
     * system looks like no change until the new mode is recorded.
     */
    private fun appearanceChanged() =
        applied != AppearancePreferences.screen(systemContext) || recordsNightMode && ApplicationNightModeSync.pending(this)
    /** A changed appearance reaches the system before the relaunch, so both land together. */
    override fun recreate() {
        if (recordsNightMode) ApplicationNightModeSync.sync(this)
        super.recreate()
    }
    /** Toolbar navigation and system back both land here; screens with drafts override it. */
    open fun navigateBack() { finish() }
}
