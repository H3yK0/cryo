// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import io.github.h3yk0.cryo.data.LocaleSettings
import io.github.h3yk0.cryo.data.AutoBackupRunner
import io.github.h3yk0.cryo.data.AutoBackupStore
import io.github.h3yk0.cryo.data.BackupPlaces
import io.github.h3yk0.cryo.data.DevSettings
import io.github.h3yk0.cryo.data.EngineStore
import io.github.h3yk0.cryo.data.IncomePlanStore
import io.github.h3yk0.cryo.data.BackupProtection
import io.github.h3yk0.cryo.data.Vault
import io.github.h3yk0.cryo.domain.engine.EngineRunner
import io.github.h3yk0.cryo.data.FinanceRepository
import io.github.h3yk0.cryo.data.SafBackupStorage
import io.github.h3yk0.cryo.data.SettingsRepository
import io.github.h3yk0.cryo.data.db.CryoDatabase
import io.github.h3yk0.cryo.data.SampleData
import io.github.h3yk0.cryo.importer.ImportReport
import io.github.h3yk0.cryo.importer.SampleFiles
import io.github.h3yk0.cryo.notify.AutoBackupWork
import io.github.h3yk0.cryo.notify.Reminders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import io.github.h3yk0.cryo.ui.theme.themeChoice

/** Mensagem rápida (barra na parte de baixo), com ação opcional, como "Desfazer". */
data class UiMessage(val text: String, val actionLabel: String? = null, val action: (suspend () -> Unit)? = null)

/**
 * Guarda as peças principais do app (banco, ajustes) e um escopo que não morre ao trocar de tela.
 * [sandbox]: modo de teste do modo desenvolvedor, com banco de dados e ajustes separados dos de verdade.
 * [lockFrom]: de onde vem o bloqueio com digital ou senha (no modo de teste, dos ajustes de verdade).
 */
class AppContainer(val app: Application, val sandbox: Boolean = false, lockFrom: SettingsRepository? = null) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val db = CryoDatabase.build(app, if (sandbox) CryoDatabase.TEST_NAME else CryoDatabase.NAME)
    val repo = FinanceRepository(db, appScope)
    val settings = SettingsRepository(app, sandbox)
    /** O bloqueio vale para o app inteiro, inclusive no modo de teste. */
    val lockSettings: SettingsRepository = lockFrom ?: settings
    val autoBackup = AutoBackupStore(app)

    /** Modo desenvolvedor (ligado com 7 toques na versão, em Ajustes). */
    val dev = DevSettings(app)

    /** RF-SEG-01: o cofre (chaves no Android Keystore), separado para o modo de teste. */
    val vault = Vault(app, if (sandbox) "cryo-teste" else "cryo")

    /** RF-MOT: o motor financeiro e o pouco que ele guarda (como HMAC: RF-SEG-02). */
    val engineStore = EngineStore(app, sandbox, vault)
    val engine = EngineRunner(engineStore::hash)

    /** RF-ORC-07 (1.6): as escolhas do orçamento pela renda. */
    val incomePlan = IncomePlanStore(app, sandbox)

    /** RF-ORC-09 (1.6): o "Agora não" das sugestões do orçamento com as contas fixas. */
    val budgetBills = io.github.h3yk0.cryo.data.BudgetBillStore(app, sandbox)

    /** RF-INI-19 (reforma visual da 1.6): o que a central de avisos já mostrou (só o HMAC da chave de cada aviso, RF-SEG-02). */
    val inbox = io.github.h3yk0.cryo.data.InboxStore(app, sandbox) { vault.hmac(it) }

    /** RF-SEG-03: backups protegidos com senha (a chave fica trancada pelo cofre). */
    val backupProtection = BackupProtection(app, sandbox, vault)
    /** ERR-097 (auditoria do backup 6): a cópia do backup da nuvem enquanto ele é substituído (fora de qualquer backup do Android). */
    val backupRecovery = io.github.h3yk0.cryo.data.BackupRecovery(io.github.h3yk0.cryo.data.BackupRecovery.dirIn(app.noBackupFilesDir))
    val backupRunner = AutoBackupRunner(repo, autoBackup, SafBackupStorage(app), backupRecovery, enabled = !sandbox, protection = backupProtection, layouts = { settings.current().layouts })

    /** Como foi a leitura do último extrato (para o relatório do modo desenvolvedor). */
    val lastImport = MutableStateFlow<ImportReport?>(null)

    /** RF-CFX-08: a conta fixa que acabou de ser salva, para a tela de Contas fixas perguntar pelos pagamentos que já existem. */
    val billReview = MutableStateFlow<Long?>(null)

    /** Arquivo de exemplo escolhido no modo desenvolvedor, esperando a tela de importação abrir. */
    val pendingSample = MutableStateFlow<SampleFiles.Sample?>(null)

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<UiMessage> = _messages

    fun launch(block: suspend CoroutineScope.() -> Unit) = appScope.launch(block = block)

    /** RF-MOM: os momentos animados (um por vez). */
    val moments = io.github.h3yk0.cryo.ui.components.MomentBus()

    /** RF-GUI-01: o caderninho do guia "Aprender o Cryo" (só contagens e dias, deste aparelho). */
    val guide = io.github.h3yk0.cryo.data.GuideStore(app)

    /** Conta um uso para o guia (uma chave de GuideCount). O modo de teste não conta: lá os dados são de mentira. */
    fun guideCount(key: String) { if (!sandbox) guide.count(key) }

    /**
     * Depois de salvar um lançamento: o momento que ele provocou (com o som dele) ou o som de salvar (RF-SOM), e a mensagem
     * com "Desfazer".
     */
    fun afterSave(r: io.github.h3yk0.cryo.ui.tx.SaveResult, income: Boolean) {
        val m = r.moment
        if (m != null) moments.show(m)
        else io.github.h3yk0.cryo.notify.Sounds.play(app, if (income) io.github.h3yk0.cryo.notify.Sound.INCOME else io.github.h3yk0.cryo.notify.Sound.SAVE)
        message(if (m is io.github.h3yk0.cryo.ui.components.Moment.Budget) r.summary else (r.alert ?: r.summary), io.github.h3yk0.cryo.domain.Res.s(io.github.h3yk0.cryo.R.string.wallet_desfazer)) { r.undo() }
    }
    fun message(text: String, actionLabel: String? = null, action: (suspend () -> Unit)? = null) {
        _messages.tryEmit(UiMessage(text, actionLabel, action))
    }

}

class CryoApp : Application() {
    /** O contexto como o Android entregou, antes de o Cryo trocar a língua (para recalcular quando a pessoa troca). */
    private lateinit var systemBase: Context

    /** Um contexto com a língua do app agora (textos de notificações, mensagens e regras). */
    @Volatile lateinit var localized: Context
        private set

    /** O locale do Android usado na última vez que a língua foi aplicada (para notar quando ele muda com o app aberto). */
    @Volatile private var installedSystem: Locale? = null

    override fun attachBaseContext(base: Context) {
        systemBase = base
        // RF-LNG-12: a língua escolhida na página do Android (13+) enquanto o app estava fechado.
        runCatching { LocaleSettings.adoptPerAppLanguage(base) }
        super.attachBaseContext(LocaleSettings.wrap(base))
    }

    /**
     * Aplica a língua e a moeda (RF-LNG-02, RF-MOE-02): ao abrir o app e quando a pessoa troca nos Ajustes (a tela é recriada
     * depois). As regras sem Android passam a achar os textos e os formatos de data por aqui.
     */
    fun applyLocale(system: Locale = LocaleSettings.systemLocale(systemBase)) {
        installedSystem = system
        localized = LocaleSettings.install(systemBase, system)
    }

    /**
     * RF-LNG-12 (ERR-075): o Android mudou a língua com o app aberto (a do celular, ou a do app no Android 13+). Antes só a
     * tela seguia a língua nova: os textos das regras ([io.github.h3yk0.cryo.domain.Res]), as datas e a moeda ficavam na
     * de antes até o app ser fechado à força, e a tela saía metade numa língua, metade na outra.
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        newConfig.locales[0]?.let { runCatching { followSystemLocale(it) } }
    }

    /** Confere a língua do Android ([system]) e, se ela mudou (ou a página do Android trocou a do Cryo), aplica a nova. */
    fun followSystemLocale(system: Locale) {
        val adopted = LocaleSettings.adoptPerAppLanguage(this)
        if (adopted || system != installedSystem) localeChanged(system)
    }

    /**
     * RF-LNG-12 (ERR-076): a língua ou a moeda mudou. Além das regras, acompanha o que tem texto fora das telas: os nomes
     * dos canais de aviso nos Ajustes do Android, o widget e a notificação do modo compras.
     */
    fun localeChanged(system: Locale = LocaleSettings.systemLocale(systemBase)) {
        applyLocale(system)
        runCatching { io.github.h3yk0.cryo.notify.Alerts.createChannels(this) }
        runCatching { real.appScope.launch { io.github.h3yk0.cryo.ui.widget.WidgetUpdates.refresh(this@CryoApp) } }
        runCatching {
            if (io.github.h3yk0.cryo.notify.Shopping.session.value != null) io.github.h3yk0.cryo.notify.Shopping.refresh(this, real.repo.snapshot.value)
        }
    }

    private var realData: AppContainer? = null
    private var testData: AppContainer? = null

    /**
     * Os dados de verdade. Lembretes e backup automático usam sempre estes, mesmo quando as telas estão no
     * modo de teste: quem esquecer o modo de teste ligado continua recebendo os avisos das próprias contas.
     */
    val real: AppContainer
        get() = synchronized(this) {
            realData ?: AppContainer(this, sandbox = false).also { c ->
                realData = c
                c.launch { c.repo.ensureSeeded() }
            }
        }

    private val test: AppContainer
        get() = synchronized(this) {
            testData ?: AppContainer(this, sandbox = true, lockFrom = real.settings).also { c ->
                testData = c
                c.launch { c.repo.ensureSeeded() }
            }
        }

    /** O que as telas mostram: os dados de verdade ou, no modo de teste, os de exemplo. */
    val container: AppContainer get() = if (DevSettings(this).sandbox) test else real

    /** Já desbloqueado com digital ou senha neste processo (some quando o Android fecha o app). */
    @Volatile var unlocked = false

    /** Quando a tela saiu de vista pela última vez (para bloquear de novo depois do tempo escolhido, RF-BLQ-02). */
    @Volatile var lastStop = 0L

    /** RF-BLQ-08: quando o próprio Cryo abriu outra tela (escolher arquivo, compartilhar, navegador) pela última vez. */
    @Volatile var ownLaunchAt = 0L

    /** RF-BLQ-08: a última saída de vista foi para algo que o próprio Cryo abriu. */
    @Volatile var stopByOwnLaunch = false

    override fun onCreate() {
        super.onCreate()
        applyLocale()
        real // abre o banco de verdade logo (e cria as categorias na primeira vez)
        // Lembretes nunca podem impedir o app de abrir.
        runCatching { io.github.h3yk0.cryo.notify.Alerts.createChannels(this) }
        runCatching { io.github.h3yk0.cryo.notify.Alerts.scheduleEvening(this, io.github.h3yk0.cryo.notify.AlertState(this)) }
        runCatching { Reminders.schedule(this) }
        // RF-AVI-10: a sessão de compras sobrevive ao app fechado; a notificação acompanha cada gasto anotado.
        runCatching {
            io.github.h3yk0.cryo.notify.Shopping.restore(this)
            real.appScope.launch {
                real.repo.snapshot.collect { s -> if (io.github.h3yk0.cryo.notify.Shopping.session.value != null) io.github.h3yk0.cryo.notify.Shopping.refresh(this@CryoApp, s) }
            }
        }
        runCatching { AutoBackupWork.createChannel(this) }
        // ERR-078: os sons carregam logo (fora da linha principal), para o primeiro som do dia já tocar.
        runCatching { real.appScope.launch { io.github.h3yk0.cryo.notify.Sounds.warmUp(this@CryoApp) } }
        startBackup()
        // RF-TEM-04 (1.8): a cor do tema também no que se desenha fora das telas (a figurinha e a cor dos avisos).
        runCatching {
            real.appScope.launch {
                var first = true
                real.settings.flow.map { it.themeChoice() }.distinctUntilChanged().collect { choice ->
                    io.github.h3yk0.cryo.ui.theme.ArtColors.app = runCatching {
                        io.github.h3yk0.cryo.ui.theme.themeColors(choice, dark = false, ctx = this@CryoApp).art
                    }.getOrDefault(io.github.h3yk0.cryo.ui.theme.ArtColors.GELO)
                    // RF-WID-09: o widget muda de cor assim que a pessoa troca a cor do tema.
                    if (!first) io.github.h3yk0.cryo.ui.widget.WidgetUpdates.refresh(this@CryoApp)
                    first = false
                }
            }
        }
        // RF-WID-03 (1.7): o widget acompanha os dados de verdade (uma atualização depois que as mudanças param por 2 s).
        runCatching {
            @OptIn(kotlinx.coroutines.FlowPreview::class)
            real.appScope.launch {
                real.repo.snapshot.drop(1).debounce(2_000).collect { io.github.h3yk0.cryo.ui.widget.WidgetUpdates.refresh(this@CryoApp) }
            }
        }
    }

    /** RF-ICO-02 a 04 (1.8): acerta o ícone com os ajustes de verdade (fora da linha principal; nunca impede nada). */
    fun syncIcon() {
        real.appScope.launch(Dispatchers.IO) {
            runCatching { io.github.h3yk0.cryo.data.AppIcons.sync(this@CryoApp, real.settings.current()) }
        }
    }

    /**
     * Backup automático: confere as permissões, confirma o agendamento e, se estiver atrasado, faz logo depois.
     * Nada disso pode impedir o app de abrir. Sempre com os dados de verdade.
     */
    private fun startBackup() {
        val c = real
        c.launch {
            runCatching {
                BackupPlaces.audit(this@CryoApp, c.autoBackup).forEach { AutoBackupWork.notifyProblem(this@CryoApp, it) }
                val on = c.autoBackup.current().let { it.enabled && it.hasTarget }
                AutoBackupWork.sync(this@CryoApp, on)
                if (on) AutoBackupWork.checkSoon(this@CryoApp)
            }
        }
    }

    /**
     * Troca o que as telas mostram entre os dados de verdade e os de teste (modo desenvolvedor). Quem chama recria
     * a tela depois. Os dois bancos ficam abertos e intactos: trocar de novo volta tudo como estava.
     */
    fun switchData(sandbox: Boolean) {
        DevSettings(this).sandbox = sandbox
    }

    /**
     * Prepara os dados de teste: na primeira vez (ou com [fresh]), 4 meses de dados de exemplo, já sem a apresentação
     * inicial. Nunca toca nos dados de verdade.
     */
    suspend fun prepareTestData() = withTestData { t ->
        if (t.repo.loadOnce().accounts.isEmpty()) fillWithSamples(t)
    }

    private val testDataLock = Mutex()

    /** Uma mudança de cada vez nos dados de teste (entrar no modo de teste, recriar os exemplos, começar do zero). */
    suspend fun withTestData(block: suspend (AppContainer) -> Unit) = testDataLock.withLock { block(test) }

    companion object {
        /**
         * Troca o que tem no [c] (sempre o de teste) por dados de exemplo, numa transação só: se algo interromper
         * no meio, fica como estava.
         */
        suspend fun fillWithSamples(c: AppContainer) {
            check(c.sandbox) { "Dados de exemplo só no modo de teste" }
            c.repo.inTransaction {
                c.repo.eraseAll()
                SampleData.fill(c.repo, LocalDate.now())
            }
            c.settings.setDefaultAccount(c.repo.loadOnce().accounts.firstOrNull { !it.archived }?.id)
            c.settings.setOnboardingDone(true)
        }
    }
}
