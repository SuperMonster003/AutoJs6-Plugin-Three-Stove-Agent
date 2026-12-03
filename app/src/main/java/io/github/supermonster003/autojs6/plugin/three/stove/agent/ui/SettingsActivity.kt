package io.github.supermonster003.autojs6.plugin.three.stove.agent.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.text.format.Formatter
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.google.gson.JsonObject
import io.github.supermonster003.autojs6.plugin.three.stove.agent.R
import io.github.supermonster003.autojs6.plugin.three.stove.agent.ThreeStoveAgentPlugin
import io.github.supermonster003.autojs6.plugin.three.stove.agent.threeStoveAgentPluginRuntimeInfo
import io.github.supermonster003.autojs6.plugin.three.stove.agent.catalog.ToolGroup
import io.github.supermonster003.autojs6.plugin.three.stove.agent.store.AgentSettings
import io.github.supermonster003.autojs6.plugin.three.stove.agent.model.*
import io.github.supermonster003.autojs6.plugin.three.stove.agent.runner.BudgetLimits
import io.github.supermonster003.autojs6.plugin.three.stove.agent.speech.ResidentScreen
import io.github.supermonster003.autojs6.plugin.three.stove.agent.store.SettingsCodec
import io.github.supermonster003.autojs6.plugin.three.stove.agent.ui.kit.*
import io.github.supermonster003.autojs6.plugin.three.stove.agent.update.*

/**
 * Settings modelled on 3-Stone AI: every change applies at once (no Save button). Appearance is a
 * UI-process preference; task settings are whole-object saves through [SettingsUpdater]. The overflow menu opens
 * the general settings page that AutoJs6 6.8.1 and later show for this plugin (plugin-center P21.8, Q100 B); the item
 * is hidden when AutoJs6 cannot resolve that page.
 * zh-CN: 设置页仿照 3-Stone AI: 每项更改立即生效 (没有保存按钮). 外观是界面进程的偏好; 任务设置经 [SettingsUpdater]
 * 整体保存. 溢出菜单打开 AutoJs6 6.8.1 及以上版本为本插件提供的通用设置页 (plugin-center P21.8, Q100 B);
 * AutoJs6 解析不到该页时不显示此项.
 */
class SettingsActivity : HostAppearanceActivity() {
    private lateinit var connection: SettingsConnection
    internal lateinit var scaffold: Scaffold; private set
    internal lateinit var updates: AppUpdateCoordinator; private set
    /** The last opened dialog or bottom sheet, exposed for instrumentation. */
    internal var prompt: AlertDialog? = null; private set
    internal var sheet: SheetHandle? = null; private set
    internal lateinit var access: ChoiceRow
    internal lateinit var updater: SettingsUpdater
    private var snapshot: JsonObject? = null
    internal var awaitingOverlayPermission = false
    internal val rows = linkedMapOf<String, SettingRow>()
    private val groupRows = linkedMapOf<String, SettingRow>()
    private val limitRows = linkedMapOf<String, SettingRow>()
    private val alertRows = linkedMapOf<String, SettingRow>()
    private var editingCompletionAlerts = false
    private var alertSheetGeneration = 0
    internal val clearButtons = linkedMapOf<String, View>()
    internal lateinit var fullAccessNote: Banner
    internal var voiceMacawDivider: View? = null
    internal lateinit var resident: ResidentSettingsSection; private set
    private val residentScreen = ResidentScreen(this)
    internal lateinit var appearancePreferences: AppearancePreferences
    private var generalSettingsAvailable = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        awaitingOverlayPermission = savedInstanceState?.getBoolean("overlayPermission") == true
        appearancePreferences = AppearancePreferences.read(this)
        updates = AppUpdateCoordinator(this, threeStoveAgentPluginRuntimeInfo().versionName)
        updater = SettingsUpdater(::save, ::renderSettings) {
            kit.snackbar(scaffold.root, getString(R.string.settings_error)); refresh()
        }
        scaffold = buildScaffold(getString(R.string.settings_title))
        resident = ResidentSettingsSection(this).apply { awaitingOverlay = savedInstanceState?.getBoolean("residentOverlay") == true }
        buildPage(scaffold.content)
        setContentView(scaffold.root)
        connection = SettingsConnection(this, ::refresh)
        // Other resident listeners open this screen through the exported alias (roadmap D73), the notifications with the extra.
        if (savedInstanceState == null && (intent.getStringExtra(EXTRA_FOCUS) == FOCUS_RESIDENT ||
                intent.component?.className == packageName + RESIDENT_SETTINGS_ALIAS)) {
            val row = rows.getValue("resident").view
            row.post { scaffold.scroll?.scrollTo(0, row.top) }
        }
    }
    // A visible settings screen resumes an enabled resident listener (D67), once the user is at the phone (D102).
    override fun onStart() { super.onStart(); connection.start(); residentScreen.onStart() }
    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); residentScreen.onWindowFocusChanged(hasFocus) }
    override fun onStop() {
        residentScreen.onStop()
        resident.stop()
        connection.stop(); updates.cancel(); prompt?.dismiss(); prompt = null
        sheet?.dialog?.dismiss(); sheet = null
        super.onStop()
    }
    override fun hasUnconfirmedDialog() = prompt?.isShowing == true || sheet?.dialog?.isShowing == true || resident.dialog?.isShowing == true
    override fun onDestroy() { updates.close(); super.onDestroy() }
    override fun onResume() {
        super.onResume()
        residentScreen.onResume()
        refreshSpeechRows()
        resident.resume()
        if (awaitingOverlayPermission) {
            awaitingOverlayPermission = false
            if (Settings.canDrawOverlays(this)) updater.apply { it.withFloating(true) }
            else kit.snackbar(scaffold.root, getString(R.string.floating_permission_required))
        }
        // AutoJs6 may have been installed, updated or removed while this page was away.
        if (canOpenGeneralSettings() != generalSettingsAvailable) invalidateOptionsMenu()
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // The general settings page of AutoJs6 brings this page back (CLEAR_TOP | SINGLE_TOP) instead of opening a
        // second one; the page keeps its state and scroll position.
        setIntent(intent)
    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(Menu.NONE, R.id.settings_open_general_settings, Menu.NONE, R.string.settings_open_general_settings)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)
        return super.onCreateOptionsMenu(menu)
    }
    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        generalSettingsAvailable = canOpenGeneralSettings()
        menu.findItem(R.id.settings_open_general_settings)?.isVisible = generalSettingsAvailable
        return super.onPrepareOptionsMenu(menu)
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.settings_open_general_settings) return super.onOptionsItemSelected(item)
        openGeneralSettings(); return true
    }

    /** The general settings page that AutoJs6 shows for this plugin (plugin-center P17). */
    private fun generalSettingsIntent(): Intent = Intent(ACTION_HOST_PLUGIN_SETTINGS)
        .setPackage(ThreeStoveAgentPlugin.HOST_PACKAGE_NAME)
        .putExtra(EXTRA_HOST_PLUGIN_PACKAGE, packageName)

    /** AutoJs6 6.8.0 and earlier have no such page, so the menu item stays hidden. */
    internal fun canOpenGeneralSettings(): Boolean = packageManager.resolveActivity(generalSettingsIntent(), 0) != null

    /**
     * Opens the general page in this task (no NEW_TASK), so Back returns here; when this page was opened from the
     * general page, AutoJs6 returns to that one instead of stacking another. AutoJs6 shows its own message when it
     * refuses the request; a build signed with another key resolves the page but the system refuses the start.
     */
    private fun openGeneralSettings() {
        try {
            startActivity(generalSettingsIntent())
        } catch (_: SecurityException) {
        } catch (_: ActivityNotFoundException) {
            invalidateOptionsMenu()
        }
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("overlayPermission", awaitingOverlayPermission); outState.putBoolean("residentOverlay", resident.awaitingOverlay)
        super.onSaveInstanceState(outState)
    }

    /** Recognizers may be installed, removed or switched off while the page is away, so both rows follow on every resume. */
    internal fun refreshSpeechRows() {
        rows.getValue("voice").setSummary(getString(if (SpeechInput.available(this)) R.string.settings_voice_note else R.string.settings_voice_unavailable))
        val macaw = rows.getValue("voice-macaw"); val visibility = if (SpeechInput.macawAvailable(this)) View.VISIBLE else View.GONE
        macaw.view.visibility = visibility; voiceMacawDivider?.visibility = visibility
        macaw.switch!!.isChecked = SpeechPreferences(this).preferMacaw; macaw.refreshDescription()
    }

    internal fun choose(title: Int, labels: List<Int>, selection: Int, selected: (Int) -> Unit) {
        prompt = kit.confirmedChoiceDialog(getString(title), labels.map(::getString), selection, selected)
    }
    internal fun open(type: Class<*>) { startActivity(Intent(this, type)) }

    internal fun launcherIcons() {
        val labels = launcherIconLabels.mapIndexed { index, resource ->
            val title = getString(resource)
            val note = when (LauncherIconMode.entries[index]) {
                LauncherIconMode.AUTO -> getString(R.string.launcher_icon_auto_note)
                LauncherIconMode.TRANSPARENT -> getString(R.string.launcher_icon_transparent_note)
                else -> null
            }
            if (note == null) title else android.text.SpannableString("$title\n$note").apply {
                setSpan(android.text.style.RelativeSizeSpan(14f / 16f), title.length + 1, length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        prompt = kit.confirmedChoiceDialog(getString(R.string.launcher_icon_title), labels, LauncherIcons.current(this).ordinal) { index ->
            runCatching { LauncherIcons.select(this, LauncherIconMode.entries[index]) }
                .onSuccess { kit.snackbar(scaffold.root, getString(R.string.launcher_icon_applied_note)) }
                .onFailure { kit.snackbar(scaffold.root, getString(R.string.launcher_icon_failed)) }
            rows.getValue("launcher-icon").setSummary(getString(launcherIconLabels[LauncherIcons.current(this).ordinal]))
        }.also { dialog -> dialog.listView.post { dialog.listView.setSelection(0) } }
    }

    internal fun saveAppearance(value: AppearancePreferences) {
        runCatching { value.save(this) }.onSuccess { appearancePreferences = value; recreate() }
            .onFailure { kit.snackbar(scaffold.root, getString(R.string.settings_error)) }
    }
    internal fun themeColors() {
        prompt = ThemeColorChooser.show(this, appearancePreferences.color,
            HostAppearance.cached?.primary ?: AppearancePreferences.DEFAULT_COLOR,
            ThemeColorChooser.Palette(palette.accent, palette.surface, palette.text, palette.muted, palette.outline),
            ThemeColorChooser.Labels(getString(R.string.app_settings_theme_color), getString(R.string.app_settings_follow_autojs6),
            getString(R.string.theme_picker_presets), getString(R.string.theme_picker_custom),
            getString(R.string.theme_picker_input), getString(R.string.theme_picker_invalid), getString(R.string.theme_picker_preview))) { color -> saveAppearance(appearancePreferences.copy(color = color)) }
    }

    private fun request(operation: String, fields: JsonObject = JsonObject(), complete: (JsonObject) -> Unit) {
        fields.addProperty("operation", operation)
        connection.query(fields) { result -> result.onSuccess(complete).onFailure { kit.snackbar(scaffold.root, getString(R.string.settings_error)) } }
    }
    private fun refresh() { request("get") { value -> snapshot = value; renderSnapshot(value); updater.load(SettingsCodec.decode(value.getAsJsonObject("settings").toString())) } }
    private fun save(settings: io.github.supermonster003.autojs6.plugin.three.stove.agent.store.AgentSettings, done: (Boolean) -> Unit) {
        connection.query(jsonObject("operation" to "save".json(), "settings" to SettingsCodec.json(settings))) { done(it.isSuccess) }
    }

    private fun renderSnapshot(value: JsonObject) {
        rows.getValue("default").setSummary(presetLabel(value.string("defaultName").orEmpty()))
        val busy = value.flag("busy") == true
        for ((kind, key) in listOf("history" to "historyData", "presets" to "presetData", "memory" to "memoryData")) {
            val statistics = value.getAsJsonObject(key)
            rows.getValue("data-$kind").setSummary(getString(R.string.settings_data_summary, (statistics.number("count") ?: 0).toInt(),
                Formatter.formatShortFileSize(this, statistics.number("bytes") ?: 0)))
            clearButtons.getValue(kind).isEnabled = !busy
        }
        for (key in SETTING_KEYS) rows.getValue(key).setEnabled(true)
    }
    private fun renderSettings(draft: SettingsDraft) {
        val settings = draft.settings
        if (access.selectedIndex != draft.accessMode.ordinal) access.select(draft.accessMode.ordinal)
        if (draft.accessMode == AccessMode.FULL) fullAccessNote.view.visibility = View.VISIBLE else fullAccessNote.hide()
        rows.getValue("tool-groups").setSummary(getString(R.string.settings_tool_groups_summary, settings.toolGroups.size, ToolGroup.entries.size))
        groupRows.forEach { (id, row) -> row.switch!!.isChecked = id in settings.toolGroups }
        val defaults = BudgetLimits.defaults(false)
        fun count(key: String, fallback: Long) = (draft.limit(key) ?: fallback).toString()
        rows.getValue("limits").setSummary(getString(R.string.settings_limits_summary, count("maxSteps", defaults.maxSteps.toLong()),
            count("maxModelCalls", defaults.maxModelCalls.toLong()), getString(R.string.settings_minutes, draft.durationMinutes() ?: defaults.maxDurationMs / 60_000),
            count("maxTotalTokens", defaults.maxTotalTokens)))
        limitRows.forEach { (key, row) -> row.setSummary(limitSummary(draft, key)) }
        rows.getValue("risk").setSummary(getString(R.string.settings_risk_summary, settings.riskPackages.size, settings.riskKeywords.size))
        rows.getValue("voice").switch!!.isChecked = settings.voice
        rows.getValue("alerts-failure").setSummary(alertSummary(settings.failureAlerts))
        rows.getValue("alerts-completion").setSummary(alertSummary(settings.completionAlerts))
        val channels = if (editingCompletionAlerts) settings.completionAlerts else settings.failureAlerts
        alertRows.forEach { (channel, row) -> row.switch!!.isChecked = channel in channels }
        rows.getValue("floating").switch!!.isChecked = settings.floating && Settings.canDrawOverlays(this)
        rows.values.forEach(SettingRow::refreshDescription)
    }
    private fun presetLabel(name: String) = if (name == "default") getString(R.string.workbench_default_preset) else name

    private fun alertSummary(channels: Set<String>): String = alertLabels.filterKeys { it in channels }.values
        .map(::getString).joinToString(" / ").ifEmpty { getString(R.string.settings_alerts_none) }

    internal fun alertChannels(completion: Boolean) {
        val settings = updater.current?.settings ?: return
        val generation = ++alertSheetGeneration
        sheet?.dialog?.dismiss()
        editingCompletionAlerts = completion
        alertRows.clear()
        val handle = kit.bottomSheet(getString(if (completion) R.string.settings_alerts_completion else R.string.settings_alerts_failure),
            onDismiss = { if (generation == alertSheetGeneration) alertRows.clear() })
        val channels = if (completion) settings.completionAlerts else settings.failureAlerts
        for ((channel, label) in alertLabels) {
            val row = kit.switchRow(getString(label), null, null, channel in channels, "alert-$channel") { enabled ->
                if (!updater.apply { if (completion) it.withCompletionAlert(channel, enabled) else it.withFailureAlert(channel, enabled) })
                    alertRows[channel]?.switch?.isChecked = !enabled
            }
            alertRows[channel] = row; handle.content.addView(row.view)
        }
        handle.content.addView(kit.pageCaption(getString(if (completion) R.string.settings_completion_alerts_note else R.string.settings_alerts_note)))
        sheet = handle
    }

    internal fun defaultPreset() {
        val names = snapshot?.getAsJsonArray("presets")?.map { it.asString } ?: return
        prompt = kit.singleChoiceDialog(getString(R.string.settings_default_preset), names.map(::presetLabel), names.indexOf(snapshot?.string("defaultName"))) {
            request("default", jsonObject("name" to names[it].json())) { refresh() }
        }
    }
    internal fun toolGroups() {
        val draft = updater.current ?: return
        groupRows.clear()
        val handle = kit.bottomSheet(getString(R.string.presets_tools), onDismiss = { groupRows.clear() })
        ToolGroup.entries.forEach { group ->
            val row = kit.switchRow(ToolPresentation.groupLabel(this@SettingsActivity, group), null, null, group.id in draft.settings.toolGroups, "group-${group.id}") { enabled ->
                if (!updater.apply { it.withGroup(group.id, enabled) }) groupRows[group.id]?.switch?.isChecked = !enabled
            }
            groupRows[group.id] = row; handle.content.addView(row.view)
        }
        handle.content.addView(kit.pageCaption(getString(R.string.settings_ocr_note)))
        handle.content.addView(kit.pageCaption(getString(R.string.settings_plugin_tools_note)))
        sheet = handle
    }
    internal fun limits() {
        val draft = updater.current ?: return
        limitRows.clear()
        val handle = kit.bottomSheet(getString(R.string.ui_budget), minHeightFraction = 0.4f, onDismiss = { limitRows.clear() })
        for (key in listOf("maxSteps", "maxModelCalls", SettingsDraft.DURATION, "maxTotalTokens")) {
            val tag = if (key == SettingsDraft.DURATION) "limit-maxDuration" else "limit-$key"
            val row = kit.settingRow(getString(limitLabels.getValue(key)), limitSummary(draft, key), null, tag) { editLimit(key) }
            limitRows[key] = row; handle.content.addView(row.view)
        }
        handle.content.addView(kit.pageCaption(getString(R.string.settings_limits_note)))
        sheet = handle
    }
    private fun limitSummary(draft: SettingsDraft, key: String): String {
        val defaults = BudgetLimits.defaults(false)
        return if (key == SettingsDraft.DURATION) draft.durationMinutes()?.let { getString(R.string.settings_minutes, it) }
            ?: getString(R.string.settings_limit_automatic, getString(R.string.settings_minutes, defaults.maxDurationMs / 60_000))
        else draft.limit(key)?.toString() ?: getString(R.string.settings_limit_automatic, when (key) {
            "maxSteps" -> defaults.maxSteps.toString(); "maxModelCalls" -> defaults.maxModelCalls.toString(); else -> defaults.maxTotalTokens.toString()
        })
    }
    internal fun editLimit(key: String) {
        val draft = updater.current ?: return
        val duration = key == SettingsDraft.DURATION
        val ceiling = if (duration) SettingsDraft.MAX_DURATION_MINUTES else SettingsCodec.ceilings.getValue(key)
        val current = if (duration) draft.durationMinutes() else draft.limit(key)
        val label = getString(limitLabels.getValue(key))
        prompt = kit.inputDialog(label, current?.toString(), hint = label, inputType = InputType.TYPE_CLASS_NUMBER, maxLength = 9,
            neutral = getString(R.string.history_auto) to { applyLimit(key, null) },
            validate = { value -> if (value.trim().toLongOrNull()?.let { it in 1..ceiling } == true) null else getString(R.string.ui_budget_invalid, ceiling) },
        ) { value -> applyLimit(key, value.trim().toLong()) }
    }
    private fun applyLimit(key: String, value: Long?) {
        updater.apply { if (key == SettingsDraft.DURATION) it.withDurationMinutes(value) else it.withLimit(key, value) }
    }
    internal fun clearData(kind: String, title: Int) {
        prompt = kit.confirmDialog(getString(title), getString(if (kind == "presets") R.string.settings_clear_presets else R.string.settings_clear_confirm),
            getString(R.string.settings_clear), destructive = true) { request("clear", jsonObject("store" to kind.json())) { refresh() } }
    }
    internal fun ignoredUpdates() {
        val settings = AppUpdateSettings(this)
        val ignored = settings.ignored.sorted()
        prompt = if (ignored.isEmpty()) kit.messageDialog(getString(R.string.app_update_manage_ignored), getString(R.string.app_update_no_ignored))
        else kit.multiChoiceDialog(getString(R.string.app_update_manage_ignored), ignored, BooleanArray(ignored.size), getString(R.string.app_update_stop_ignoring)) { selected ->
            settings.unignore(ignored.filterIndexed { index, _ -> selected[index] })
            rows.getValue("update-ignored").setSummary(getString(R.string.app_update_ignored_count, AppUpdateSettings(this).ignored.size))
        }
    }

    companion object {
        internal val launcherIconLabels = listOf(R.string.launcher_icon_light, R.string.launcher_icon_dark,
            R.string.launcher_icon_auto, R.string.launcher_icon_transparent)
        private val alertLabels = linkedMapOf(AgentSettings.ALERT_NOTIFICATION to R.string.settings_alert_notification,
            AgentSettings.ALERT_TOAST to R.string.settings_alert_toast, AgentSettings.ALERT_DIALOG to R.string.settings_alert_dialog)
        internal val languageLabels = listOf(R.string.app_settings_follow_autojs6, R.string.app_settings_follow_system,
            R.string.app_language_zh_hans, R.string.app_language_zh_hant_hk, R.string.app_language_zh_hant_tw, R.string.app_language_en,
            R.string.app_language_fr, R.string.app_language_es, R.string.app_language_ja, R.string.app_language_ko, R.string.app_language_ru, R.string.app_language_ar)
        internal val modeLabels = listOf(R.string.app_settings_follow_autojs6, R.string.app_settings_follow_system,
            R.string.app_settings_always_light, R.string.app_settings_always_dark)
        /** Opens the screen at the resident listener rows (notifications of roadmap D76). */
        internal const val EXTRA_FOCUS = "focus"
        internal const val FOCUS_RESIDENT = "resident"
        /** The exported alias other resident listeners open (D73). */
        private const val RESIDENT_SETTINGS_ALIAS = ".speech.ResidentListenerSettings"
        // The general settings page of AutoJs6 6.8.1 and later (plugin-center P17); literal values, as AutoJs6 declares
        // them, since the plugin builds against the 6.8.0 protocol AARs.
        // zh-CN: AutoJs6 6.8.1 及以上版本的通用设置页 (plugin-center P17); 插件按 6.8.0 协议 AAR 构建, 故按宿主声明写成字面量.
        internal const val ACTION_HOST_PLUGIN_SETTINGS = "org.autojs.autojs6.action.PLUGIN_SETTINGS"
        internal const val EXTRA_HOST_PLUGIN_PACKAGE = "packageName"
        private val limitLabels = mapOf("maxSteps" to R.string.presets_steps, "maxModelCalls" to R.string.presets_calls,
            SettingsDraft.DURATION to R.string.settings_duration_minutes, "maxTotalTokens" to R.string.presets_tokens)
    }
}

/** Rows that follow the private settings snapshot; disabled until it loads. */
internal val SETTING_KEYS = listOf("default", "confirmation-mode", "tool-groups", "limits", "risk", "voice", "floating",
    "alerts-failure", "alerts-completion")
