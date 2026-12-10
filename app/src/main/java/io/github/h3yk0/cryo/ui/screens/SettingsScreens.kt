// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.material.icons.rounded.Favorite
import io.github.h3yk0.cryo.voice.VoiceEngineKind
import io.github.h3yk0.cryo.voice.VoiceSettings
import io.github.h3yk0.cryo.voice.WhisperModelStore
import io.github.h3yk0.cryo.ui.components.Expandable
import io.github.h3yk0.cryo.ui.components.CryoSheet
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Mic
import io.github.h3yk0.cryo.voice.WhisperEngine
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.Palette as PaletteIcon
import androidx.compose.material.icons.rounded.Celebration
import io.github.h3yk0.cryo.ui.theme.themeChoice
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.BuildConfig
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.AutoBackupSettings
import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.SuggestedCategory
import io.github.h3yk0.cryo.domain.CategorySuggestions
import io.github.h3yk0.cryo.data.SafFiles
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.notify.Reminders
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.AccountChips
import io.github.h3yk0.cryo.ui.components.ColorChooser
import io.github.h3yk0.cryo.ui.components.ConfirmDialog
import io.github.h3yk0.cryo.ui.components.CryoBadge
import io.github.h3yk0.cryo.ui.components.CryoCard
import io.github.h3yk0.cryo.ui.components.depthCard
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.fabLift
import io.github.h3yk0.cryo.ui.components.FieldLabel
import io.github.h3yk0.cryo.ui.components.CategoryBadge
import io.github.h3yk0.cryo.ui.components.IconPickerSheet
import io.github.h3yk0.cryo.ui.components.categoryIconLabel
import io.github.h3yk0.cryo.ui.components.demoMark
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.Segmented
import io.github.h3yk0.cryo.ui.components.SwitchRow
import io.github.h3yk0.cryo.ui.components.rememberLedger
import io.github.h3yk0.cryo.ui.tx.LoadingBox
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.rounded.Timer

/**
 * RF-BLQ-01 (ERR-039): ligar o bloqueio passa por ele uma vez, com a mesma pergunta de quando o app abre. A pessoa vê na hora
 * que funciona naquele aparelho, e a chave só liga se a digital, o rosto ou a senha do celular forem aceitos.
 */
fun confirmDeviceLock(ctx: Context, onOk: () -> Unit) {
    var c: Context? = ctx
    while (c is android.content.ContextWrapper && c !is androidx.fragment.app.FragmentActivity) c = c.baseContext
    // Sem a tela de verdade por trás (imagens de teste), não há a quem perguntar.
    val activity = c as? androidx.fragment.app.FragmentActivity ?: return onOk()
    val prompt = androidx.biometric.BiometricPrompt(
        activity, androidx.core.content.ContextCompat.getMainExecutor(activity),
        object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) = onOk()
        },
    )
    prompt.authenticate(
        androidx.biometric.BiometricPrompt.PromptInfo.Builder()
            .setTitle(Res.s(R.string.lock_desbloquear_cryo))
            .setSubtitle(Res.s(R.string.lock_use_sua_digital_rosto))
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build(),
    )
}

/** RF-BLQ-02: o nome de cada escolha de "Bloquear de novo". */
internal fun lockAfterLabel(seconds: Int): String = Res.s(
    when (seconds) {
        0 -> R.string.lock_again_now
        300 -> R.string.lock_again_5
        900 -> R.string.lock_again_15
        else -> R.string.lock_again_1
    },
)

fun canUseDeviceLock(ctx: Context): Boolean =
    BiometricManager.from(ctx).canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL,
    ) == BiometricManager.BIOMETRIC_SUCCESS

@Composable
fun SettingsScreen() {
    val c = LocalContainer.current
    val s = LocalSettings.current
    val nav = LocalNav.current
    val ctx = LocalContext.current
    val l = rememberLedger() ?: return LoadingBox()
    var editName by rememberSaveable { mutableStateOf(false) }
    var showLanguage by rememberSaveable { mutableStateOf(false) }
    var showCurrency by rememberSaveable { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<Backup.Restored?>(null) }
    var confirmErase by rememberSaveable { mutableStateOf(false) }
    var showMainAccount by rememberSaveable { mutableStateOf(false) }
    var showLockAfter by rememberSaveable { mutableStateOf(false) }
    var showSupport by rememberSaveable { mutableStateOf(false) }
    val autoBackup by c.autoBackup.flow.collectAsState(initial = null)
    // O bloqueio vale para o app inteiro (no modo de teste, vem dos ajustes de verdade).
    val lock by c.lockSettings.flow.collectAsState(initial = null)
    val devMode by c.dev.enabledFlow.collectAsState(initial = c.dev.enabled)
    var versionTaps by remember { mutableIntStateOf(0) }

    // RF-SEG-03: com a proteção ligada, a cópia sai trancada com a senha.
    val protectedBackups by c.backupProtection.enabled.collectAsState()
    var protecting by remember { mutableStateOf(false) }
    var showProtect by remember { mutableStateOf(false) }
    val exportJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) c.launch {
            val now = System.currentTimeMillis()
            // RF-SEG-03: com a proteção ligada, ou a cópia sai trancada ou não sai (nunca aberta sem a pessoa saber).
            val text = try {
                c.backupProtection.seal(Backup.export(c.repo.loadOnce(), exportedAt = now, testMode = c.sandbox, layouts = c.settings.current().layouts), now, c.sandbox)
            } catch (e: io.github.h3yk0.cryo.data.BackupProtection.Unavailable) {
                c.message(e.message ?: Res.s(R.string.settings_nao_foi_possivel_salvar))
                return@launch
            }
            val ok = writeText(ctx, uri, text)
            c.message(if (ok) Res.s(R.string.settings_backup_salvo) else Res.s(R.string.settings_nao_foi_possivel_salvar))
        }
    }
    val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) c.launch {
            val ok = writeText(ctx, uri, Backup.csv(c.repo.loadOnce(), LocalDate.now()))
            c.message(if (ok) Res.s(R.string.settings_planilha_exportada) else Res.s(R.string.settings_nao_foi_possivel_salvar))
        }
    }
    // RF-SEG-04: backup protegido pede a senha (ou abre sozinho com a chave deste aparelho).
    val openBackup = rememberBackupOpener { restored ->
        if (restored.testMode && !c.sandbox) c.message(Res.s(R.string.settings_este_backup_modo_teste)) else pendingImport = restored
    }
    val importJson = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) c.launch {
            try {
                val text = readBackupFile(ctx, uri)
                withContext(Dispatchers.Main) { openBackup(text) }
            } catch (e: IllegalArgumentException) {
                c.message(e.message ?: Res.s(R.string.settings_arquivo_invalido))
            } catch (e: Exception) {
                c.message(Res.s(R.string.settings_arquivo_invalido))
            }
        }
    }

    Scaffold(topBar = { CryoTopBar(Res.s(R.string.settings), onBack = nav::back) }, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp)) {
            // RF-AJU-13 (reforma visual da 1.6, LA13): um grupo por tipo, cada um no seu cartão (DS-PSI-04).
            item { Header(Res.s(R.string.settings_perfil)) }
            item {
                SettingsGroup {
                    SettingLink(Icons.Rounded.Person, Res.s(R.string.settings_seu_nome), s.userName.ifBlank { Res.s(R.string.settings_toque_para_dizer_como) }) { editName = true }
                }
            }

            item { Header(Res.s(R.string.settings_aparencia)) }
            item {
                SettingsGroup {
                    FieldLabel(Res.s(R.string.settings_tema))
                    Segmented(
                        listOf(ThemeMode.SYSTEM to Res.s(R.string.settings_automatico), ThemeMode.LIGHT to Res.s(R.string.settings_claro), ThemeMode.DARK to Res.s(R.string.settings_escuro)), s.themeMode,
                        { m -> c.launch { c.settings.setTheme(m) } },
                    )
                    Spacer(Modifier.height(8.dp))
                    // RF-TEM-01 (1.8, LA9): a cor do tema numa tela própria (as prontas, as do papel de parede e uma cor livre).
                    ThemeLink { nav.go(Routes.THEME) }
                    // RF-TEM-05 (1.8): o movimento do app, separado das animações das datas festivas.
                    SwitchRow(
                        Res.s(R.string.app_animations), s.appAnimations, { v -> c.launch { c.settings.setAppAnimations(v) } },
                        Res.s(R.string.app_animations_sub),
                    )
                    // RF-FES-01 (1.8, LA12): as datas festivas (os enfeites, as animações e os sons delas, e o ícone de época).
                    SettingLink(Icons.Rounded.Celebration, Res.s(R.string.festive_title), Res.s(R.string.festive_link_sub)) { nav.go(Routes.FESTIVE) }
                    // RF-ALC-05 (1.9, LA8, issue #11): o botão do meio da barra: a voz (como sempre) ou o "+" de escrever.
                    FieldLabel(Res.s(R.string.bar_button_title))
                    Segmented(
                        listOf(AppSettings.BAR_VOICE to Res.s(R.string.bar_button_voice), AppSettings.BAR_WRITE to Res.s(R.string.bar_button_write)),
                        s.barButton, { v -> c.launch { c.settings.setBarButton(v) } },
                    )
                    Text(
                        Res.s(if (s.barWrites) R.string.bar_button_write_sub else R.string.bar_button_voice_sub),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
                    )
                }
            }

            item { Header(Res.s(R.string.settings_idioma_moeda)) }
            item {
                SettingsGroup {
                    SettingLink(Icons.Rounded.Language, Res.s(R.string.locale_language_title), languageSummary(ctx)) { showLanguage = true }
                    SettingLink(Icons.Rounded.Payments, Res.s(R.string.locale_currency_title), currencySummary(ctx)) { showCurrency = true }
                }
            }

            item { Header(Res.s(R.string.settings_privacidade_seguranca)) }
            item {
                SettingsGroup {
                    SwitchRow(
                        Res.s(R.string.settings_bloquear_com_digital_ou), lock?.lockEnabled ?: s.lockEnabled,
                        { v ->
                            if (v && !canUseDeviceLock(ctx)) {
                                c.message(Res.s(R.string.settings_cadastre_digital_rosto_ou))
                            } else if (v) {
                                confirmDeviceLock(ctx) {
                                    c.launch { c.lockSettings.setLock(true); c.message(Res.s(R.string.settings_pede_desbloqueio_ao_abrir)) }
                                }
                            } else {
                                c.launch { c.lockSettings.setLock(false) }
                            }
                        },
                        Res.s(R.string.settings_pede_desbloqueio_ao_abrir),
                    )
                    // RF-BLQ-02 (1.7, LA2): com o bloqueio ligado, quando ele volta a pedir.
                    val lockOnNow = lock?.lockEnabled ?: s.lockEnabled
                    if (lockOnNow) {
                        val after = lock?.lockAfter ?: s.lockAfter
                        SettingLink(Icons.Rounded.Timer, Res.s(R.string.lock_again_title), lockAfterLabel(after)) { showLockAfter = true }
                    }
                    // RF-BLQ-09 (1.8, LA8): o modo privacidade fica sempre à vista, com ou sem o bloqueio. No Android 12 ou
                    // anterior, com o bloqueio ligado, ele vem ligado e travado (RF-BLQ-05).
                    val forced = io.github.h3yk0.cryo.domain.LockRules.privacyLocked(android.os.Build.VERSION.SDK_INT, lockOnNow)
                    SwitchRow(
                        Res.s(R.string.privacy_title), forced || (lock?.privacyMode ?: s.privacyMode),
                        { v -> if (!forced) c.launch { c.lockSettings.setPrivacyMode(v) } },
                        Res.s(if (forced) R.string.privacy_sub_old else R.string.privacy_sub),
                    )
                    SwitchRow(Res.s(R.string.hide_values), s.hideValues, { v -> c.launch { c.settings.setHideValues(v) } }, Res.s(R.string.settings_hide_values_hint, Money.HIDDEN))
                    // RF-SEG-03: a senha dos backups é segurança, então mora aqui (antes ficava no meio de "Seus dados").
                    SwitchRow(
                        Res.s(R.string.sec_protect_title), protectedBackups,
                        { on -> if (on) showProtect = true else { c.backupProtection.disable(); c.message(Res.s(R.string.sec_protect_disabled)) } },
                        subtitle = Res.s(if (protectedBackups) R.string.sec_protect_on else R.string.sec_protect_off),
                    )
                }
            }

            item { Header(Res.s(R.string.settings_lembretes)) }
            item { RemindersGroup { nav.go(Routes.ALERT_SETTINGS) } }

            item { Header(Res.s(R.string.settings_group_entries)) }
            item {
                // A conta principal numa folha: a escolha aparece só quando a pessoa quer mudar (DS-PSI-05).
                val main = s.defaultAccountId?.let { id -> l.activeAccounts.firstOrNull { it.id == id } }
                EntriesGroup(
                    main?.name ?: Res.s(R.string.settings_main_account_none),
                    onMainAccount = { showMainAccount = true }, onCategories = { nav.go(Routes.CATEGORIES) },
                )
            }

            // RF-VOZ-16: a voz é uma linha só; a escolha do ouvido e o modelo ficam em Ajustes › Voz.
            item { Header(Res.s(R.string.settings_group_voice)) }
            item { VoiceGroup { nav.go(Routes.VOICE_SETTINGS) } }

            item { Header(Res.s(R.string.settings_seus_dados)) }
            item {
                DataGroup(
                    c.sandbox, autoBackup,
                    onAutoBackup = { nav.go(Routes.AUTO_BACKUP) },
                    onImport = { nav.go(Routes.import()) },
                    onSave = { exportJson.launch(if (c.sandbox) "cryo-teste-backup-${LocalDate.now()}.json" else "cryo-backup-${LocalDate.now()}.json") },
                    onRestore = { importJson.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                    onCsv = { exportCsv.launch("cryo-movimentacoes-${LocalDate.now()}.csv") },
                )
            }

            // RF-AJU-13: apagar tudo fica sozinho, em vermelho, longe dos outros toques (DS-PSI-04).
            item {
                Spacer(Modifier.height(16.dp))
                SettingsGroup {
                    SettingLink(Icons.Rounded.DeleteForever, Res.s(R.string.settings_apagar_todos_dados), Res.s(R.string.settings_comecar_zero), danger = true) { confirmErase = true }
                }
            }

            if (devMode) {
                item { Header(Res.s(R.string.settings_desenvolvedor)) }
                item {
                SettingsGroup {
                    SettingLink(
                        Icons.Rounded.Science, Res.s(R.string.settings_modo_desenvolvedor),
                        if (c.sandbox) Res.s(R.string.settings_usando_dados_teste_arquivos) else Res.s(R.string.settings_dados_teste_arquivos_exemplo),
                    ) { nav.go(Routes.DEV) }
                                }
}
            }

            item { Header(Res.s(R.string.settings_sobre)) }
            item {
                SettingsGroup {
                // RF-GUI-06 e RF-GUI-08 (1.8, LA7): a lista de tudo o que o Cryo faz, a chave das dicas e, no topo, o passeio
                // animado ("Como usar o Cryo" virou parte de "Aprender o Cryo").
                SettingLink(Icons.Rounded.AutoStories, Res.s(R.string.learn_title), Res.s(R.string.learn_tips_hint)) { nav.go(Routes.LEARN) }
                SettingLink(Icons.Rounded.Code, Res.s(R.string.settings_codigo_fonte), Res.s(R.string.settings_github_com_h3yk0_cryo)) {
                    openLink(ctx, SOURCE_URL)
                }
                SettingLink(Icons.Rounded.Gavel, Res.s(R.string.settings_licenca), Res.s(R.string.settings_gnu_agpl_v3_ou)) {
                    openLink(ctx, "$SOURCE_URL/blob/main/LICENSE")
                }
                // RF-AJU-14 (1.8, LA5): o apoio voluntário, numa folha com o GitHub Sponsors e o Buy Me a Coffee. Quem abre a
                // página é o navegador (o app continua sem permissão de internet, RNF-PRIV-01).
                SettingLink(Icons.Rounded.Coffee, Res.s(R.string.settings_support), Res.s(R.string.support_sub)) { showSupport = true }
                }
                // 7 toques na versão ligam o modo desenvolvedor (como no Android).
                CryoCard(
                    Modifier.padding(top = 12.dp),
                    onClick = {
                        if (devMode) {
                            c.message(Res.s(R.string.settings_modo_desenvolvedor_ja_esta))
                        } else {
                            versionTaps++
                            if (versionTaps >= DEV_TAPS) {
                                versionTaps = 0
                                c.dev.enabled = true
                                c.message(Res.s(R.string.settings_modo_desenvolvedor_ligado))
                            }
                        }
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CryoBadge(Modifier.size(44.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(Res.s(R.string.settings_cryo, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (!devMode && versionTaps >= 3) {
                        Text(
                            (DEV_TAPS - versionTaps).let { n -> if (n == 1) Res.s(R.string.settings_mais_toque_para_modo) else Res.s(R.string.settings_mais_toques_para_modo, n) },
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        Res.s(R.string.settings_organizacao_financeira_com_registro),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        Res.s(R.string.settings_2026_hanry_franco_este),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }

    if (showLanguage) LanguageSheet(onDismiss = { showLanguage = false })
    if (showMainAccount) {
        CryoSheet(onDismissRequest = { showMainAccount = false }) {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
                Text(Res.s(R.string.settings_main_account), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(Res.s(R.string.settings_conta_principal_usada_quando), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                AccountChips(l.activeAccounts, s.defaultAccountId, { id -> c.launch { c.settings.setDefaultAccount(id) }; showMainAccount = false })
            }
        }
    }
    if (showLockAfter) {
        val current = lock?.lockAfter ?: s.lockAfter
        CryoSheet(onDismissRequest = { showLockAfter = false }) {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp).selectableGroup()) {
                Text(Res.s(R.string.lock_again_title), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(Res.s(R.string.lock_again_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                io.github.h3yk0.cryo.domain.LockRules.CHOICES.forEach { secs ->
                    Row(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
                            .selectable(selected = secs == current, role = Role.RadioButton, onClick = {
                                c.launch { c.lockSettings.setLockAfter(secs) }
                                showLockAfter = false
                            })
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = secs == current, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(lockAfterLabel(secs), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
    if (showSupport) SupportSheet(onDismiss = { showSupport = false })
    if (showCurrency) CurrencySheet(onDismiss = { showCurrency = false })
    if (editName) {
        var name by remember { mutableStateOf(s.userName) }
        AlertDialog(
            onDismissRequest = { editName = false },
            title = { Text(Res.s(R.string.settings_como_quer_ser_chamado)) },
            text = {
                OutlinedTextField(
                    name, { name = it }, singleLine = true, label = { Text(Res.s(R.string.wallet_nome)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
            },
            confirmButton = { TextButton(onClick = { editName = false; c.launch { c.settings.setName(name) } }) { Text(Res.s(R.string.wallet_salvar)) } },
            dismissButton = { TextButton(onClick = { editName = false }) { Text(Res.s(R.string.wallet_cancelar)) } },
        )
    }
    if (showProtect) {
        ProtectBackupSheet(protecting, onDismiss = { showProtect = false }) { pw ->
            protecting = true
            c.launch {
                val ok = runCatching { withContext(Dispatchers.Default) { c.backupProtection.enable(pw) } }.getOrDefault(false)
                pw.fill(' ')
                withContext(Dispatchers.Main) {
                    protecting = false
                    showProtect = false
                    c.message(Res.s(if (ok) R.string.sec_protected_done else R.string.sec_protect_no_vault))
                }
            }
        }
    }
    pendingImport?.let { restored ->
        val snap = restored.snapshot
        ConfirmDialog(
            Res.s(R.string.settings_restaurar_backup),
            Res.s(R.string.settings_restore_counts, Res.p(R.plurals.count_transactions, snap.txs.size, snap.txs.size), Res.p(R.plurals.count_accounts, snap.accounts.size, snap.accounts.size)),
            Res.s(R.string.wallet_restaurar),
            onConfirm = {
                pendingImport = null
                c.launch {
                    c.repo.replaceAll(snap, fromOldVersion = restored.version < Backup.VERSION)
                    if (restored.layouts.isNotEmpty()) c.settings.setLayouts(restored.layouts)
                    c.message(Res.s(R.string.settings_backup_restaurado))
                }
            },
            onDismiss = { pendingImport = null },
        )
    }
    if (confirmErase) {
        ConfirmDialog(
            Res.s(R.string.settings_apagar_tudo_2), Res.s(R.string.settings_todas_contas_cartoes_movimentacoes),
            Res.s(R.string.settings_apagar_tudo),
            onConfirm = {
                confirmErase = false
                c.launch {
                    c.repo.eraseAll()
                    c.settings.setDefaultAccount(null)
                    c.settings.setOnboardingDone(false)
                    // As escolhas do orçamento pela renda apontam para categorias que deixaram de existir.
                    c.incomePlan.clear()
                    c.budgetBills.clear()
                    c.inbox.clear()
                }
            },
            onDismiss = { confirmErase = false },
        )
    }
}

const val SOURCE_URL = "https://github.com/H3yK0/cryo"
const val SPONSORS_URL = "https://github.com/sponsors/H3yK0"
const val DONATE_URL = "https://www.buymeacoffee.com/H3YK0"

/**
 * RF-VOZ-16: o resumo da linha da voz em Ajustes (o ouvido em uso e, no Whisper, o modelo). RNF-EST-02: lido de novo a
 * cada mudança no arquivo da voz (o ouvido e o modelo moram nele), nunca uma leitura solta que só acompanha por acaso.
 */
@Composable
internal fun rememberVoiceSummary(): String {
    val ctx = LocalContext.current
    val voice = remember { VoiceSettings(ctx) }
    val version by voice.version.collectAsState()
    return remember(version) {
        when {
            !WhisperEngine.supported -> Res.s(R.string.settings_voice_sub_unsupported)
            voice.engine == VoiceEngineKind.PHONE -> Res.s(R.string.settings_voice_phone)
            else -> WhisperModelStore(ctx).installed()?.let { Res.s(R.string.settings_voice_sub_whisper, Res.s(it.nameRes)) }
                ?: Res.s(R.string.settings_voice_sub_whisper_none)
        }
    }
}

/** Toques na versão do app para ligar o modo desenvolvedor. */
private const val DEV_TAPS = 7

@Composable
internal fun TestModeNote(text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Science, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.tertiary)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Abre um link no navegador (o Cryo não tem permissão de internet: quem abre é o navegador). */
fun openLink(ctx: Context, url: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
    }
}

/**
 * ERR-107: o backup salvo à mão e a planilha só dizem que salvaram depois de lidos de volta, inteiros e iguais
 * ([SafFiles.writeConfirmed]): uma gravação que para no meio sem erro nenhum não pode dizer "Backup salvo".
 */
private suspend fun writeText(ctx: Context, uri: Uri, text: String): Boolean = withContext(Dispatchers.IO) {
    SafFiles.writeConfirmed(ctx.contentResolver, uri, text.toByteArray(Charsets.UTF_8))
}

@Composable
internal fun Header(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 24.dp, bottom = 4.dp).semantics { heading() },
    )
}

/** DS-PROF-02: um grupo de ajustes num cartão, como os Ajustes do iPhone. */
@Composable
internal fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp).depthCard().padding(horizontal = 6.dp, vertical = 6.dp), content = content)
}

@Composable
internal fun SettingLink(
    icon: ImageVector,
    title: String,
    subtitle: String,
    danger: Boolean = false,
    warning: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(title, color = if (danger) MaterialTheme.colorScheme.error else Color.Unspecified) },
        supportingContent = { Text(subtitle, color = if (warning) MaterialTheme.colorScheme.error else Color.Unspecified) },
        leadingContent = { Icon(icon, null, tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick),
    )
}

/*
 * Os grupos do meio de Ajustes, cada um no cartão dele (RF-AJU-13). Também na demonstração das categorias do "Aprender o
 * Cryo" (RF-GUI-09), que mostra este pedaço de Ajustes com as mesmas peças: o título de cada grupo fica com quem chama.
 */

/** RF-AVI-08: avisos, lembrete do dia e sons numa tela só (sempre os dados de verdade, mesmo no modo de teste). */
@Composable
internal fun RemindersGroup(onClick: () -> Unit) {
    SettingsGroup {
        SettingLink(Icons.Rounded.NotificationsActive, Res.s(R.string.alerts_settings_title), Res.s(R.string.alerts_settings_sub), onClick = onClick)
    }
}

/**
 * "Lançamentos": a conta principal ([mainAccount] é o nome dela, ou "nenhuma") e as categorias. A linha das categorias
 * fica marcada para a demonstração ("catLink").
 */
@Composable
internal fun EntriesGroup(mainAccount: String, onMainAccount: () -> Unit, onCategories: () -> Unit) {
    SettingsGroup {
        SettingLink(Icons.Rounded.AccountBalance, Res.s(R.string.settings_main_account), mainAccount, onClick = onMainAccount)
        SettingLink(
            Icons.Rounded.Category, Res.s(R.string.settings_categorias), Res.s(R.string.settings_nomes_icones_cores_palavras),
            modifier = Modifier.demoMark("catLink"), onClick = onCategories,
        )
    }
}

/** RF-VOZ-16: a voz numa linha só, com o ouvido em uso (e o modelo, no Whisper). */
@Composable
internal fun VoiceGroup(onClick: () -> Unit) {
    SettingsGroup {
        SettingLink(Icons.Rounded.Mic, Res.s(R.string.settings_voice_title), rememberVoiceSummary(), onClick = onClick)
    }
}

/**
 * "Seus dados": onde ficam os dados, o backup automático ([autoBackup]: o resumo dele; null enquanto ainda não foi
 * lido), importar o extrato, salvar uma cópia, restaurar e a planilha. No modo de teste ([sandbox]), o aviso de que os
 * dados abaixo são os de teste no lugar da explicação e do backup automático.
 */
@Composable
internal fun DataGroup(
    sandbox: Boolean,
    autoBackup: AutoBackupSettings?,
    onAutoBackup: () -> Unit,
    onImport: () -> Unit,
    onSave: () -> Unit,
    onRestore: () -> Unit,
    onCsv: () -> Unit,
) {
    SettingsGroup {
        if (sandbox) {
            TestModeNote(Res.s(R.string.settings_modo_teste_dados_abaixo))
        } else {
            // DS-EXP-01: a explicação começa fechada, numa linha com setinha.
            Expandable(Res.s(R.string.settings_data_where), Modifier.padding(horizontal = 12.dp)) {
                Text(
                    Res.s(R.string.settings_tudo_fica_guardado_so),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            SettingLink(
                Icons.Rounded.Backup, Res.s(R.string.settings_backup_automatico),
                autoBackup?.let { autoBackupSummary(it) } ?: Res.s(R.string.settings_numa_pasta_celular_ou),
                warning = autoBackup?.hasProblem == true, onClick = onAutoBackup,
            )
        }
        SettingLink(Icons.Rounded.UploadFile, Res.s(R.string.settings_importar_extrato_banco), Res.s(R.string.settings_ofx_csv_planilha_ou), onClick = onImport)
        SettingLink(Icons.Rounded.FileDownload, Res.s(R.string.settings_salvar_copia_agora), Res.s(R.string.settings_arquivo_json_com_tudo), onClick = onSave)
        SettingLink(Icons.Rounded.FileUpload, Res.s(R.string.settings_restaurar_backup_2), Res.s(R.string.settings_substitui_dados_atuais_pelos), onClick = onRestore)
        SettingLink(Icons.Rounded.TableChart, Res.s(R.string.settings_exportar_planilha_csv), Res.s(R.string.settings_abre_excel_ou_planilhas), onClick = onCsv)
    }
}

/** RF-TEM-01: "Cor do tema", com o nome da escolha de agora e a bolinha da cor. */
@Composable
private fun ThemeLink(onClick: () -> Unit) {
    val choice = LocalSettings.current.themeChoice()
    val name = when (choice) {
        is io.github.h3yk0.cryo.ui.theme.ThemeChoice.Preset -> Res.s(choice.color.label)
        io.github.h3yk0.cryo.ui.theme.ThemeChoice.Wallpaper ->
            if (Build.VERSION.SDK_INT >= 31) Res.s(R.string.theme_wallpaper) else Res.s(io.github.h3yk0.cryo.ui.theme.ThemeColor.GELO.label)
        is io.github.h3yk0.cryo.ui.theme.ThemeChoice.Custom -> Res.s(R.string.theme_custom)
    }
    val dot = if (choice == io.github.h3yk0.cryo.ui.theme.ThemeChoice.Wallpaper) MaterialTheme.colorScheme.primary
        else io.github.h3yk0.cryo.ui.theme.CryoPalette.swatch(choice)
    ListItem(
        headlineContent = { Text(Res.s(R.string.theme_title)) },
        supportingContent = { Text(name) },
        leadingContent = { Icon(Icons.Rounded.PaletteIcon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(20.dp).clip(CircleShape).background(dot))
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick),
    )
}

/* ============================== Categorias ============================== */

@Composable
fun CategoriesScreen() {
    val l = rememberLedger() ?: return LoadingBox()
    val c = LocalContainer.current
    val nav = LocalNav.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val kind = if (tab == 0) CategoryKind.EXPENSE else CategoryKind.INCOME
    Scaffold(
        topBar = { CryoTopBar(Res.s(R.string.settings_categorias), onBack = nav::back) },
        floatingActionButton = {
            val fabLabel = Res.s(R.string.wallet_nova)
            ExtendedFloatingActionButton(
                modifier = Modifier.fabLift().semantics { contentDescription = fabLabel },
                onClick = { nav.go(Routes.categoryEdit(kind = kind)) }, icon = { Icon(Icons.Rounded.Add, null) }, text = { Text(Res.s(R.string.wallet_nova)) },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            PrimaryTabRow(selectedTabIndex = tab) {
                Tab(tab == 0, { tab = 0 }, text = { Text(Res.s(R.string.settings_despesas)) })
                Tab(tab == 1, { tab = 1 }, text = { Text(Res.s(R.string.settings_receitas)) })
            }
            LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {
                items(l.categories(kind), key = { it.id }) { cat ->
                    CategoryItem(cat, onClick = { nav.go(Routes.categoryEdit(cat.id, kind)) })
                }
                // RF-AJU-15: as sugeridas que a pessoa ainda não tem; quando não sobra nenhuma, a seção some.
                val suggested = CategorySuggestions.missing(l.s.categories, kind)
                if (suggested.isNotEmpty()) item(key = "suggested") {
                    SuggestedCategories(suggested) { sug ->
                        c.launch {
                            val added = c.repo.addSuggestedCategory(sug) ?: return@launch
                            c.message(Res.s(R.string.cat_suggested_added, added.name), Res.s(R.string.wallet_desfazer)) {
                                c.repo.deleteCategory(added)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryEditorScreen(id: Long?, kindArg: CategoryKind) {
    val l = rememberLedger() ?: return LoadingBox()
    val c = LocalContainer.current
    val nav = LocalNav.current
    val existing = id?.let { l.category[it] }
    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var icon by rememberSaveable { mutableStateOf(existing?.icon ?: "star") }
    var color by rememberSaveable { mutableIntStateOf(existing?.color ?: Palette.pick(l.s.categories.size)) }
    var keywords by rememberSaveable { mutableStateOf(existing?.keywords?.replace(",", ", ") ?: "") }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var pickIcon by rememberSaveable { mutableStateOf(false) }
    val kind = existing?.kind ?: kindArg

    EditorScaffold(
        title = if (existing == null) Res.s(R.string.settings_nova_categoria) else Res.s(R.string.settings_editar_categoria),
        canSave = name.isNotBlank(),
        onSave = {
            val kw = keywords.split(',').map { it.trim() }.filter { it.isNotEmpty() }.joinToString(",")
            val cat = (existing ?: Category(name = name, kind = kind, icon = icon, color = color, sortOrder = CategorySuggestions.END))
                .copy(name = name.trim(), icon = icon, color = color, keywords = kw)
            c.launch { c.repo.saveCategory(cat) }
            nav.back()
        },
        onDelete = existing?.let { { confirmDelete = true } },
    ) {
        CategoryFields(
            name, { name = it }, icon, color, { color = it }, keywords, { keywords = it }, onPickIcon = { pickIcon = true },
        )
    }
    if (pickIcon) {
        IconPickerSheet(icon, Color(color), onDismiss = { pickIcon = false }) { icon = it; pickIcon = false }
    }
    if (confirmDelete && existing != null) {
        ConfirmDialog(
            Res.s(R.string.settings_apagar_categoria), Res.s(R.string.settings_se_ela_ja_foi), Res.s(R.string.wallet_apagar),
            onConfirm = {
                confirmDelete = false
                c.launch { if (c.repo.deleteCategory(existing)) c.message(Res.s(R.string.settings_categoria_apagada)) else c.message(Res.s(R.string.settings_categoria_arquivada)) }
                nav.back()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

/**
 * Uma categoria da lista de Ajustes › Categorias: o ícone na cor dela, o nome e quantas palavras-chave ela tem, com a linha
 * fina embaixo. Também na demonstração do "Aprender o Cryo" (RF-GUI-09), que acende a linha com [tint] (uma cor por cima
 * do fundo dela).
 */
@Composable
internal fun CategoryItem(cat: Category, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    ListItem(
        headlineContent = { Text(cat.name) },
        supportingContent = {
            val n = cat.keywords.split(',').count { it.isNotBlank() }
            Text(if (n > 0) Res.p(R.plurals.category_keywords, n, n) else Res.s(R.string.settings_sem_palavras_chave))
        },
        leadingContent = { CategoryBadge(cat.icon, Color(cat.color)) },
        colors = if (tint.isSpecified) ListItemDefaults.colors(containerColor = tint.compositeOver(ListItemDefaults.containerColor))
            else ListItemDefaults.colors(),
        modifier = modifier.clickable(onClick = onClick),
    )
    HorizontalDivider(Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
}

/**
 * Os campos do cadastro da categoria: o nome, o ícone (com o "Trocar o ícone"), a cor e as palavras-chave. Também na
 * demonstração do "Aprender o Cryo" (RF-GUI-09): o nome e o ícone ficam marcados para a câmera e o dedo dela.
 */
@Composable
internal fun CategoryFields(
    name: String, onName: (String) -> Unit, icon: String, color: Int, onColor: (Int) -> Unit,
    keywords: String, onKeywords: (String) -> Unit, onPickIcon: () -> Unit,
) {
    OutlinedTextField(
        name, onName, label = { Text(Res.s(R.string.wallet_nome)) }, singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth().demoMark("catName"),
    )
    FieldLabel(Res.s(R.string.plan_icone))
    CategoryIconRow(icon, Color(color), onPickIcon)
    FieldLabel(Res.s(R.string.wallet_cor))
    ColorChooser(color, onColor)
    FieldLabel(Res.s(R.string.settings_palavras_chave_registro_rapido))
    OutlinedTextField(
        keywords, onKeywords, modifier = Modifier.fillMaxWidth(), minLines = 3,
        placeholder = { Text(Res.s(R.string.settings_ex_padaria_lanche_cafe)) },
    )
    Text(
        Res.s(R.string.settings_quando_voce_digitar_ou),
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** RF-AJU-15: o ícone escolhido (ou o emoji), na cor da categoria, e o "Trocar o ícone", que abre a folha dos ícones. */
@Composable
private fun CategoryIconRow(icon: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().demoMark("catIcon").depthCard(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(icon, color, 48.dp, contentDescription = categoryIconLabel(icon))
        Spacer(Modifier.width(14.dp))
        Text(Res.s(R.string.icon_change), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * RF-AJU-15: "Categorias sugeridas", embaixo da lista de cada aba; cada uma com o ícone, o nome e o +. Também na
 * demonstração do "Aprender o Cryo" (RF-GUI-09): o cartão e o + de cada uma ficam marcados ("suggested", "sugAdd0"...),
 * e [rowModifier] deixa a cena fechar a linha que entrou nas categorias, como a lista de verdade.
 */
@Composable
internal fun SuggestedCategories(
    list: List<SuggestedCategory>, rowModifier: (SuggestedCategory) -> Modifier = { Modifier },
    onAdd: (SuggestedCategory) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 24.dp).demoMark("suggested")
            .depthCard(RoundedCornerShape(20.dp)).padding(vertical = 12.dp),
    ) {
        Text(
            Res.s(R.string.cat_suggested_title), style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp).semantics { heading() },
        )
        Text(
            Res.s(R.string.cat_suggested_sub), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(4.dp))
        list.forEachIndexed { i, sug ->
            val name = Res.s(sug.name)
            val add = Res.s(R.string.cat_suggested_add, name)
            Row(
                rowModifier(sug).fillMaxWidth().clickable(role = Role.Button) { onAdd(sug) }.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategoryBadge(sug.icon, Color(sug.color.toInt()))
                Spacer(Modifier.width(14.dp))
                Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Box(
                    Modifier.demoMark("sugAdd$i").size(36.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Rounded.Add, add, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
            }
        }
    }
}

/** RF-AJU-14 (1.8, LA5): as duas formas de apoiar o Cryo; cada uma abre a página no navegador. */
@Composable
internal fun SupportSheet(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    CryoSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
            Text(Res.s(R.string.settings_support), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(Res.s(R.string.support_intro), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            SettingsGroup {
                SettingLink(Icons.Rounded.Favorite, Res.s(R.string.support_github_name), Res.s(R.string.support_github_sub)) { onDismiss(); openLink(ctx, SPONSORS_URL) }
                SettingLink(Icons.Rounded.Coffee, Res.s(R.string.support_bmc_name), Res.s(R.string.support_bmc_sub)) { onDismiss(); openLink(ctx, DONATE_URL) }
            }
        }
    }
}
