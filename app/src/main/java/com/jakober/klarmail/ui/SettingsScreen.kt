package com.jakober.klarmail.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jakober.klarmail.R
import com.jakober.klarmail.data.GoogleAuth
import com.jakober.klarmail.data.MailRepository
import com.jakober.klarmail.data.Prefs
import com.jakober.klarmail.service.MailSyncService
import kotlinx.coroutines.launch
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService

/** Vordefinierte Mail-Anbieter (Server werden automatisch gesetzt). */
private data class MailProvider(
    val id: String,
    val label: String,
    val imap: String,
    val imapPort: Int,
    val smtp: String,
    val smtpPort: Int,
    val labelRes: Int? = null
)

private val mailProviders = listOf(
    MailProvider("gmail", "Gmail", "imap.gmail.com", 993, "smtp.gmail.com", 465),
    MailProvider("webde", "Web.de", "imap.web.de", 993, "smtp.web.de", 587),
    MailProvider("gmx", "GMX", "imap.gmx.net", 993, "mail.gmx.net", 587),
    MailProvider("outlook", "Outlook / Office 365", "outlook.office365.com", 993, "smtp.office365.com", 587),
    MailProvider("custom", "", "", 0, "", 0, labelRes = R.string.settings_provider_custom)
)

private fun providerIdFor(imapHost: String): String =
    mailProviders.firstOrNull { it.imap.isNotBlank() && it.imap.equals(imapHost, ignoreCase = true) }
        ?.id ?: "custom"

@Composable
private fun MailProvider.displayLabel(): String =
    labelRes?.let { stringResource(it) } ?: label

/** Wählbare Konto-Farben (Balken vorne an den Mail-Karten). */
private val accountPalette = listOf(
    0xFFE53935, // Rot
    0xFFFB8C00, // Orange
    0xFFFBC02D, // Gelb
    0xFF43A047, // Grün
    0xFF00ACC1, // Türkis
    0xFF1E88E5, // Blau
    0xFF8E24AA, // Violett
    0xFFD81B60 // Pink
).map { it.toInt() }

/** Wählbare Wisch-Aktionen für den Posteingang. */
private val swipeActionLabels = listOf(
    "delete" to R.string.settings_swipe_delete,
    "archive" to R.string.settings_swipe_archive,
    "read" to R.string.settings_swipe_read,
    "snooze" to R.string.settings_swipe_snooze,
    "none" to R.string.settings_swipe_none
)

/** Ein Schalter der Sektion "Funktionen": Titel, Erklärung, An/Aus. */
@Composable
private fun FeatureSwitchRow(feature: Prefs.Feature, titleRes: Int, descRes: Int) {
    val off by Prefs.featuresOffFlow.collectAsState()
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(titleRes), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(descRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        androidx.compose.material3.Switch(
            checked = feature !in off,
            onCheckedChange = { on ->
                Prefs.setFeature(feature, on)
                // Zahl am App-Symbol sofort setzen bzw. entfernen
                if (feature == Prefs.Feature.BADGE) {
                    com.jakober.klarmail.service.UnreadBadge
                        .onSettingChanged(context.applicationContext)
                }
            }
        )
    }
}

/**
 * Design-Auswahl mit Überschrift, Erklärung und einer Chip-Reihe
 * (Einfachauswahl) — für "Farbe in den Flächen" und "Absender-Logos".
 */
@Composable
private fun DesignChoiceRow(
    title: String,
    desc: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(
            desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (id, label) ->
                androidx.compose.material3.FilterChip(
                    selected = selected == id,
                    onClick = { onSelect(id) },
                    label = { Text(label) }
                )
            }
        }
    }
}

/**
 * Einfacher Farbwähler: Farbton, Sättigung und Helligkeit als Regler mit
 * großer Live-Vorschau — ohne Zusatz-Bibliothek.
 */
@Composable
private fun ColorPickerDialog(
    initial: Int,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit
) {
    val startHsv = remember(initial) {
        val arr = FloatArray(3)
        android.graphics.Color.colorToHSV(initial, arr)
        arr
    }
    var hue by remember { mutableStateOf(startHsv[0]) }
    var sat by remember { mutableStateOf(startHsv[1]) }
    var bright by remember { mutableStateOf(startHsv[2]) }
    val color = Color.hsv(hue.coerceIn(0f, 360f), sat.coerceIn(0f, 1f), bright.coerceIn(0f, 1f))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_color_picker_title)) },
        text = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(color)
                )
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.settings_color_hue), style = MaterialTheme.typography.labelLarge)
                androidx.compose.material3.Slider(
                    value = hue,
                    onValueChange = { hue = it },
                    valueRange = 0f..360f
                )
                Text(stringResource(R.string.settings_color_saturation), style = MaterialTheme.typography.labelLarge)
                androidx.compose.material3.Slider(
                    value = sat,
                    onValueChange = { sat = it },
                    valueRange = 0f..1f
                )
                Text(stringResource(R.string.settings_color_brightness), style = MaterialTheme.typography.labelLarge)
                androidx.compose.material3.Slider(
                    value = bright,
                    onValueChange = { bright = it },
                    valueRange = 0f..1f
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(color.toArgb()) }) { Text(stringResource(R.string.settings_color_apply)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
        }
    )
}

@Composable
private fun SwipeActionPicker(title: String, value: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    // "Erinnern" ist abgeschaltet: nicht anbieten; eine so belegte Richtung
    // verhält sich (und heißt) dann wie "Keine Aktion"
    val featuresOff by Prefs.featuresOffFlow.collectAsState()
    val snoozeOn = Prefs.Feature.SNOOZE !in featuresOff
    val shown = if (value == "snooze" && !snoozeOn) "none" else value
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Box {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { open = true }
            ) {
                Text(
                    stringResource(
                        swipeActionLabels.firstOrNull { it.first == shown }?.second
                            ?: R.string.settings_swipe_delete
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                swipeActionLabels.filter { snoozeOn || it.first != "snooze" }.forEach { (id, label) ->
                    DropdownMenuItem(
                        text = { Text(stringResource(label)) },
                        onClick = {
                            open = false
                            onSelect(id)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenSetup: () -> Unit = {},
    onOpenTour: () -> Unit = {},
    onNewPdf: () -> Unit = {}
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    // BlockMail Pro: seit v3.87 zählt allein das über Play gekaufte Abo.
    val isPro by com.jakober.klarmail.data.ProAccess.isProFlow.collectAsState()
    var showProUpsell by remember { mutableStateOf(false) }
    if (showProUpsell) {
        ProUpsellDialog(onDismiss = { showProUpsell = false })
    }

    var email by remember { mutableStateOf(Prefs.email) }
    var password by remember { mutableStateOf(Prefs.appPassword) }
    // Abweichender Anmeldename (Kundennummer, Kürzel …) — leer = Mail-Adresse
    var loginUserField by remember { mutableStateOf(Prefs.loginUser) }
    var googleConnected by remember {
        mutableStateOf(Prefs.authMethod == "oauth" && Prefs.refreshToken.isNotBlank())
    }
    var addingAccount by remember { mutableStateOf(false) }
    // Neues Konto im eigenen Popup anlegen (statt in den Feldern des
    // aktiven Kontos — das hatte keinen sichtbaren Speichern-Knopf)
    var showAddAccount by remember { mutableStateOf(false) }
    // Zugangsdaten-Formular des aktiven Kontos: standardmaessig zugeklappt
    var editConnection by remember { mutableStateOf(false) }
    var connectedEmail by remember { mutableStateOf(Prefs.email) }
    val selectedScheme by Prefs.colorSchemeFlow.collectAsState()
    val darkMode by Prefs.darkModeFlow.collectAsState()
    val conversationView by Prefs.conversationViewFlow.collectAsState()
    val devMode by Prefs.devModeFlow.collectAsState()
    var accountList by remember { mutableStateOf(Prefs.accounts()) }
    var providerId by remember { mutableStateOf(providerIdFor(Prefs.imapHost)) }
    var providerMenuOpen by remember { mutableStateOf(false) }
    var imapHostField by remember { mutableStateOf(Prefs.imapHost) }
    var imapPortField by remember { mutableStateOf(Prefs.imapPort.toString()) }
    var smtpHostField by remember { mutableStateOf(Prefs.smtpHost) }
    var smtpPortField by remember { mutableStateOf(Prefs.smtpPort.toString()) }
    if (showAddAccount) {
        AddAccountDialog(
            onDismiss = { showAddAccount = false },
            onDone = {
                // Das Popup hat das neue Konto bereits aktiviert — die
                // Formularfelder auf den neuen Stand ziehen
                showAddAccount = false
                addingAccount = false
                googleConnected = false
                connectedEmail = Prefs.email
                email = Prefs.email
                password = Prefs.appPassword
                loginUserField = Prefs.loginUser
                providerId = providerIdFor(Prefs.imapHost)
                imapHostField = Prefs.imapHost
                imapPortField = Prefs.imapPort.toString()
                smtpHostField = Prefs.smtpHost
                smtpPortField = Prefs.smtpPort.toString()
                accountList = Prefs.accounts()
            }
        )
    }
    // Zugangsdaten EINES gespeicherten Kontos bearbeiten — auch wenn es
    // gerade nicht das aktive ist (vorher ging das nur fürs aktive Konto)
    var editAccountFor by remember { mutableStateOf<Prefs.Account?>(null) }
    editAccountFor?.let { acc ->
        AddAccountDialog(
            edit = acc,
            onDismiss = { editAccountFor = null },
            onDone = {
                editAccountFor = null
                accountList = Prefs.accounts()
                if (acc.email.equals(Prefs.email, ignoreCase = true)) {
                    // Formularfelder des aktiven Kontos nachziehen
                    password = Prefs.appPassword
                    loginUserField = Prefs.loginUser
                    providerId = providerIdFor(Prefs.imapHost)
                    imapHostField = Prefs.imapHost
                    imapPortField = Prefs.imapPort.toString()
                    smtpHostField = Prefs.smtpHost
                    smtpPortField = Prefs.smtpPort.toString()
                }
            }
        )
    }
    var signatureText by remember { mutableStateOf(Prefs.signature) }
    var templates by remember { mutableStateOf(Prefs.mailTemplates()) }
    var showTemplateDialog by remember { mutableStateOf(false) }

    if (showTemplateDialog) {
        var tplTitle by remember { mutableStateOf("") }
        var tplText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTemplateDialog = false },
            title = { Text(stringResource(R.string.settings_template_add)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = tplTitle,
                        onValueChange = { tplTitle = it },
                        label = { Text(stringResource(R.string.settings_template_title)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tplText,
                        onValueChange = { tplText = it },
                        label = { Text(stringResource(R.string.settings_template_text)) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = tplTitle.isNotBlank() && tplText.isNotBlank(),
                    onClick = {
                        templates = templates + (tplTitle.trim() to tplText)
                        Prefs.saveMailTemplates(templates)
                        showTemplateDialog = false
                    }
                ) { Text(stringResource(R.string.settings_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showTemplateDialog = false }) { Text(stringResource(R.string.settings_cancel)) }
            }
        )
    }

    val authService = remember { AuthorizationService(context) }
    DisposableEffect(Unit) {
        onDispose { authService.dispose() }
    }

    fun onSignedIn(newEmail: String) {
        googleConnected = true
        connectedEmail = newEmail
        email = newEmail
        addingAccount = false
        scope.launch {
            snackbar.showSnackbar(
                context.getString(R.string.settings_google_connected_snack, newEmail)
            )
            // Vollständiger Kontowechsel: Caches leeren, Posteingang laden,
            // Push-Dienst auf das neue Konto verbinden
            MailRepository.switchAccount(
                Prefs.Account(
                    Prefs.email, Prefs.authMethod, Prefs.appPassword, Prefs.refreshToken,
                    Prefs.imapHost, Prefs.imapPort, Prefs.smtpHost, Prefs.smtpPort
                )
            )
        }
    }

    val authLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode != Activity.RESULT_OK || data == null) {
            if (data != null) {
                AuthorizationException.fromIntent(data)?.let { ex ->
                    scope.launch {
                        snackbar.showSnackbar(
                            context.getString(
                                R.string.settings_auth_cancelled,
                                ex.errorDescription ?: ex.error ?: ""
                            )
                        )
                    }
                }
            }
            return@rememberLauncherForActivityResult
        }
        val resp = AuthorizationResponse.fromIntent(data)
        val ex = AuthorizationException.fromIntent(data)
        if (resp == null) {
            scope.launch {
                snackbar.showSnackbar(
                    context.getString(
                        R.string.settings_auth_failed,
                        ex?.errorDescription ?: ex?.error
                            ?: context.getString(R.string.settings_unknown)
                    )
                )
            }
            return@rememberLauncherForActivityResult
        }
        authService.performTokenRequest(resp.createTokenExchangeRequest()) { tokenResp, tokenEx ->
            if (tokenResp?.accessToken != null) {
                // Bisheriges Konto in der Kontenliste sichern, bevor die
                // aktiven Zugangsdaten überschrieben werden (Mehrkonten)
                Prefs.snapshotActiveAccount()
                Prefs.accessToken = tokenResp.accessToken ?: ""
                Prefs.accessTokenExpiry = tokenResp.accessTokenExpirationTime ?: 0L
                tokenResp.refreshToken?.let { Prefs.refreshToken = it }
                val mail = GoogleAuth.emailFromIdToken(tokenResp.idToken)
                if (mail != null) Prefs.email = mail
                Prefs.authMethod = "oauth"
                // Google meldet sich immer mit der Mail-Adresse an — kein
                // abweichender Benutzername vom vorherigen Konto übrig lassen
                Prefs.loginUser = ""
                // Google-Anmeldung nutzt immer die Gmail-Server
                Prefs.imapHost = "imap.gmail.com"
                Prefs.imapPort = 993
                Prefs.smtpHost = "smtp.gmail.com"
                Prefs.smtpPort = 465
                // Neues Konto ebenfalls in die Kontenliste aufnehmen
                Prefs.snapshotActiveAccount()
                onSignedIn(mail ?: Prefs.email)
            } else {
                scope.launch {
                    snackbar.showSnackbar(
                        context.getString(
                            R.string.settings_token_exchange_failed,
                            tokenEx?.errorDescription ?: tokenEx?.error
                                ?: context.getString(R.string.settings_unknown)
                        )
                    )
                }
            }
        }
    }

    // Versteckte Entwickler-Freischaltung: siebenmal auf den Titel tippen
    // oeffnet ein Code-Feld; der richtige Code schaltet alle Pro-Funktionen
    // dauerhaft frei (oder wieder aus). Der Code steht nirgends im Klartext,
    // geprueft wird nur sein SHA-256.
    var devTaps by remember { mutableStateOf(0) }
    var devAsk by remember { mutableStateOf(false) }
    if (devAsk) {
        var devCode by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { devAsk = false },
            title = { Text(stringResource(R.string.settings_dev_title)) },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = devCode,
                    onValueChange = { devCode = it },
                    singleLine = true,
                    visualTransformation =
                        androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val hash = java.security.MessageDigest.getInstance("SHA-256")
                        .digest(devCode.trim().toByteArray())
                        .joinToString("") { "%02x".format(it) }
                    devAsk = false
                    if (hash ==
                        "0345d7ff4b547f86aec4e630a737e9ec8f66947bc85f007795e7081d3072378f"
                    ) {
                        Prefs.devPro = !Prefs.devPro
                        // Den Code selbst (verschlüsselt) merken: Er geht als
                        // "X-Dev-Key" an den KI-Proxy mit, damit die
                        // Server-KI auch ohne Play-Abo antwortet
                        Prefs.devKey = if (Prefs.devPro) devCode.trim() else ""
                        com.jakober.klarmail.data.ProAccess.refresh()
                        scope.launch {
                            snackbar.showSnackbar(
                                context.getString(
                                    if (Prefs.devPro) R.string.settings_dev_on
                                    else R.string.settings_dev_off
                                )
                            )
                        }
                    } else {
                        scope.launch {
                            snackbar.showSnackbar(
                                context.getString(R.string.settings_dev_wrong)
                            )
                        }
                    }
                }) { Text(stringResource(R.string.settings_dev_apply)) }
            },
            dismissButton = {
                TextButton(onClick = { devAsk = false }) {
                    Text(stringResource(R.string.settings_back))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.settings_title),
                        modifier = Modifier.clickable {
                            devTaps++
                            if (devTaps >= 7) {
                                devTaps = 0
                                devAsk = true
                            }
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.settings_back)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // Ganz oben: BlockMail Pro — was Pro umfasst, wie viele
            // KI-Anfragen im laufenden Monat noch übrig sind und beide
            // Tarife zur Auswahl bzw. zum Wechseln.
            SectionCard(
                stringResource(R.string.settings_pro_title), Icons.Filled.WorkspacePremium,
                subtitle = stringResource(R.string.settings_pro_subtitle)
            ) {
            Text(
                stringResource(R.string.settings_pro_features),
                style = MaterialTheme.typography.bodyMedium
            )
            // KI-Status: Es gibt nur noch EINEN KI-Weg — die Pro-KI über den
            // BlockMail-Server. Der Status wird deshalb hier in der Pro-Karte
            // angezeigt (die frühere KI-Status-Karte ist entfallen).
            Spacer(Modifier.height(8.dp))
            Text(
                if (isPro) stringResource(R.string.settings_ai_pro_active)
                else stringResource(R.string.settings_ai_pro_inactive),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            if (com.jakober.klarmail.data.ProAccess.TEST_PHASE_UNLOCK) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.settings_pro_test_phase),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Monatliches Kontingent: Stand kommt vom BlockMail-Server, der
            // die Anfragen zählt (siehe AiQuota). Beim Öffnen der
            // Einstellungen wird einmal frisch abgefragt.
            val quota by com.jakober.klarmail.data.AiQuota.info.collectAsState()
            val quotaLoading by com.jakober.klarmail.data.AiQuota.loading.collectAsState()
            LaunchedEffect(Unit) {
                com.jakober.klarmail.data.AiQuota.ensureLoaded()
                com.jakober.klarmail.data.AiQuota.refresh()
            }
            // Nur mit laufendem Abo: Ohne Abo gibt es kein Kontingent, und
            // der Server meldet in der Testphase fuer jeden ein fiktives —
            // das darf hier nicht als eigenes Guthaben erscheinen.
            val q = quota.takeIf { isPro }
            if (isPro) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.settings_pro_quota_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            if (q != null) {
                Text(
                    stringResource(
                        R.string.settings_pro_quota_remaining, q.remaining, q.limit
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                // Balken: auf einen Blick, wie viel schon verbraucht ist
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = {
                        if (q.limit <= 0) 0f
                        else (q.remaining.toFloat() / q.limit).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                val resetText = com.jakober.klarmail.data.AiQuota.formatReset(q.resetsAt)
                if (resetText.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.settings_pro_quota_reset, resetText),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!q.fromServer) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.settings_pro_quota_local),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    if (quotaLoading) stringResource(R.string.settings_pro_quota_loading)
                    else stringResource(R.string.settings_pro_quota_unknown),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = {
                // Auch den Abo-Stand hart nachpruefen: der Knopf ist die
                // Selbsthilfe, wenn Play-Geraetecache und Wirklichkeit
                // auseinanderliegen — inklusive Aufhebung einer
                // faelschlich gesetzten Token-Sperre
                runCatching { com.jakober.klarmail.data.BillingManager.clearDeadToken() }
                runCatching { com.jakober.klarmail.data.BillingManager.refreshPurchases() }
                scope.launch { com.jakober.klarmail.data.AiQuota.refresh() }
            }) { Text(stringResource(R.string.settings_pro_quota_refresh)) }
            }

            // Tarife: Preis kommt aus dem Play Store, die Anfragezahl steht
            // daneben — so ist beim Kauf klar, was man bekommt.
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            val activePlan by
                com.jakober.klarmail.data.BillingManager.activePlan.collectAsState()
            Text(
                stringResource(R.string.settings_pro_plans_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            ProPlanChooser(
                currentPlan = activePlan,
                onPick = { basePlan ->
                    val started = com.jakober.klarmail.data.BillingManager
                        .purchase(context, basePlan)
                    if (!started) {
                        scope.launch {
                            snackbar.showSnackbar(
                                context.getString(R.string.settings_pro_unavailable)
                            )
                        }
                    }
                }
            )
            // Hinweiskarte im Posteingang — wer sie weggeklickt hat, kann sie
            // hier wieder einschalten
            val proAdEnabled by Prefs.proAdFlow.collectAsState()
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_pro_ad),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.settings_pro_ad_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Switch(
                    checked = proAdEnabled,
                    onCheckedChange = { Prefs.proAdEnabled = it }
                )
            }

            // Abo verwalten (Kündigen, Zahlungsweise) läuft über Play
            if (com.jakober.klarmail.data.ProAccess.hasSubscription) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = {
                    uriHandler.openUri(
                        com.jakober.klarmail.data.BillingManager.manageSubscriptionUrl()
                    )
                }) { Text(stringResource(R.string.settings_pro_manage)) }
            }

            }

            GroupHeader(stringResource(R.string.settings_group_accounts))
            SectionCard(
                stringResource(R.string.settings_connect_title), Icons.Filled.AccountCircle,
                subtitle = stringResource(R.string.settings_connect_subtitle)
            ) {

            // Empfohlener Weg: Assistent mit fertigen Server-Vorlagen — nur
            // Anbieter wählen, E-Mail und Passwort eingeben.
            Button(onClick = onOpenSetup, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.settings_setup_wizard_start))
            }
            Text(
                stringResource(R.string.settings_setup_wizard_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            HorizontalDivider()
            Spacer(Modifier.height(4.dp))

            if (googleConnected && !addingAccount) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.settings_google_connected),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                connectedEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        OutlinedButton(onClick = {
                            GoogleAuth.signOut()
                            googleConnected = false
                            scope.launch {
                                snackbar.showSnackbar(
                                    context.getString(R.string.settings_google_disconnected_snack)
                                )
                            }
                        }) { Text(stringResource(R.string.settings_disconnect)) }
                    }
                }
                // Weiteres Konto anlegen, OHNE das aktuelle zu trennen —
                // im eigenen Popup mit allen Feldern und Speichern-Knopf
                OutlinedButton(onClick = { showAddAccount = true }) {
                    Text(stringResource(R.string.settings_add_account))
                }
            } else {
                // Auch ohne Google-Konto: neues Konto im Popup anlegen,
                // statt die Felder des aktiven Kontos umzuschreiben
                OutlinedButton(onClick = { showAddAccount = true }) {
                    Text(stringResource(R.string.settings_add_account))
                }
                Spacer(Modifier.height(4.dp))
                if (addingAccount) {
                    Text(
                        stringResource(R.string.settings_add_account_hint, connectedEmail),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(onClick = {
                        addingAccount = false
                        email = Prefs.email
                        password = Prefs.appPassword
                        loginUserField = Prefs.loginUser
                        providerId = providerIdFor(Prefs.imapHost)
                        imapHostField = Prefs.imapHost
                        imapPortField = Prefs.imapPort.toString()
                        smtpHostField = Prefs.smtpHost
                        smtpPortField = Prefs.smtpPort.toString()
                    }) { Text(stringResource(R.string.settings_add_account_cancel)) }
                    Spacer(Modifier.height(4.dp))
                }
                // Google-Anmeldung nur im Entwicklermodus (7-mal auf die
                // Versionsnummer tippen): Ohne Google-Überprüfung funktioniert
                // sie ausschließlich für eingetragene Testnutzer — normale
                // Nutzer würden nur eine Google-Fehlermeldung sehen.
                if (devMode) {
                    Button(
                        onClick = {
                            try {
                                authLauncher.launch(
                                    authService.getAuthorizationRequestIntent(GoogleAuth.buildAuthRequest())
                                )
                            } catch (e: Exception) {
                                scope.launch {
                                    snackbar.showSnackbar(
                                        context.getString(
                                            R.string.settings_google_signin_failed, e.message
                                        )
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_google_signin))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.settings_google_signin_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                }
                // Verbundenes Konto nur ANZEIGEN — die ausgefuellten
                // Eingabefelder standen sonst dauerhaft offen herum und
                // wirkten nach dem Einrichten wie ein unfertiges Formular.
                // Bearbeiten klappt das Formular bewusst erst auf.
                Text(
                    stringResource(R.string.settings_connected_as, connectedEmail),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                OutlinedButton(onClick = { editConnection = !editConnection }) {
                    Text(
                        if (editConnection) {
                            stringResource(R.string.settings_edit_connection_close)
                        } else stringResource(R.string.settings_edit_connection)
                    )
                }
                if (editConnection) {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (devMode) stringResource(R.string.settings_manual_alt)
                    else stringResource(R.string.settings_manual),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                // Anbieter-Auswahl: setzt die IMAP-/SMTP-Server automatisch
                Box {
                    OutlinedTextField(
                        value = mailProviders.firstOrNull { it.id == providerId }?.displayLabel()
                            ?: stringResource(R.string.settings_provider_custom),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.settings_provider)) },
                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Unsichtbare Klickfläche über dem schreibgeschützten Feld
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { providerMenuOpen = true }
                    )
                    DropdownMenu(
                        expanded = providerMenuOpen,
                        onDismissRequest = { providerMenuOpen = false }
                    ) {
                        mailProviders.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.displayLabel()) },
                                onClick = {
                                    providerMenuOpen = false
                                    providerId = p.id
                                    if (p.imap.isNotBlank()) {
                                        imapHostField = p.imap
                                        imapPortField = p.imapPort.toString()
                                        smtpHostField = p.smtp
                                        smtpPortField = p.smtpPort.toString()
                                    }
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(stringResource(R.string.settings_email_address)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.settings_password_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                // Abweichender Anmeldename: nur ausfüllen, wenn der Anbieter
                // sich NICHT mit der Mail-Adresse anmeldet
                OutlinedTextField(
                    value = loginUserField,
                    onValueChange = { loginUserField = it },
                    label = { Text(stringResource(R.string.setup_login_user)) },
                    supportingText = {
                        Text(stringResource(R.string.setup_login_user_hint))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (providerId == "custom") {
                    Spacer(Modifier.height(10.dp))
                    Row {
                        OutlinedTextField(
                            value = imapHostField,
                            onValueChange = { imapHostField = it },
                            label = { Text(stringResource(R.string.settings_imap_server)) },
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            value = imapPortField,
                            onValueChange = { imapPortField = it },
                            label = { Text(stringResource(R.string.settings_port)) },
                            singleLine = true,
                            modifier = Modifier.weight(0.3f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row {
                        OutlinedTextField(
                            value = smtpHostField,
                            onValueChange = { smtpHostField = it },
                            label = { Text(stringResource(R.string.settings_smtp_server)) },
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            value = smtpPortField,
                            onValueChange = { smtpPortField = it },
                            label = { Text(stringResource(R.string.settings_port)) },
                            singleLine = true,
                            modifier = Modifier.weight(0.3f)
                        )
                    }
                    Text(
                        stringResource(R.string.settings_smtp_port_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (providerId == "gmail") {
                    OutlinedButton(onClick = {
                        openInAppTab(context, "https://myaccount.google.com/apppasswords")
                    }) {
                        Text(stringResource(R.string.settings_gmail_app_password))
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                } // Ende editConnection (Formular nur beim Bearbeiten sichtbar)
            }

            }

            SectionCard(
                stringResource(R.string.settings_accounts_title), Icons.Filled.People,
                subtitle = stringResource(R.string.settings_accounts_subtitle)
            ) {
            Text(
                stringResource(R.string.settings_accounts_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            val colorsVersion by Prefs.accountColorsFlow.collectAsState()
            var colorPickerFor by remember { mutableStateOf<String?>(null) }
            colorPickerFor?.let { accEmail ->
                AlertDialog(
                    onDismissRequest = { colorPickerFor = null },
                    title = { Text(stringResource(R.string.settings_account_color_title)) },
                    text = {
                        Column {
                            Text(
                                accEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            accountPalette.chunked(4).forEach { rowColors ->
                                Row {
                                    rowColors.forEach { c ->
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .padding(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(c))
                                                .clickable {
                                                    Prefs.setAccountColor(accEmail, c)
                                                    colorPickerFor = null
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            Prefs.setAccountColor(accEmail, null)
                            colorPickerFor = null
                        }) { Text(stringResource(R.string.settings_no_color)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { colorPickerFor = null }) { Text(stringResource(R.string.settings_cancel)) }
                    }
                )
            }
            // Anzeigename je Konto: erscheint in Konto-Leiste, Titel, Menü,
            // Benachrichtigung — statt der Adresse bzw. Domain
            var namePickerFor by remember { mutableStateOf<String?>(null) }
            namePickerFor?.let { accEmail ->
                var nameText by remember(accEmail) {
                    mutableStateOf(Prefs.accountName(accEmail))
                }
                AlertDialog(
                    onDismissRequest = { namePickerFor = null },
                    title = { Text(stringResource(R.string.settings_account_name_title)) },
                    text = {
                        Column {
                            Text(
                                accEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = nameText,
                                onValueChange = { nameText = it.take(24) },
                                label = { Text(stringResource(R.string.settings_account_name)) },
                                placeholder = {
                                    Text(stringResource(R.string.settings_account_name_hint))
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.settings_account_name_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            Prefs.setAccountName(accEmail, nameText)
                            namePickerFor = null
                        }) { Text(stringResource(R.string.settings_save)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { namePickerFor = null }) {
                            Text(stringResource(R.string.settings_cancel))
                        }
                    }
                )
            }
            // Sichtbare Ordner je Konto (abgewählte verschwinden aus dem Ordner-Menü)
            var folderPickerFor by remember { mutableStateOf<String?>(null) }
            val hiddenVersion by Prefs.hiddenFoldersFlow.collectAsState()
            folderPickerFor?.let { accEmail ->
                val hidden = remember(hiddenVersion, accEmail) { Prefs.hiddenFolders(accEmail) }
                AlertDialog(
                    onDismissRequest = { folderPickerFor = null },
                    title = { Text(stringResource(R.string.settings_visible_folders)) },
                    text = {
                        // Kann bei vielen Server-Ordnern lang werden → scrollbar
                        Column(
                            modifier = Modifier
                                .heightIn(max = 460.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                accEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.settings_visible_folders_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            MailRepository.MailFolder.entries
                                .filter { it != MailRepository.MailFolder.INBOX }
                                .forEach { f ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        androidx.compose.material3.Checkbox(
                                            checked = f.name !in hidden,
                                            onCheckedChange = { show ->
                                                val newHidden =
                                                    if (show) hidden - f.name else hidden + f.name
                                                Prefs.setHiddenFolders(accEmail, newHidden)
                                                // Wird der gerade geöffnete Ordner ausgeblendet,
                                                // zurück in den Posteingang wechseln
                                                if (!show &&
                                                    accEmail.equals(Prefs.email, ignoreCase = true) &&
                                                    MailRepository.currentFolder.value == f
                                                ) {
                                                    scope.launch {
                                                        MailRepository.switchFolder(
                                                            MailRepository.MailFolder.INBOX
                                                        )
                                                    }
                                                }
                                            }
                                        )
                                        Text(f.label, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }

                            // Weitere Ordner direkt vom Server: einmal beim
                            // Öffnen des Dialogs abfragen, danach ankreuzbar
                            var serverFolders by remember(accEmail) {
                                mutableStateOf<List<String>?>(null)
                            }
                            var serverError by remember(accEmail) {
                                mutableStateOf<String?>(null)
                            }
                            LaunchedEffect(accEmail) {
                                serverFolders = try {
                                    MailRepository.listServerFolders(accEmail)
                                        .filter { !MailRepository.isStandardFolderName(it) }
                                } catch (e: Exception) {
                                    serverError = e.message ?: e.javaClass.simpleName
                                    emptyList()
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            SectionTitle(stringResource(R.string.settings_more_folders))
                            Text(
                                stringResource(R.string.settings_more_folders_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            val extra = remember(hiddenVersion, accEmail) {
                                Prefs.extraFolders(accEmail)
                            }
                            when {
                                serverFolders == null -> Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.material3.CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        stringResource(R.string.settings_more_folders_loading),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                serverError != null -> Text(
                                    stringResource(
                                        R.string.settings_more_folders_failed, serverError ?: ""
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                serverFolders!!.isEmpty() -> Text(
                                    stringResource(R.string.settings_more_folders_none),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                else -> serverFolders!!.forEach { path ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        androidx.compose.material3.Checkbox(
                                            checked = path in extra,
                                            onCheckedChange = { show ->
                                                val next =
                                                    if (show) extra + path else extra - path
                                                Prefs.setExtraFolders(accEmail, next)
                                                // Ausgeblendeter offener Ordner → zurück
                                                if (!show &&
                                                    accEmail.equals(Prefs.email, ignoreCase = true) &&
                                                    MailRepository.customFolder.value == path
                                                ) {
                                                    scope.launch {
                                                        MailRepository.switchFolder(
                                                            MailRepository.MailFolder.INBOX
                                                        )
                                                    }
                                                }
                                            }
                                        )
                                        Text(path, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { folderPickerFor = null }) { Text(stringResource(R.string.settings_done)) }
                    }
                )
            }
            accountList.forEach { acc ->
                val active = acc.email.equals(Prefs.email, ignoreCase = true)
                val dotColor = remember(colorsVersion, acc.email) {
                    Prefs.accountColor(acc.email)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Farbpunkt zeigt die aktuell gewählte Konto-Farbe
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    dotColor?.let { Color(it) }
                                        ?: MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                        )
                        Spacer(Modifier.width(10.dp))
                        val accName = remember(colorsVersion, acc.email) {
                            Prefs.accountName(acc.email)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            val shown = accName.ifBlank { acc.email }
                            Text(
                                if (active) {
                                    stringResource(R.string.settings_account_active, shown)
                                } else shown,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                            // Mit eigenem Namen bleibt die Adresse darunter sichtbar
                            if (accName.isNotBlank()) {
                                Text(
                                    acc.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        // Reihenfolge festlegen: so stehen die Konten in der
                        // Konto-Leiste unter der Suche und im Konto-Menü
                        if (accountList.size > 1) {
                            val pos = accountList.indexOf(acc)
                            IconButton(
                                enabled = pos > 0,
                                onClick = {
                                    Prefs.moveAccount(acc.email, -1)
                                    accountList = Prefs.accounts()
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.KeyboardArrowUp,
                                    contentDescription =
                                        stringResource(R.string.settings_account_move_up)
                                )
                            }
                            IconButton(
                                enabled = pos < accountList.lastIndex,
                                onClick = {
                                    Prefs.moveAccount(acc.email, 1)
                                    accountList = Prefs.accounts()
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.KeyboardArrowDown,
                                    contentDescription =
                                        stringResource(R.string.settings_account_move_down)
                                )
                            }
                        }
                        if (!active) {
                            IconButton(onClick = {
                                Prefs.removeAccount(acc.email)
                                accountList = Prefs.accounts()
                                // Push-Verbindung des entfernten Kontos beenden
                                MailSyncService.restart(context)
                            }) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.settings_account_remove),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    // Klar beschriftete Aktionen statt kleiner Symbole; seitlich
                    // wischbar, weil drei Knöpfe schmale Displays sprengen
                    Row(
                        modifier = Modifier
                            .padding(start = 32.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { namePickerFor = acc.email },
                            label = { Text(stringResource(R.string.settings_account_name)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                        // Zugangsdaten je Konto bearbeiten — Google-Konten
                        // haben keine (Anmeldung läuft über das Google-Fenster)
                        if (acc.authMethod != "oauth") {
                            AssistChip(
                                onClick = { editAccountFor = acc },
                                label = {
                                    Text(stringResource(R.string.settings_account_credentials))
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                        AssistChip(
                            onClick = { colorPickerFor = acc.email },
                            label = { Text(stringResource(R.string.settings_choose_color)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Palette,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                        AssistChip(
                            onClick = { folderPickerFor = acc.email },
                            label = { Text(stringResource(R.string.settings_visible_folders)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Folder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }

            // Standard-Absender für neue Mails
            if (accountList.size > 1) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                SectionTitle(stringResource(R.string.settings_default_sender))
                Text(
                    stringResource(R.string.settings_default_sender_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                var defaultSender by remember { mutableStateOf(Prefs.defaultSendAccount) }
                var senderMenuOpen by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.settings_send_new_via),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { senderMenuOpen = true }
                        ) {
                            Text(
                                if (defaultSender.isBlank()) {
                                    stringResource(R.string.settings_active_account)
                                } else defaultSender,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Icon(
                                Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        DropdownMenu(
                            expanded = senderMenuOpen,
                            onDismissRequest = { senderMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.settings_active_account)) },
                                onClick = {
                                    senderMenuOpen = false
                                    defaultSender = ""
                                    Prefs.defaultSendAccount = ""
                                }
                            )
                            accountList.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text(acc.email) },
                                    onClick = {
                                        senderMenuOpen = false
                                        defaultSender = acc.email
                                        Prefs.defaultSendAccount = acc.email
                                    }
                                )
                            }
                        }
                    }
                }
            }

            }

            GroupHeader(stringResource(R.string.settings_group_appearance))
            SectionCard(
                stringResource(R.string.settings_appearance_title), Icons.Filled.Palette,
                subtitle = stringResource(R.string.settings_appearance_subtitle)
            ) {
            listOf(
                "system" to stringResource(R.string.settings_darkmode_system),
                "light" to stringResource(R.string.settings_darkmode_light),
                "dark" to stringResource(R.string.settings_darkmode_dark)
            ).forEach { (id, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { Prefs.darkMode = id }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = darkMode == id,
                        onClick = { Prefs.darkMode = id }
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(label, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(Modifier.height(12.dp))
            SectionTitle(stringResource(R.string.settings_color_scheme))
            colorSchemes.forEach { scheme ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { Prefs.colorScheme = scheme.id }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedScheme == scheme.id,
                        onClick = { Prefs.colorScheme = scheme.id }
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(scheme.preview, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        stringResource(scheme.labelRes),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Frei wählbare Akzentfarbe mit eigenem Farbwähler
            val customColor by Prefs.customColorFlow.collectAsState()
            var showColorPicker by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (selectedScheme == "custom") showColorPicker = true
                        else Prefs.colorScheme = "custom"
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedScheme == "custom",
                    onClick = { Prefs.colorScheme = "custom" }
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(Color(customColor), CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    stringResource(R.string.settings_custom_color),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { showColorPicker = true }) { Text(stringResource(R.string.settings_change)) }
            }
            if (showColorPicker) {
                ColorPickerDialog(
                    initial = customColor,
                    onDismiss = { showColorPicker = false },
                    onPick = { picked ->
                        Prefs.customColor = picked
                        Prefs.colorScheme = "custom"
                        showColorPicker = false
                    }
                )
            }

            // Wie stark die gewählte Farbe die Flächen der App tönt
            // (Hintergründe, Karten, Suchfeld, Leisten, Mail-Kopf)
            Spacer(Modifier.height(12.dp))
            val colorIntensity by Prefs.colorIntensityFlow.collectAsState()
            DesignChoiceRow(
                title = stringResource(R.string.settings_color_intensity),
                desc = stringResource(R.string.settings_color_intensity_desc),
                options = listOf(
                    "off" to stringResource(R.string.settings_color_intensity_off),
                    "soft" to stringResource(R.string.settings_color_intensity_soft),
                    "strong" to stringResource(R.string.settings_color_intensity_strong)
                ),
                selected = colorIntensity,
                onSelect = { Prefs.colorIntensity = it }
            )

            // Absender-Logos: bunte Marken-Logos zurücknehmen oder abschalten,
            // damit die gewählte Farbe das Bild bestimmt
            Spacer(Modifier.height(12.dp))
            val logoStyle by Prefs.logoStyleFlow.collectAsState()
            DesignChoiceRow(
                title = stringResource(R.string.settings_logo_style),
                desc = stringResource(R.string.settings_logo_style_desc),
                options = listOf(
                    "color" to stringResource(R.string.settings_logo_style_color),
                    "muted" to stringResource(R.string.settings_logo_style_muted),
                    "gray" to stringResource(R.string.settings_logo_style_gray),
                    "off" to stringResource(R.string.settings_logo_style_off)
                ),
                selected = logoStyle,
                onSelect = { Prefs.logoStyle = it }
            )

            // Schlichtes Design: Mail-Listen ohne Verläufe/Hintergründe —
            // wirkt auf Liste, Kacheln und kleine Kacheln, hell wie dunkel
            Spacer(Modifier.height(12.dp))
            val plainDesign by Prefs.plainDesignFlow.collectAsState()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_plain_design),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.settings_plain_design_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Switch(
                    checked = plainDesign,
                    onCheckedChange = { Prefs.plainDesign = it }
                )
            }

            }

            SectionCard(
                stringResource(R.string.settings_inbox_title), Icons.Filled.Inbox,
                subtitle = stringResource(R.string.settings_inbox_subtitle)
            ) {
            SectionTitle(stringResource(R.string.settings_display))
            val inboxLayout by Prefs.inboxLayoutFlow.collectAsState()
            listOf(
                Triple(
                    "list",
                    stringResource(R.string.settings_layout_list_title),
                    stringResource(R.string.settings_layout_list_desc)
                ),
                Triple(
                    "blocks",
                    stringResource(R.string.settings_layout_blocks_title),
                    stringResource(R.string.settings_layout_blocks_desc)
                ),
                Triple(
                    "blocks3",
                    stringResource(R.string.settings_layout_blocks3_title),
                    stringResource(R.string.settings_layout_blocks3_desc)
                )
            ).forEach { (id, title, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { Prefs.inboxLayout = id },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = inboxLayout == id,
                        onClick = { Prefs.inboxLayout = id }
                    )
                    Column {
                        Text(title, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_conversation_view),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.settings_conversation_view_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Switch(
                    checked = conversationView,
                    onCheckedChange = { Prefs.conversationView = it }
                )
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            SectionTitle(stringResource(R.string.settings_swipe_gestures))
            Text(
                stringResource(R.string.settings_swipe_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            val swipeLeftAction by Prefs.swipeLeftFlow.collectAsState()
            val swipeRightAction by Prefs.swipeRightFlow.collectAsState()
            SwipeActionPicker(stringResource(R.string.settings_swipe_left), swipeLeftAction) {
                Prefs.swipeLeftAction = it
            }
            SwipeActionPicker(stringResource(R.string.settings_swipe_right), swipeRightAction) {
                Prefs.swipeRightAction = it
            }

            }

            // Alles, was die App von sich aus tut oder zusätzlich anbietet,
            // lässt sich hier einzeln abschalten
            SectionCard(
                stringResource(R.string.settings_features_title), Icons.Filled.Tune,
                subtitle = stringResource(R.string.settings_features_subtitle)
            ) {
            FeatureSwitchRow(
                Prefs.Feature.AI, R.string.feat_ai, R.string.feat_ai_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.PHISHING, R.string.feat_phishing, R.string.feat_phishing_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.SNIPPETS, R.string.feat_snippets, R.string.feat_snippets_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.PREFETCH, R.string.feat_prefetch, R.string.feat_prefetch_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.AUTO_READ, R.string.feat_auto_read, R.string.feat_auto_read_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.UNDO, R.string.feat_undo, R.string.feat_undo_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.SWIPE_HAPTIC, R.string.feat_swipe_haptic,
                R.string.feat_swipe_haptic_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.BADGE, R.string.feat_badge, R.string.feat_badge_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.SEND_LATER, R.string.feat_send_later, R.string.feat_send_later_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.SNOOZE, R.string.feat_snooze, R.string.feat_snooze_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.ATTACHMENTS, R.string.feat_attachments,
                R.string.feat_attachments_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.STATS, R.string.feat_stats, R.string.feat_stats_desc
            )
            FeatureSwitchRow(
                Prefs.Feature.PDF, R.string.feat_pdf, R.string.feat_pdf_desc
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.settings_features_more),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            }

            GroupHeader(stringResource(R.string.settings_group_notifications))
            SectionCard(
                stringResource(R.string.settings_push_title), Icons.Filled.Sync,
                subtitle = stringResource(R.string.settings_push_subtitle)
            ) {
            val pushStatus by MailSyncService.pushStatus.collectAsState()
            val perAccount by MailSyncService.pushStatusByAccount.collectAsState()
            if (perAccount.size > 1) {
                // Mehrere Postfächer: Zustand jeder Verbindung einzeln zeigen
                perAccount.entries.sortedBy { it.key }.forEach { (acctEmail, st) ->
                    Text(
                        "${Prefs.accountLabel(acctEmail)}: ${pushStateText(st)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                Text(
                    pushStateText(pushStatus),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(8.dp))
            Row {
                OutlinedButton(onClick = {
                    MailSyncService.restart(context)
                    scope.launch {
                        snackbar.showSnackbar(context.getString(R.string.settings_push_restarted))
                    }
                }) { Text(stringResource(R.string.settings_push_restart)) }
                val pm = context.getSystemService(android.os.PowerManager::class.java)
                if (pm?.isIgnoringBatteryOptimizations(context.packageName) != true) {
                    OutlinedButton(onClick = {
                        try {
                            context.startActivity(
                                android.content.Intent(
                                    android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    android.net.Uri.parse("package:${context.packageName}")
                                )
                            )
                        } catch (e: Exception) {
                            scope.launch {
                                snackbar.showSnackbar(
                                    context.getString(R.string.settings_battery_manual)
                                )
                            }
                        }
                    }) { Text(stringResource(R.string.settings_battery_exempt)) }
                }
            }
            Text(
                stringResource(R.string.settings_battery_tip),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            // Sparmodus: kein Dauer-Dienst, dafür Prüfung alle ~15 Minuten
            val pushMode by Prefs.pushModeFlow.collectAsState()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_eco_title),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.settings_eco_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Switch(
                    checked = pushMode == "eco",
                    onCheckedChange = { eco ->
                        Prefs.pushMode = if (eco) "eco" else "push"
                        if (eco) {
                            context.stopService(
                                android.content.Intent(context, MailSyncService::class.java)
                            )
                            scope.launch {
                                snackbar.showSnackbar(
                                    context.getString(R.string.settings_eco_on_snack)
                                )
                            }
                        } else {
                            MailSyncService.start(context)
                            scope.launch {
                                snackbar.showSnackbar(
                                    context.getString(R.string.settings_push_on_snack)
                                )
                            }
                        }
                    }
                )
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            SectionTitle(stringResource(R.string.settings_notif_buttons))
            Text(
                stringResource(R.string.settings_notif_buttons_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val notifActions by Prefs.notifActionsFlow.collectAsState()
            val actionLabels = mapOf(
                "reply" to stringResource(R.string.settings_notif_reply),
                "read" to stringResource(R.string.settings_notif_read),
                "archive" to stringResource(R.string.settings_swipe_archive),
                "delete" to stringResource(R.string.settings_swipe_delete)
            )
            // Gewählte zuerst — in gespeicherter Reihenfolge (= Reihenfolge
            // in der Benachrichtigung), danach die abgewählten
            val orderedActions = notifActions +
                listOf("reply", "read", "archive", "delete").filter { it !in notifActions }
            var draggingAction by remember { mutableStateOf<String?>(null) }
            var dragOffsetY by remember { mutableStateOf(0f) }
            val actionRowHeight = 52.dp
            val actionRowPx = with(androidx.compose.ui.platform.LocalDensity.current) {
                actionRowHeight.toPx()
            }
            fun moveAction(key: String, dir: Int) {
                val list = Prefs.notifActions.toMutableList()
                val i = list.indexOf(key)
                val j = i + dir
                if (i != -1 && j in list.indices) {
                    val tmp = list[j]
                    list[j] = list[i]
                    list[i] = tmp
                    Prefs.notifActions = list
                }
            }
            orderedActions.forEach { key ->
                val checked = key in notifActions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(actionRowHeight)
                        .graphicsLayer {
                            translationY = if (draggingAction == key) dragOffsetY else 0f
                        }
                        .zIndex(if (draggingAction == key) 1f else 0f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = checked,
                        onCheckedChange = { on ->
                            if (on && notifActions.size >= 3) {
                                scope.launch {
                                    snackbar.showSnackbar(
                                        context.getString(R.string.settings_notif_max3)
                                    )
                                }
                            } else {
                                Prefs.notifActions =
                                    if (on) notifActions + key else notifActions - key
                            }
                        }
                    )
                    Text(
                        actionLabels[key] ?: key,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    if (checked) {
                        Icon(
                            Icons.Filled.DragHandle,
                            contentDescription = stringResource(R.string.settings_notif_drag),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.pointerInput(key) {
                                detectVerticalDragGestures(
                                        onDragStart = {
                                            draggingAction = key
                                            dragOffsetY = 0f
                                        },
                                        onDragEnd = {
                                            draggingAction = null
                                            dragOffsetY = 0f
                                        },
                                        onDragCancel = {
                                            draggingAction = null
                                            dragOffsetY = 0f
                                        }
                                    ) { change, amount ->
                                        change.consume()
                                        dragOffsetY += amount
                                        while (dragOffsetY > actionRowPx * 0.6f) {
                                            moveAction(key, 1)
                                            dragOffsetY -= actionRowPx
                                        }
                                        while (dragOffsetY < -actionRowPx * 0.6f) {
                                            moveAction(key, -1)
                                            dragOffsetY += actionRowPx
                                        }
                                    }
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            val radarOn by Prefs.radarFlow.collectAsState()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_radar_title),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.settings_radar_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Switch(
                    checked = radarOn,
                    onCheckedChange = { Prefs.radarEnabled = it }
                )
            }

            }


            GroupHeader(stringResource(R.string.settings_group_rules))
            SectionCard(
                stringResource(R.string.settings_sender_rules_title), Icons.Filled.Block,
                subtitle = stringResource(R.string.settings_sender_rules_subtitle)
            ) {
            val muted by Prefs.mutedFlow.collectAsState()
            val blocked by Prefs.blockedFlow.collectAsState()
            val senderSuggestions = remember {
                val set = LinkedHashSet<String>()
                MailRepository.messages.value.forEach {
                    if (it.fromAddress.contains("@")) set.add(it.fromAddress.lowercase())
                }
                Prefs.knownRecipients().keys.forEach { set.add(it) }
                set.toList()
            }
            SenderListSection(
                title = stringResource(R.string.settings_muted_title),
                description = stringResource(R.string.settings_muted_desc),
                entries = muted,
                suggestions = senderSuggestions,
                onAdd = { Prefs.addMuted(it) },
                onRemove = { Prefs.removeMuted(it) }
            )

            Spacer(Modifier.height(12.dp))
            SenderListSection(
                title = stringResource(R.string.settings_blocked_title),
                description = stringResource(R.string.settings_blocked_desc),
                entries = blocked,
                suggestions = senderSuggestions,
                onAdd = { Prefs.addBlocked(it) },
                onRemove = { Prefs.removeBlocked(it) }
            )

            Spacer(Modifier.height(12.dp))
            val vip by Prefs.vipFlow.collectAsState()
            val vipOnly by Prefs.vipOnlyFlow.collectAsState()
            SenderListSection(
                title = stringResource(R.string.settings_vip_title),
                description = stringResource(R.string.settings_vip_desc),
                entries = vip,
                suggestions = senderSuggestions,
                onAdd = { Prefs.addVip(it) },
                onRemove = { Prefs.removeVip(it) }
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_vip_only),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.settings_vip_only_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Switch(
                    checked = vipOnly,
                    onCheckedChange = { Prefs.vipOnlyNotifications = it }
                )
            }

            }

            SectionCard(
                stringResource(R.string.settings_contacts_title), Icons.Filled.Contacts,
                subtitle = stringResource(R.string.settings_contacts_subtitle)
            ) {
            var contactsVersion by remember { mutableStateOf(0) }
            val knownContacts = remember(contactsVersion) {
                Prefs.knownRecipients().toList().sortedBy { it.first }
            }
            Text(
                stringResource(R.string.settings_contacts_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            var newContactAddr by remember { mutableStateOf("") }
            var newContactName by remember { mutableStateOf("") }
            OutlinedTextField(
                value = newContactAddr,
                onValueChange = { newContactAddr = it },
                label = { Text(stringResource(R.string.settings_email_address)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newContactName,
                    onValueChange = { newContactName = it },
                    label = { Text(stringResource(R.string.settings_contact_name)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                TextButton(
                    enabled = newContactAddr.contains("@"),
                    onClick = {
                        Prefs.addKnownRecipients(
                            listOf(newContactAddr.trim() to newContactName.trim())
                        )
                        newContactAddr = ""
                        newContactName = ""
                        contactsVersion++
                    }
                ) { Text(stringResource(R.string.settings_add)) }
            }
            Spacer(Modifier.height(8.dp))
            if (knownContacts.isEmpty()) {
                Text(
                    stringResource(R.string.settings_contacts_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                knownContacts.forEach { (address, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SenderAvatar(
                            name = name.ifBlank { address },
                            address = address,
                            size = 24.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            if (name.isNotBlank()) {
                                Text(
                                    name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = {
                            Prefs.removeKnownRecipient(address)
                            contactsVersion++
                        }) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = stringResource(R.string.settings_contact_remove),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            }

            GroupHeader(stringResource(R.string.settings_group_writing))
            SectionCard(
                stringResource(R.string.settings_signature_title), Icons.Filled.Edit,
                subtitle = stringResource(R.string.settings_signature_subtitle)
            ) {
            if (Prefs.featuresOffFlow.collectAsState().value
                    .let { Prefs.Feature.PDF !in it }
            ) {
                SectionTitle(stringResource(R.string.settings_documents))
                Text(
                    stringResource(R.string.settings_documents_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onNewPdf) {
                    Icon(Icons.Filled.NoteAdd, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.inbox_new_pdf))
                }
            }

            Spacer(Modifier.height(12.dp))
            SectionTitle(stringResource(R.string.settings_signature))
            Text(
                stringResource(R.string.settings_signature_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = signatureText,
                onValueChange = {
                    signatureText = it
                    Prefs.signature = it
                },
                label = { Text(stringResource(R.string.settings_signature_label)) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            SectionTitle(stringResource(R.string.settings_templates))
            Text(
                stringResource(R.string.settings_templates_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            templates.forEachIndexed { index, (title, _) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        templates = templates.filterIndexed { i, _ -> i != index }
                        Prefs.saveMailTemplates(templates)
                    }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.settings_template_delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (templates.isEmpty()) {
                Text(
                    stringResource(R.string.settings_templates_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = { showTemplateDialog = true }) { Text(stringResource(R.string.settings_template_add)) }

            }

            GroupHeader(stringResource(R.string.settings_group_data))
            SectionCard(
                stringResource(R.string.settings_index_title), Icons.Filled.ManageSearch,
                subtitle = stringResource(R.string.settings_index_subtitle)
            ) {
            var indexStats by remember {
                mutableStateOf<com.jakober.klarmail.data.MailIndex.IndexStats?>(null)
            }
            var showClearIndexDialog by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                com.jakober.klarmail.data.MailIndex.init(context)
                indexStats = com.jakober.klarmail.data.MailIndex.stats()
            }
            Text(
                stringResource(R.string.settings_index_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            indexStats?.let { stats ->
                Text(
                    if (stats.mailCount == 0) stringResource(R.string.settings_index_empty)
                    else stringResource(
                        R.string.settings_index_status, stats.mailCount, formatDbSize(stats.dbBytes)
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(6.dp))
            }
            val indexOn by Prefs.indexEnabledFlow.collectAsState()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.settings_index_auto),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                androidx.compose.material3.Switch(
                    checked = indexOn,
                    onCheckedChange = { on -> Prefs.indexEnabled = on }
                )
            }
            Spacer(Modifier.height(6.dp))
            val indexYears by Prefs.indexYearsFlow.collectAsState()
            Text(
                stringResource(R.string.settings_index_years),
                style = MaterialTheme.typography.bodyLarge
            )
            listOf(
                1 to stringResource(R.string.settings_index_years_1),
                2 to stringResource(R.string.settings_index_years_2),
                5 to stringResource(R.string.settings_index_years_5),
                0 to stringResource(R.string.settings_index_years_all)
            ).forEach { (years, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { Prefs.indexYears = years }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = indexYears == years,
                        onClick = { Prefs.indexYears = years }
                    )
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(6.dp))
            val indexBuilding by com.jakober.klarmail.data.MailIndex.buildRunning.collectAsState()
            val indexBuildProgress by
                com.jakober.klarmail.data.MailIndex.buildProgress.collectAsState()
            val indexBuildTotal by com.jakober.klarmail.data.MailIndex.buildTotal.collectAsState()
            LaunchedEffect(indexBuilding, indexBuildProgress) {
                // Statuszeile (X Mails · Y MB) während des Aufbaus mitlaufen lassen
                indexStats = com.jakober.klarmail.data.MailIndex.stats()
            }
            if (indexBuilding) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (indexBuildTotal > 0) stringResource(
                            R.string.settings_index_building,
                            indexBuildProgress, indexBuildTotal
                        ) else stringResource(
                            R.string.settings_index_building_unknown, indexBuildProgress
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = { com.jakober.klarmail.data.MailIndex.cancelBuild() }) {
                        Text(stringResource(R.string.settings_cancel))
                    }
                }
            } else {
                Button(onClick = {
                    MailSyncService.startWithAction(
                        context, MailSyncService.ACTION_BUILD_INDEX
                    )
                }) { Text(stringResource(R.string.settings_index_build)) }
            }
            Text(
                stringResource(R.string.settings_index_build_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = { showClearIndexDialog = true },
                enabled = !indexBuilding
            ) {
                Text(stringResource(R.string.settings_index_clear))
            }
            if (showClearIndexDialog) {
                AlertDialog(
                    onDismissRequest = { showClearIndexDialog = false },
                    title = { Text(stringResource(R.string.settings_index_clear_title)) },
                    text = { Text(stringResource(R.string.settings_index_clear_text)) },
                    confirmButton = {
                        TextButton(onClick = {
                            showClearIndexDialog = false
                            scope.launch {
                                com.jakober.klarmail.data.MailIndex.clearAll()
                                indexStats = com.jakober.klarmail.data.MailIndex.stats()
                                snackbar.showSnackbar(
                                    context.getString(R.string.settings_index_cleared)
                                )
                            }
                        }) { Text(stringResource(R.string.settings_index_clear)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearIndexDialog = false }) {
                            Text(stringResource(R.string.settings_cancel))
                        }
                    }
                )
            }
            }

            SectionCard(
                stringResource(R.string.settings_backup_title), Icons.Filled.ImportExport,
                subtitle = stringResource(R.string.settings_backup_subtitle)
            ) {
            Text(
                stringResource(R.string.settings_backup_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            val exportLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                if (uri != null) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(Prefs.exportSettingsJson().toByteArray())
                        }
                        scope.launch {
                            snackbar.showSnackbar(context.getString(R.string.settings_backup_saved))
                        }
                    } catch (e: Exception) {
                        scope.launch {
                            snackbar.showSnackbar(
                                context.getString(R.string.settings_export_failed, e.message)
                            )
                        }
                    }
                }
            }
            val importLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    try {
                        val json = context.contentResolver.openInputStream(uri)
                            ?.use { it.readBytes().decodeToString() }
                            ?: throw IllegalStateException(
                                context.getString(R.string.settings_file_unreadable)
                            )
                        val count = Prefs.importSettingsJson(json)
                        scope.launch {
                            snackbar.showSnackbar(
                                context.getString(R.string.settings_import_count, count)
                            )
                        }
                    } catch (e: Exception) {
                        scope.launch {
                            snackbar.showSnackbar(
                                context.getString(R.string.settings_import_failed, e.message)
                            )
                        }
                    }
                }
            }
            Row {
                OutlinedButton(onClick = {
                    exportLauncher.launch("blockmail-einstellungen.json")
                }) { Text(stringResource(R.string.settings_backup_export)) }
                OutlinedButton(onClick = {
                    importLauncher.launch(arrayOf("application/json", "application/octet-stream"))
                }) { Text(stringResource(R.string.settings_backup_import)) }
            }
            }

            SectionCard(
                stringResource(R.string.settings_feedback_title), Icons.Filled.Feedback,
                subtitle = stringResource(R.string.settings_feedback_subtitle)
            ) {
            var showFeedbackDialog by remember { mutableStateOf(false) }
            var feedbackText by remember { mutableStateOf("") }
            var feedbackSending by remember { mutableStateOf(false) }
            Text(
                stringResource(R.string.settings_feedback_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(onClick = {
                if (Prefs.isConfigured) {
                    showFeedbackDialog = true
                } else {
                    scope.launch {
                        snackbar.showSnackbar(
                            context.getString(R.string.settings_feedback_connect_first)
                        )
                    }
                }
            }) { Text(stringResource(R.string.settings_feedback_write)) }
            Row {
                // Play-Store-Eintrag öffnen ("App bewerten") — wirkt erst
                // richtig, sobald die App öffentlich im Store ist
                OutlinedButton(onClick = {
                    val pkg = context.packageName
                    val flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                    try {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("market://details?id=$pkg")
                            ).addFlags(flags)
                        )
                    } catch (e: Exception) {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(
                                    "https://play.google.com/store/apps/details?id=$pkg"
                                )
                            ).addFlags(flags)
                        )
                    }
                }) { Text(stringResource(R.string.settings_rate_app)) }
                Spacer(Modifier.width(8.dp))
                // Einführungs-Tour jederzeit erneut ansehen
                OutlinedButton(onClick = onOpenTour) {
                    Text(stringResource(R.string.settings_tour))
                }
            }
            if (showFeedbackDialog) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { if (!feedbackSending) showFeedbackDialog = false },
                    title = { Text(stringResource(R.string.settings_feedback_title)) },
                    text = {
                        Column {
                            Text(
                                stringResource(R.string.settings_feedback_dialog_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = feedbackText,
                                onValueChange = { feedbackText = it },
                                placeholder = { Text(stringResource(R.string.settings_feedback_placeholder)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 140.dp)
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            enabled = feedbackText.isNotBlank() && !feedbackSending,
                            onClick = {
                                scope.launch {
                                    feedbackSending = true
                                    try {
                                        MailRepository.send(
                                            to = "mat.jakober@gmail.com",
                                            subject = context.getString(
                                                R.string.settings_feedback_subject,
                                                com.jakober.klarmail.BuildConfig.VERSION_NAME
                                            ),
                                            body = feedbackText.trim() + "\n\n" +
                                                context.getString(
                                                    R.string.settings_feedback_device_info,
                                                    com.jakober.klarmail.BuildConfig.VERSION_NAME,
                                                    android.os.Build.VERSION.RELEASE,
                                                    android.os.Build.MANUFACTURER,
                                                    android.os.Build.MODEL
                                                )
                                        )
                                        showFeedbackDialog = false
                                        feedbackText = ""
                                        snackbar.showSnackbar(
                                            context.getString(R.string.settings_feedback_sent)
                                        )
                                    } catch (e: Exception) {
                                        snackbar.showSnackbar(
                                            context.getString(
                                                R.string.settings_feedback_send_failed, e.message
                                            )
                                        )
                                    } finally {
                                        feedbackSending = false
                                    }
                                }
                            }
                        ) {
                            Text(
                                if (feedbackSending) stringResource(R.string.settings_feedback_sending)
                                else stringResource(R.string.settings_feedback_send)
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            enabled = !feedbackSending,
                            onClick = { showFeedbackDialog = false }
                        ) { Text(stringResource(R.string.settings_cancel)) }
                    }
                )
            }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    // Manuelle Zugangsdaten speichern: im Hinzufügen-Modus auch
                    // dann, wenn gerade ein Google-Konto verbunden ist
                    // Nur speichern, wenn das Formular auch offen war —
                    // sonst wuerde der Speichern-Knopf unten das aktive
                    // Konto grundlos neu setzen
                    val manualSave = (addingAccount || (!googleConnected && editConnection)) &&
                        email.isNotBlank() && password.isNotBlank()
                    if (manualSave) {
                        Prefs.snapshotActiveAccount()
                        Prefs.email = email
                        Prefs.appPassword = password
                        Prefs.imapHost = imapHostField.trim()
                        Prefs.imapPort = imapPortField.trim().toIntOrNull() ?: 993
                        Prefs.smtpHost = smtpHostField.trim()
                        Prefs.smtpPort = smtpPortField.trim().toIntOrNull() ?: 465
                        Prefs.authMethod = "password"
                        // Abweichender Anmeldename (leer = Mail-Adresse)
                        Prefs.loginUser = loginUserField.trim()
                        Prefs.snapshotActiveAccount()
                        googleConnected = false
                        addingAccount = false
                        accountList = Prefs.accounts()
                    }
                    if (manualSave) {
                        // Vollständiger Kontowechsel auf das neue Konto
                        scope.launch {
                            MailRepository.switchAccount(
                                Prefs.Account(
                                    Prefs.email, Prefs.authMethod, Prefs.appPassword,
                                    Prefs.refreshToken, Prefs.imapHost, Prefs.imapPort,
                                    Prefs.smtpHost, Prefs.smtpPort,
                                    loginUser = Prefs.loginUser
                                )
                            )
                        }
                    } else if (Prefs.isConfigured) {
                        MailSyncService.start(context)
                        scope.launch { MailRepository.refresh() }
                    }
                    scope.launch { snackbar.showSnackbar(context.getString(R.string.settings_saved)) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.settings_save))
            }
            Spacer(Modifier.height(16.dp))
            // 7-mal tippen schaltet den Entwicklermodus um (Google-Anmeldung)
            var versionTaps by remember { mutableStateOf(0) }
            Text(
                if (devMode) {
                    stringResource(
                        R.string.settings_version_devmode,
                        com.jakober.klarmail.BuildConfig.VERSION_NAME
                    )
                } else {
                    stringResource(
                        R.string.settings_version,
                        com.jakober.klarmail.BuildConfig.VERSION_NAME
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        versionTaps++
                        if (versionTaps >= 7) {
                            versionTaps = 0
                            val newState = !Prefs.devMode
                            Prefs.devMode = newState
                            scope.launch {
                                snackbar.showSnackbar(
                                    if (newState) {
                                        context.getString(R.string.settings_devmode_on)
                                    } else {
                                        context.getString(R.string.settings_devmode_off)
                                    }
                                )
                            }
                        }
                    },
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SenderListSection(
    title: String,
    description: String,
    entries: Set<String>,
    suggestions: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    SectionTitle(title)
    Text(
        description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))

    // Vorhandene Einträge
    entries.forEach { addr ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(addr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = { onRemove(addr) }) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = stringResource(R.string.settings_remove),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
    if (entries.isEmpty()) {
        Text(
            stringResource(R.string.settings_no_entries),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(Modifier.height(8.dp))
    var input by remember { mutableStateOf("") }
    var suggestOpen by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text(stringResource(R.string.settings_email_address)) },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        TextButton(
            enabled = input.contains("@"),
            onClick = { onAdd(input); input = "" }
        ) { Text(stringResource(R.string.settings_add)) }
    }
    Box {
        OutlinedButton(onClick = { suggestOpen = true }) { Text(stringResource(R.string.settings_pick_known)) }
        androidx.compose.material3.DropdownMenu(
            expanded = suggestOpen,
            onDismissRequest = { suggestOpen = false }
        ) {
            val available = suggestions.filter { it !in entries }
            if (available.isEmpty()) {
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(stringResource(R.string.settings_no_suggestions)) },
                    onClick = { suggestOpen = false },
                    enabled = false
                )
            } else {
                available.take(30).forEach { addr ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(addr) },
                        onClick = { onAdd(addr); suggestOpen = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
    )
}

/** Große Gruppen-Überschrift zwischen den Einstellungs-Karten. */
@Composable
private fun GroupHeader(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 18.dp, bottom = 8.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(12.dp))
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

/** Menschenlesbare Größe der Index-Datenbank (MB mit einer Nachkommastelle). */
private fun formatDbSize(bytes: Long): String =
    if (bytes < 1_000_000) {
        String.format(java.util.Locale.getDefault(), "%d kB", bytes / 1000)
    } else {
        String.format(java.util.Locale.getDefault(), "%.1f MB", bytes / 1_000_000.0)
    }

/** Abgerundete Einstellungs-Karte mit Symbol, Titel und optionalem Untertitel. */
@Composable
private fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    subtitle: String? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    androidx.compose.material3.Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
    Spacer(Modifier.height(12.dp))
}

/**
 * Übersetzt den sprachneutralen Push-Zustand des Dienstes live in die
 * aktuelle App-Sprache — so bleibt die Statuszeile bei Sprachwechsel korrekt.
 */
@Composable
private fun pushStateText(st: MailSyncService.PushState): String = when (st.kind) {
    MailSyncService.PushKind.NOT_STARTED ->
        stringResource(R.string.svc_push_not_started)
    MailSyncService.PushKind.NO_ACCOUNT ->
        stringResource(R.string.svc_no_account)
    MailSyncService.PushKind.NET_CHANGE ->
        stringResource(R.string.svc_push_net_change, st.time)
    MailSyncService.PushKind.CONNECTING ->
        stringResource(R.string.svc_push_connecting, st.time)
    MailSyncService.PushKind.WAITING ->
        stringResource(R.string.svc_push_connected_waiting, st.time)
    MailSyncService.PushKind.PROCESSED ->
        stringResource(R.string.svc_push_connected_processed, st.time)
    MailSyncService.PushKind.DISCONNECTED ->
        stringResource(R.string.svc_push_disconnected_retry, st.time)
    MailSyncService.PushKind.DISCONNECTED_ERROR ->
        stringResource(
            R.string.svc_push_disconnected_error,
            st.time,
            st.detail.ifBlank { stringResource(R.string.svc_error_generic) },
            st.retrySeconds
        )
    MailSyncService.PushKind.STOPPED ->
        stringResource(R.string.svc_push_stopped)
}
