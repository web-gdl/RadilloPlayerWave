package com.radillo.playerwave.ui.settings

import android.app.AlertDialog
import android.widget.Toast
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import android.net.Uri
import com.radillo.playerwave.data.backup.CollectionsBackupManager
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.radillo.playerwave.BuildConfig
import com.radillo.playerwave.R
import com.radillo.playerwave.core.model.ThemeMode
import com.radillo.playerwave.core.settings.PlaybackSettings
import com.radillo.playerwave.databinding.FragmentSettingsBinding
import com.radillo.playerwave.ui.common.collectWhenStarted
import com.radillo.playerwave.ui.diagnostics.DiagnosticsFragment
import com.radillo.playerwave.player.audiofx.SystemEqualizer
import com.radillo.playerwave.ui.common.chooseSystemEqualizer
import com.radillo.playerwave.ui.common.openSystemEqualizer
import com.radillo.playerwave.ui.library.scanSummary
import com.radillo.playerwave.ui.navigator
import dagger.hilt.android.AndroidEntryPoint

/** Bibliotecas de terceros incluidas en el APK (ver docs/DEPENDENCIES.md). */
private val ThirdPartyLicenses = listOf(
    "Kotlin y kotlinx.coroutines" to "Apache 2.0",
    "AndroidX (Core, Fragment, RecyclerView, Lifecycle, Room, Palette)" to "Apache 2.0",
    "AndroidX Media3 (ExoPlayer, MediaSession)" to "Apache 2.0",
    "Dagger Hilt" to "Apache 2.0",
    "Iconos derivados de Material Icons" to "Apache 2.0",
)

@AndroidEntryPoint
class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private val viewModel: SettingsViewModel by viewModels()

    @Inject lateinit var collectionsBackup: CollectionsBackupManager

    private val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) exportBackup(uri)
    }
    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importBackup(uri)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentSettingsBinding.bind(view)
        b.btnBack.setOnClickListener { navigator.back() }
        b.rowEqualizer.setOnClickListener { openSystemEqualizer() }
        val showEqualizerApp = {
            b.equalizerAppValue.text = SystemEqualizer.chosen(requireContext())?.label ?: getString(R.string.equalizer_app_auto)
        }
        showEqualizerApp()
        b.rowEqualizerApp.setOnClickListener { chooseSystemEqualizer(openAfter = false, onChosen = showEqualizerApp) }
        b.rowDiagnostics.setOnClickListener { navigator.push(DiagnosticsFragment()) }
        b.rowLicenses.setOnClickListener { showLicenses() }
        b.rowRescan.setOnClickListener { viewModel.rescan() }
        b.rowBackupExport.setOnClickListener { launchSafely { exportLauncher.launch(CollectionsBackupManager.FILE_NAME) } }
        b.rowBackupImport.setOnClickListener { launchSafely { importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) } }
        b.switchKeepPlaying.setOnCheckedChangeListener { _, checked -> if (!binding) viewModel.setKeepPlaying(checked) }
        collectWhenStarted(viewModel.keepPlaying) { bind { b.switchKeepPlaying.isChecked = it } }
        b.rowCrossfade.setOnClickListener { chooseCrossfade() }
        collectWhenStarted(viewModel.crossfadeSeconds) { seconds ->
            b.crossfadeValue.text = crossfadeLabel(seconds)
            // Sin crossfade el interruptor no hace nada: se ve apagado y no se puede tocar.
            b.switchCrossfadeSkip.isEnabled = seconds > 0
            b.switchCrossfadeSkip.alpha = if (seconds > 0) 1f else 0.5f
        }
        b.switchCrossfadeSkip.setOnCheckedChangeListener { _, checked -> if (!binding) viewModel.setCrossfadeOnSkip(checked) }
        collectWhenStarted(viewModel.crossfadeOnSkip) { bind { b.switchCrossfadeSkip.isChecked = it } }
        collectWhenStarted(viewModel.isScanning) { scanning ->
            b.rowRescan.isEnabled = !scanning
            b.rowRescan.alpha = if (scanning) 0.5f else 1f
            b.rescanHint.setText(if (scanning) R.string.empty_scanning else R.string.settings_rescan_hint)
        }
        collectWhenStarted(viewModel.scanResults) { result ->
            val ctx = requireContext()
            Toast.makeText(ctx, ctx.scanSummary(result), Toast.LENGTH_SHORT).show()
        }
        b.versionText.text = getString(R.string.app_name) + " · " + getString(R.string.settings_version, BuildConfig.VERSION_NAME)
        b.profileText.setText(if (viewModel.profile.lowEnd) R.string.diag_profile_low_end_short else R.string.diag_profile_normal)

        val themeViews = mapOf(ThemeMode.SYSTEM to b.themeSystem, ThemeMode.LIGHT to b.themeLight, ThemeMode.DARK to b.themeDark)
        themeViews.forEach { (mode, v) -> v.setOnClickListener { viewModel.setThemeMode(mode) } }
        b.switchArtworkColors.setOnCheckedChangeListener { _, checked -> if (!binding) viewModel.setArtworkColors(checked) }
        b.switchWaveformSeek.setOnCheckedChangeListener { _, checked -> if (!binding) viewModel.setWaveformSeek(checked) }
        b.switchLandscape.setOnCheckedChangeListener { _, checked -> if (!binding) viewModel.setLockLandscape(checked) }

        collectWhenStarted(viewModel.settings) { s ->
            themeViews.forEach { (mode, v) -> v.isSelected = mode == s.themeMode }
            bind {
                b.switchArtworkColors.isChecked = s.artworkColors
                b.switchWaveformSeek.isChecked = s.waveformSeek
                b.switchLandscape.isChecked = s.lockLandscape ?: viewModel.profile.fixedLandscape
            }
        }
    }

    /**
     * Mientras se reflejan los valores guardados, los cambios de los interruptores no se toman
     * como del usuario. (Antes se usaba `isPressed`, que falla con la rueda o el mando del equipo:
     * al soltar la tecla el estado «pulsado» se limpia antes del clic.)
     */
    private var binding = false

    private inline fun bind(block: () -> Unit) {
        binding = true
        try {
            block()
        } finally {
            binding = false
        }
    }

    /** Algunos estéreos no traen el selector de archivos del sistema. */
    private inline fun launchSafely(block: () -> Unit) {
        try {
            block()
        } catch (e: android.content.ActivityNotFoundException) {
            toast(getString(R.string.backup_failed))
        }
    }

    private fun toast(text: String) = Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show()

    private fun exportBackup(uri: Uri) {
        val resolver = requireContext().contentResolver
        viewLifecycleOwner.lifecycleScope.launch {
            val saved = runCatching {
                resolver.openOutputStream(uri, "wt")?.use { collectionsBackup.exportTo(it) }
            }.getOrNull()
            if (!isAdded) return@launch
            toast(if (saved == null) getString(R.string.backup_failed) else getString(R.string.backup_exported, saved.favorites.size, saved.playlists.size))
        }
    }

    private fun importBackup(uri: Uri) {
        val resolver = requireContext().contentResolver
        viewLifecycleOwner.lifecycleScope.launch {
            val outcome = runCatching { resolver.openInputStream(uri)?.use { collectionsBackup.importFrom(it) } }
            if (!isAdded) return@launch
            val result = outcome.getOrNull()
            when {
                outcome.isFailure -> toast(getString(R.string.backup_failed))
                result == null -> toast(getString(R.string.backup_invalid))
                else -> {
                    val message = buildString {
                        append(getString(R.string.backup_imported, result.favoritesAdded, result.playlistsCreated, result.tracksAdded))
                        if (result.pending.trackCount > 0) append("\n\n").append(getString(R.string.backup_imported_pending, result.pending.trackCount))
                    }
                    AlertDialog.Builder(requireContext())
                        .setTitle(R.string.settings_backup_import)
                        .setMessage(message)
                        .setPositiveButton(R.string.action_close, null)
                        .show()
                }
            }
        }
    }

    private fun crossfadeLabel(seconds: Int): String =
        if (seconds <= 0) getString(R.string.settings_crossfade_off) else getString(R.string.settings_crossfade_seconds, seconds)

    /** Lista corta de duraciones (apagado, 2…12 s): se elige de un toque y se cierra sola. */
    private fun chooseCrossfade() {
        val options = PlaybackSettings.CROSSFADE_OPTIONS
        val labels = options.map(::crossfadeLabel).toTypedArray()
        val current = options.indexOf(viewModel.crossfadeSeconds.value).coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_crossfade)
            .setSingleChoiceItems(labels, current) { dialog, which ->
                viewModel.setCrossfadeSeconds(options[which])
                dialog.dismiss()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun showLicenses() {
        val text = buildString {
            append(getString(R.string.settings_licenses_intro))
            append("\n\n")
            ThirdPartyLicenses.forEach { (name, license) -> append("• ").append(name).append(" — ").append(license).append('\n') }
        }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_licenses)
            .setMessage(text)
            .setPositiveButton(R.string.action_close, null)
            .show()
    }
}
