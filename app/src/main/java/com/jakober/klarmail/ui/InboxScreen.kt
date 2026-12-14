package com.jakober.klarmail.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AllInbox
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoAwesomeMosaic
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tonality
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakober.klarmail.R
import com.jakober.klarmail.data.MailIndex
import com.jakober.klarmail.data.MailMessage
import com.jakober.klarmail.data.MailRepository
import com.jakober.klarmail.data.Prefs
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Stoppwörter (de + en), die als Suchstichwörter für die KI-Stichwortsuche
 * nichts taugen — Frage-, Füll- und Mail-Allerweltswörter.
 */
private val aiStopWords = setOf(
    // Deutsch
    "der", "die", "das", "den", "dem", "des", "ein", "eine", "einen", "einem",
    "einer", "und", "oder", "aber", "nicht", "kein", "keine", "ich", "du",
    "wir", "ihr", "sie", "mir", "mich", "dir", "dich", "uns", "mein", "meine",
    "meinem", "meinen", "meiner", "was", "wer", "wie", "wann", "wo", "warum",
    "wieso", "welche", "welcher", "welches", "hat", "habe", "haben", "hatte",
    "ist", "sind", "war", "waren", "wird", "werden", "wurde", "kam", "kommt",
    "gibt", "gab", "mit", "von", "vom", "aus", "bei", "für", "nach", "über",
    "unter", "auf", "zum", "zur", "als", "auch", "noch", "schon", "mal",
    "alle", "alles", "etwas", "heute", "gestern", "letzte", "letzten",
    "letzter", "letztes", "neue", "neuen", "zeig", "zeige", "zeigen", "such",
    "suche", "finde", "mail", "mails", "email", "emails", "nachricht",
    "nachrichten", "geschrieben", "geschickt", "gesendet", "bekommen",
    "erhalten",
    // Englisch
    "the", "and", "for", "not", "any", "all", "you", "your", "this", "that",
    "what", "who", "when", "where", "why", "how", "which", "did", "does",
    "has", "have", "had", "was", "were", "will", "are", "with", "from",
    "about", "show", "find", "search", "give", "get", "got", "sent", "send",
    "write", "wrote", "receive", "received", "last", "latest", "recent",
    "new", "old", "today", "yesterday", "please", "mailbox", "inbox",
    "message", "messages"
)

/**
 * Zieht die 2–4 aussagekräftigsten Stichwörter aus einer Nutzerfrage für die
 * Server-Stichwortsuche: nur Wörter ab 3 Zeichen, ohne Stoppwörter;
 * großgeschriebene Wörter (Namen wie "Stefan", "Amazon") kommen zuerst,
 * danach die längsten übrigen Wörter. Liefert eine leere Liste, wenn die
 * Frage keine brauchbaren Stichwörter enthält (z. B. "zeig mir alles von
 * heute") — dann läuft nur der normale Kopfdaten-Index-Weg.
 */
private fun extractAiKeywords(question: String): List<String> {
    val words = Regex("[\\p{L}\\p{N}@._\\-]+").findAll(question)
        .map { it.value.trim('.', '-', '_') }
        .filter { it.length >= 3 }
        .filter { it.lowercase() !in aiStopWords }
        .toList()
        .distinctBy { it.lowercase() }
    if (words.isEmpty()) return emptyList()
    val (caps, rest) = words.partition { it.first().isUpperCase() }
    return (caps + rest.sortedByDescending { it.length }).take(4)
}

/**
 * Bringt einen Treffer des lokalen Volltext-Index (Stufe A) in die
 * AiSearchHit-Form der KI-Suche: MailMessage minimal befüllt (uid, Betreff,
 * Absender, Datum, Konto, FTS-Snippet als Vorschau), der Ordner-Name wird auf
 * MailFolder zurückgemappt (unbekannt → INBOX).
 */
/**
 * Ein Segment der Konto-Leiste: "Alle Konten" (mit Sammel-Symbol) oder ein
 * Postfach (mit Farbpunkt). Gewählt = helle Pille mit kräftiger Schrift.
 */
@Composable
private fun AccountSegment(
    label: String,
    selected: Boolean,
    unread: Int,
    dotColor: Color?,
    allAccounts: Boolean,
    selectedBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val content = if (selected) MaterialTheme.colorScheme.onSurface
    else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) selectedBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        when {
            allAccounts -> Icon(
                Icons.Filled.AllInbox,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = content
            )
            dotColor != null -> Box(
                Modifier
                    .size(8.dp)
                    .background(dotColor, CircleShape)
            )
            else -> Icon(
                Icons.Filled.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = content
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (unread > 0) {
            Spacer(Modifier.width(6.dp))
            UnreadPill(unread)
        }
    }
}

/**
 * Absenderfarbe ungelesener Mails: die gewählte App-Farbe — im Hellmodus
 * leicht abgedunkelt, damit sie auf dem getönten Grund gut lesbar bleibt.
 */
@Composable
private fun unreadSenderColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.surface.luminance() > 0.5f) {
        androidx.compose.ui.graphics.lerp(scheme.primary, Color.Black, 0.12f)
    } else scheme.primary
}

/** Ist die Funktion eingeschaltet? Baut die Ansicht beim Umschalten neu auf. */
@Composable
private fun featureEnabled(feature: Prefs.Feature): Boolean {
    val off by Prefs.featuresOffFlow.collectAsState()
    return feature !in off
}

/** Kleine Zahl-Pille: ungelesene Mails eines Postfachs. */
@Composable
private fun UnreadPill(count: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 6.dp, vertical = 1.dp)
    ) {
        Text(
            if (count > 999) "999+" else "$count",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1
        )
    }
}

/**
 * Kurzname eines Kontos für die Konto-Leiste: der in den Einstellungen
 * vergebene Name; ohne ihn die Domain ("gmail.com"), solange sie unter den
 * Konten eindeutig ist — sonst die volle Adresse.
 */
private fun accountChipLabel(email: String, all: List<Prefs.Account>): String {
    Prefs.accountName(email).takeIf { it.isNotBlank() }?.let { return it }
    val domain = email.substringAfterLast('@', "").trim().lowercase()
    val unique = all.count {
        it.email.substringAfterLast('@', "").trim().lowercase() == domain
    } == 1
    return if (domain.isNotBlank() && unique) domain else email
}

/**
 * Suchzustand auf Datei-Ebene: überlebt die Navigation in die Mail-Ansicht
 * und zurück (der Posteingang verlässt dabei die Composition). exitSearch()
 * setzt alles zurück.
 */
private val searchHoldQuery = androidx.compose.runtime.mutableStateOf("")
private val searchHoldServerResults =
    androidx.compose.runtime.mutableStateOf<List<MailMessage>?>(null)
// Ordner, in dem die Server-Volltextsuche je Konto tatsächlich gesucht hat
// (meist "Alle Nachrichten"/Archiv): IMAP-UIDs gelten nur je Ordner — wird
// ein Archiv-Treffer als Posteingang geöffnet, meldet der Server
// "Nachricht nicht gefunden". Schlüssel = MailMessage.account-Kennung.
private val searchHoldServerFolders =
    androidx.compose.runtime.mutableStateOf<Map<String, MailRepository.MailFolder>>(emptyMap())
private val searchHoldAiAnswer =
    androidx.compose.runtime.mutableStateOf<String?>(null)
private val searchHoldAiHits =
    androidx.compose.runtime.mutableStateOf<List<MailRepository.AiSearchHit>>(emptyList())

/** Wartezeit nach der Installation, bevor die Pro-Hinweiskarte erscheint. */
private const val PRO_AD_DELAY_MS = 10L * 60 * 1000

/** Beantwortet? IMAP-Kennzeichen ODER lokales Antwort-Gedächtnis. */
private fun isAnswered(mail: MailMessage): Boolean =
    mail.answered || Prefs.replyRecord(mail.account, mail.uid) != null

/** Mindestabstand zwischen zwei Erscheinen der Pro-Hinweiskarte. */
private const val PRO_AD_INTERVAL_MS = 7L * 24 * 60 * 60 * 1000

/**
 * Live-Einführungs-Tour (Tester-Feedback): dunkelt den Posteingang ab und
 * hebt die echten Bedienelemente nacheinander per Spotlight hervor.
 * Startet einmalig nach der Einrichtung; erneut über Einstellungen →
 * Daten & Feedback → "Einführung ansehen".
 */
internal object InboxTour {
    var active by androidx.compose.runtime.mutableStateOf(false)
    var step by androidx.compose.runtime.mutableStateOf(0)
    /** Positionen der markierten Ziele (Fensterkoordinaten). */
    val targets =
        androidx.compose.runtime.mutableStateMapOf<String, androidx.compose.ui.geometry.Rect>()

    fun start() {
        step = 0
        active = true
    }

    fun finish() {
        active = false
        Prefs.tourShown = true
    }
}

/** Markiert ein Bedienelement als Tour-Ziel (Position wird mitgeschrieben). */
internal fun Modifier.tourTarget(key: String): Modifier =
    this.onGloballyPositioned {
        InboxTour.targets[key] = it.boundsInRoot()
    }

private fun indexHitToAiHit(h: MailIndex.IndexHit): MailRepository.AiSearchHit {
    val folder = MailRepository.MailFolder.entries.firstOrNull { it.name == h.folder }
        ?: MailRepository.MailFolder.INBOX
    return MailRepository.AiSearchHit(
        MailMessage(
            uid = h.uid,
            subject = h.subject,
            from = h.sender.ifBlank { h.senderAddr },
            fromAddress = h.senderAddr,
            date = h.date,
            seen = true,
            snippet = h.snippet,
            account = h.account
        ),
        folder
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    /** UID + Konto-Adresse: UIDs sind nur je Postfach eindeutig. */
    onOpenMail: (Long, String) -> Unit,
    onCompose: () -> Unit,
    onSettings: () -> Unit,
    onOpenDraft: (Long) -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenAttachments: () -> Unit = {},
    onNewPdf: () -> Unit = {}
) {
    val messages by MailRepository.messages.collectAsState()
    val loading by MailRepository.loading.collectAsState()
    val canLoadMore by MailRepository.canLoadMore.collectAsState()
    val error by MailRepository.error.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val keyboard = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val configured = Prefs.isConfigured

    // BlockMail Pro: Alle KI-Funktionen hängen an diesem Schalter. Er ist
    // genau dann true, wenn ein über Play gekauftes Abo läuft.
    val isPro by com.jakober.klarmail.data.ProAccess.isProFlow.collectAsState()
    var showProUpsell by remember { mutableStateOf(false) }
    if (showProUpsell) {
        ProUpsellDialog(onDismiss = { showProUpsell = false })
    }
    // Monatskontingent: Ist es aufgebraucht, sind die KI-Funktionen bis zum
    // nächsten Monat gesperrt — die Suche arbeitet dann als reine Textsuche.
    val quota by com.jakober.klarmail.data.AiQuota.info.collectAsState()
    LaunchedEffect(Unit) { com.jakober.klarmail.data.AiQuota.ensureLoaded() }
    // In den Einstellungen abgeschaltete Funktionen (Einstellungen → Funktionen)
    val featuresOff by Prefs.featuresOffFlow.collectAsState()
    val aiOn = Prefs.Feature.AI !in featuresOff
    val aiUsable = aiOn && isPro && (quota?.remaining ?: 1) > 0
    var showQuotaOut by remember { mutableStateOf(false) }
    if (showQuotaOut) {
        AiQuotaExhaustedDialog(onDismiss = { showQuotaOut = false })
    }

    // Hinweiskarte auf Pro: nur ohne Abo, höchstens alle 7 Tage, und mit
    // „Nicht mehr anzeigen“ dauerhaft abschaltbar. Sie steht in der Liste,
    // nicht als Dialog davor — Werbung soll nicht im Weg stehen.
    val proAdEnabled by Prefs.proAdFlow.collectAsState()
    var proAdClosed by remember { mutableStateOf(false) }
    val now = System.currentTimeMillis()
    // Nicht gleich nach der Installation: Erst wer die App ein paar Minuten
    // benutzt hat, kann mit dem Angebot überhaupt etwas anfangen.
    val settledIn = now - Prefs.firstStartAt > PRO_AD_DELAY_MS
    val proAdDue = now - Prefs.proAdLastShown > PRO_AD_INTERVAL_MS
    val showProAd = !isPro && proAdEnabled && !proAdClosed && settledIn && proAdDue

    val selected = remember { androidx.compose.runtime.mutableStateListOf<Long>() }
    val selectionMode = selected.isNotEmpty()
    val conversationView by Prefs.conversationViewFlow.collectAsState()
    val unified by MailRepository.unified.collectAsState()
    val starredFolder by MailRepository.starred.collectAsState()
    val inboxLayout by Prefs.inboxLayoutFlow.collectAsState()

    // KI-Menü unten links: Tages-Überblick & Co.
    var aiMenuOpen by remember { mutableStateOf(false) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiResultTitle by remember { mutableStateOf("") }
    var aiResult by remember { mutableStateOf<List<SummaryLine>?>(null) }

    // Fokus-Blöcke: Posteingang nach Wichtigkeit statt nach Zeit gruppieren.
    // Heuristik sofort, per KI-Knopf verfeinerbar (Zuordnungen überschreiben).
    // Fokus-Blöcke wurden auf Nutzerwunsch entfernt — der Zustand bleibt
    // dauerhaft aus, damit alle Render-Pfade der Blöcke stillgelegt sind
    val focusMode = false
    val focusOverrides = remember { androidx.compose.runtime.mutableStateMapOf<String, Int>() }
    var focusAiBusy by remember { mutableStateOf(false) }
    var focusAiDone by remember { mutableStateOf(false) }
    val focusSections = remember(messages, focusMode, focusOverrides.toMap()) {
        if (!focusMode) emptyList() else {
            val known = Prefs.knownRecipients().keys
            val grouped = messages.groupBy { m ->
                focusOverrides["${m.account}:${m.uid}"] ?: focusCategory(m, known)
            }
            (0..3).mapNotNull { i -> grouped[i]?.let { focusLabelRes[i] to it } }
        }
    }

    /** Verfeinert die Fokus-Zuordnung der neuesten Mails per KI. */
    fun refineFocusWithAi() {
        if (focusAiBusy) return
        scope.launch {
            focusAiBusy = true
            try {
                val indexed = messages.take(40)
                val list = indexed.mapIndexed { i, m ->
                    val snip = m.snippet?.takeIf { it.isNotBlank() }?.let { " | ${it.take(80)}" } ?: ""
                    "[${i + 1}] Von: ${m.from} <${m.fromAddress}> | Betreff: ${m.subject}$snip"
                }.joinToString("\n")
                // Einziger KI-Weg: Pro-KI über den BlockMail-Proxy
                val raw = com.jakober.klarmail.ai.ClaudeClient.classifyMails(list)
                var applied = 0
                Regex("\\[(\\d+)\\]\\s*[:=\\-–]?\\s*([A-Da-d])\\b").findAll(raw).forEach { m ->
                    val idx = (m.groupValues[1].toIntOrNull() ?: return@forEach) - 1
                    val cat = when (m.groupValues[2].uppercase()) {
                        "A" -> 0; "B" -> 1; "C" -> 2; else -> 3
                    }
                    indexed.getOrNull(idx)?.let {
                        // Sicherheitsnetz: Geldbezug nie als Werbung einsortieren
                        val fixed = if (cat == 3 &&
                            moneyRegex.containsMatchIn(
                                "${it.subject} ${it.snippet.orEmpty()}"
                            )
                        ) 1 else cat
                        focusOverrides["${it.account}:${it.uid}"] = fixed
                        applied++
                    }
                }
                focusAiDone = applied > 0
                if (applied == 0) {
                    snackbar.showSnackbar(context.getString(R.string.inbox_ai_no_result))
                }
            } catch (e: Exception) {
                snackbar.showSnackbar(context.getString(R.string.inbox_ai_error, e.message))
            } finally {
                focusAiBusy = false
            }
        }
    }

    /** Fasst eine Mail-Auswahl per KI zusammen und zeigt das Ergebnis im Dialog. */
    fun summarizeMails(title: String, mails: List<MailMessage>) {
        if (aiBusy) return
        if (mails.isEmpty()) {
            scope.launch {
                snackbar.showSnackbar(context.getString(R.string.inbox_ai_no_matching_mails))
            }
            return
        }
        scope.launch {
            aiBusy = true
            try {
                // Nummerierte Liste: über die [Nr]-Verweise der KI werden die
                // Ergebnis-Zeilen später antippbar (öffnen die Mail)
                val indexed = mails.take(30)
                val list = indexed.mapIndexed { i, m ->
                    val snip = m.snippet?.takeIf { it.isNotBlank() }?.let { " – $it" } ?: ""
                    "[${i + 1}] Von: ${m.from} | Betreff: ${m.subject}" +
                        (if (m.seen) "" else " (ungelesen)") + snip
                }.joinToString("\n")
                // Einziger KI-Weg: Pro-KI über den BlockMail-Proxy
                val result = com.jakober.klarmail.ai.ClaudeClient.summarizeDay(list)
                aiResultTitle = title
                aiResult = fixSummaryCategories(parseSummary(result, indexed))
            } catch (e: Exception) {
                snackbar.showSnackbar(context.getString(R.string.inbox_ai_error, e.message))
            } finally {
                aiBusy = false
            }
        }
    }

    // Ergebnis-Dialog der KI-Zusammenfassung: Abschnitte nach Wichtigkeit,
    // Zeilen mit Mail-Bezug sind antippbar und öffnen die Mail direkt
    aiResult?.let { resultLines ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { aiResult = null },
            title = { Text(aiResultTitle) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    resultLines.forEach { line ->
                        if (line.isHeader) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                line.text,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(2.dp))
                        } else {
                            val clickMod = if (line.mail != null) {
                                Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        aiResult = null
                                        onOpenMail(line.mail.uid, line.mail.account.ifBlank { Prefs.email })
                                    }
                            } else {
                                Modifier
                            }
                            Row(
                                modifier = clickMod
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "•  ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        line.text,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    line.mail?.let { m ->
                                        Text(
                                            m.from,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (line.mail != null) {
                                    Icon(
                                        Icons.Filled.ChevronRight,
                                        contentDescription = stringResource(R.string.inbox_ai_open_mail),
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.inbox_ai_tap_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { aiResult = null }) {
                    Text(stringResource(R.string.inbox_ok))
                }
            }
        )
    }
    val expandedThreads = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    androidx.activity.compose.BackHandler(enabled = selectionMode) { selected.clear() }
    fun toggleSelect(uid: Long) {
        if (selected.contains(uid)) selected.remove(uid) else selected.add(uid)
    }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val gridState = rememberLazyGridState()
    // Beim erneuten Öffnen der App nach oben scrollen, wenn Ungelesene vorhanden sind
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        if (messages.any { !it.seen }) {
            scope.launch {
                if (Prefs.inboxLayout.startsWith("blocks")) gridState.scrollToItem(0)
                else listState.scrollToItem(0)
            }
        }
    }
    // Auch WÄHREND die App offen ist: Kommt beim Aktualisieren (Wischen,
    // Push) oben eine neue UNGELESENE Mail an, automatisch hochscrollen —
    // sonst bleibt die Liste an alter Position stehen und niemand sieht,
    // dass etwas Neues da ist. Erkannt wird das über den Schlüssel der
    // obersten Mail; die allererste Befüllung scrollt bewusst nicht.
    val topMailKey = messages.firstOrNull()?.let { "${it.account}:${it.uid}" }
    var lastTopMailKey by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(topMailKey) {
        val prev = lastTopMailKey
        lastTopMailKey = topMailKey
        if (prev != null && topMailKey != null && topMailKey != prev &&
            messages.firstOrNull()?.seen == false
        ) {
            if (Prefs.inboxLayout.startsWith("blocks")) gridState.animateScrollToItem(0)
            else listState.animateScrollToItem(0)
        }
    }

    // Such-/KI-Leiste: Tippen filtert live über die geladenen Mails (die
    // frühere Suchmodus-Logik), Enter stellt die Frage der KI.
    // Der Suchzustand lebt in SearchHold (Datei-Ebene) statt in remember:
    // Beim Öffnen einer Mail verlässt der Posteingang die Composition —
    // mit remember wären Suchbegriff und Ergebnisse beim Zurückkommen weg.
    var query by searchHoldQuery
    var serverResults by searchHoldServerResults
    var serverSearchFolders by searchHoldServerFolders
    var showDraftsDialog by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var aiAskBusy by remember { mutableStateOf(false) }
    // Lese-Runde (Agent-Modus Stufe 2): Anzahl der Mails, deren Volltext
    // gerade geladen wird — 0 = keine Lese-Runde aktiv
    var aiReadingCount by remember { mutableStateOf(0) }
    // Sichtbare Phase der KI-Suche: 0 = keine, 1 = Postfach durchsuchen,
    // 2 = KI befragen (Lese-Runde hat ihre eigene Anzeige)
    var aiPhase by remember { mutableStateOf(0) }
    var aiAnswer by searchHoldAiAnswer
    var aiHits by searchHoldAiHits

    // Öffnen aus Suche/KI-Treffern: Die Mail kann außerhalb des geladenen
    // Fensters liegen (Server-Volltextsuche, Index-Treffer) — dann findet
    // die Detailansicht sie nicht über die Liste. Deshalb wird sie als
    // Rückfall-Objekt mitgegeben ("Nachricht nicht gefunden"-Fix).
    fun openFromSearch(
        mail: MailMessage,
        folder: MailRepository.MailFolder = MailRepository.MailFolder.INBOX
    ) {
        // Der ORDNER des Treffers muss mit: Ein Archiv-Treffer, der als
        // Posteingang geoeffnet wird, laeuft beim Server ins Leere
        // ("Nachricht nicht gefunden")
        MailRepository.pendingOpen = folder to mail
        onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email })
    }

    // Mehrere Postfächer: Konto-Leiste unter der Suche, Ungelesen-Zahlen je
    // Konto und Warnung bei anhaltend toter Push-Verbindung
    val currentAccountEmail by Prefs.activeEmailFlow.collectAsState()
    val switchAccounts = remember(currentAccountEmail) { Prefs.pushAccounts() }
    val unreadByAccount by com.jakober.klarmail.service.UnreadBadge.countsFlow.collectAsState()
    val pushStates by com.jakober.klarmail.service.MailSyncService
        .pushStatusByAccount.collectAsState()
    var dismissedPushWarn by remember { mutableStateOf<String?>(null) }

    fun switchToUnified() {
        if (!unified) scope.launch { MailRepository.setUnified(true) }
    }

    fun switchToAccount(acc: Prefs.Account) {
        scope.launch {
            if (acc.email.equals(Prefs.email, ignoreCase = true)) {
                // Nur den Sammel-Modus verlassen
                MailRepository.setUnified(false)
            } else {
                MailRepository.setUnified(false, reload = false)
                MailRepository.switchAccount(acc)
            }
        }
    }

    fun exitSearch() {
        query = ""
        serverResults = null
        serverSearchFolders = emptyMap()
        searching = false
        aiAnswer = null
        aiHits = emptyList()
        // Veralteten Öffnen-Merker aufräumen (uid-Kollisionen vermeiden)
        MailRepository.pendingOpen = null
    }
    androidx.activity.compose.BackHandler(
        enabled = query.isNotEmpty() || aiAnswer != null || serverResults != null
    ) { exitSearch() }

    /**
     * Server-Volltextsuche — derselbe Pfad wie der Chip „Volltext (Server)“
     * in der Suchansicht. Hierher gehoben (unverändert), damit ohne Pro auch
     * Enter in der Suchleiste diese reine Textsuche auslösen kann.
     */
    fun runServerSearch() {
        if (query.isBlank() || searching) return
        keyboard?.hide()
        scope.launch {
            searching = true
            try {
                // Die Suche meldet je Konto den Ordner mit, in dem sie
                // gesucht hat (Archiv oder Posteingang) — der muss beim
                // Öffnen der Treffer mitgegeben werden, sonst passt die UID
                val (usedFolders, found) = MailRepository.search(query)
                serverSearchFolders = usedFolders
                serverResults = found
            } catch (e: Exception) {
                snackbar.showSnackbar(
                    context.getString(
                        R.string.inbox_search_failed,
                        MailRepository.friendlyError(e)
                    )
                )
            } finally {
                searching = false
            }
        }
    }

    /**
     * KI-Anfrage ans Postfach: baut eine nummerierte Metadaten-Liste (kein
     * Mail-Inhalt) und fragt Claude bzw. Gemini Nano. Datengrundlage sind
     * ZWEI parallel laufende Server-Abfragen: (a) der Kopfdaten-Index der
     * letzten Mails und (b) eine Stichwortsuche über den KOMPLETTEN
     * Posteingang (findet auch Jahre alte Mails). Der Mail-Pool beginnt mit den Stichwort-Treffern,
     * dann füllen die neuesten Mails aus Anzeige/Cache/Index auf — so sieht
     * auch das kleine Nano-Modell vor allem relevante Mails. Schlägt alles
     * fehl (offline), bleiben die geladenen und gecachten Mails als
     * Rückfallebene. Die Antwort beginnt mit der Marker-Zeile "TREFFER: …",
     * deren Nummern die Treffer-Mails benennen.
     */
    fun askAi(question: String) {
        if (aiAskBusy || question.isBlank()) return
        keyboard?.hide()
        scope.launch {
            aiAskBusy = true
            aiPhase = 1
            try {
                // Einziger KI-Weg: Pro-KI über den BlockMail-Proxy —
                // die früheren Nano-Limits (60/4) entfallen
                val limit = 500
                // Kopfzeilen sind billig — aber nur, solange der lokale Index
                // noch leer ist: Sobald er gut gefüllt ist, reichen weniger
                // frische Server-Kopfzeilen, das spart viel IMAP-Wartezeit
                val idxCount = runCatching { MailIndex.stats().mailCount }
                    .getOrDefault(0)
                val headerLimit = if (idxCount >= 300) 200 else 800
                val keywords = extractAiKeywords(question)
                // Stufe B: ZUERST der lokale Volltext-Index — schnell, lokal,
                // durchsucht komplette Mail-Texte (besser als die IMAP-
                // From/Subject-Suche).
                // Der Index kann leer oder deaktiviert sein — dann kommt
                // einfach nichts zurück; die IMAP-Wege unten laufen IMMER
                // zusätzlich als Ergänzung/Fallback.
                val indexHits = if (keywords.isEmpty()) emptyList() else {
                    runCatching { MailIndex.search(keywords, limit = 200) }
                        .getOrDefault(emptyList())
                }
                // Beide Server-Abfragen parallel (je eigene IMAP-Verbindung);
                // harte Zeitgrenze: Nach 90 s geht es mit dem weiter, was
                // Index/Cache hergeben, statt endlos zu warten
                val (fromServer, keywordHits) = withTimeoutOrNull(90_000) {
                    coroutineScope {
                        val idx = async {
                            runCatching { MailRepository.headerIndex(headerLimit) }
                                .getOrDefault(emptyList())
                        }
                        val kw = async {
                            if (keywords.isEmpty()) emptyList()
                            else runCatching { MailRepository.searchHeadersFor(keywords) }
                                .getOrDefault(emptyList())
                        }
                        idx.await() to kw.await()
                    }
                } ?: (emptyList<MailMessage>() to
                    emptyList<MailRepository.AiSearchHit>())
                // Vorschau-Texte der bereits geladenen/gecachten Mails den
                // Posteingangs-Treffern mitgeben (Kopfdaten haben keine)
                val fillMails = messages + MailRepository.cachedInboxMails() + fromServer
                val snippets = fillMails
                    .filter { it.snippet?.isNotBlank() == true }
                    .associate { "${it.account}:${it.uid}" to it.snippet }
                // Pool-Reihenfolge (Stufe B): (1) Index-Treffer, (2) IMAP-
                // Stichwort-Treffer (nach Datum absteigend), (3) Anzeige/
                // Cache/Kopfdaten-Index als Auffüller. Dedupliziert über
                // Ordner:Konto:UID — das Konto wird normalisiert, weil der
                // Index immer die E-Mail-Adresse (kleingeschrieben) trägt,
                // geladene Mails aber "" für das aktive Konto.
                val seenKeys = HashSet<String>()
                val pool = mutableListOf<MailRepository.AiSearchHit>()
                fun addHit(h: MailRepository.AiSearchHit) {
                    val acc = h.mail.account.ifBlank { Prefs.email }.trim().lowercase()
                    if (seenKeys.add("${h.folder.name}:$acc:${h.mail.uid}")) pool += h
                }
                indexHits.forEach { addHit(indexHitToAiHit(it)) }
                keywordHits
                    .sortedByDescending { it.mail.date }
                    .forEach { h ->
                        val snip =
                            if (h.folder == MailRepository.MailFolder.INBOX) {
                                snippets["${h.mail.account}:${h.mail.uid}"]
                            } else null
                        addHit(
                            if (snip != null) {
                                h.copy(mail = h.mail.copy(snippet = snip))
                            } else h
                        )
                    }
                fillMails
                    .sortedByDescending { it.date }
                    .forEach {
                        addHit(
                            MailRepository.AiSearchHit(it, MailRepository.MailFolder.INBOX)
                        )
                    }
                val indexed = pool.take(limit)
                if (indexed.isEmpty()) {
                    snackbar.showSnackbar(
                        context.getString(R.string.inbox_ai_no_matching_mails)
                    )
                    return@launch
                }
                val df = SimpleDateFormat("dd.MM. HH:mm", Locale.GERMAN)
                val list = indexed.mapIndexed { i, h ->
                    val m = h.mail
                    // Kopfdaten vom Server haben keine Vorschau — dann ohne
                    val snip = m.snippet?.takeIf { it.isNotBlank() }
                        ?.let { " | ${it.take(80)}" } ?: ""
                    "[${i + 1}] ${df.format(Date(m.date))} | ${m.from} | " +
                        "${m.fromAddress} | ${m.subject}$snip"
                }.joinToString("\n")
                aiPhase = 2
                val raw = com.jakober.klarmail.ai.ClaudeClient.askMailbox(question, list)
                var answerRaw = raw
                // Volltexte einer Auswahl laden: lokaler Index zuerst (kennt
                // sonst IMAP mit Zeitgrenze
                suspend fun buildContents(
                    toRead: List<Pair<Int, MailRepository.AiSearchHit>>
                ): String {
                    val unavailable = if (Locale.getDefault().language == "de") {
                        "[Inhalt nicht verfügbar]"
                    } else "[Content not available]"
                    val parts = mutableListOf<String>()
                    for ((n, h) in toRead) {
                        val fromIndex = runCatching {
                            MailIndex.bodyOf(
                                h.mail.account.ifBlank { Prefs.email },
                                h.folder.name,
                                h.mail.uid
                            )
                        }.getOrNull()?.takeIf { it.isNotBlank() }
                        val text = when {
                            fromIndex != null -> fromIndex.take(3000)
                            h.folder != MailRepository.MailFolder.INBOX -> unavailable
                            else -> runCatching {
                                // Zeitgrenze je Mail: eine zähe Mail darf
                                // nicht die ganze Antwort blockieren
                                withTimeoutOrNull(12_000) {
                                    MailRepository.loadVisibleText(
                                        h.mail.uid,
                                        h.mail.account,
                                        MailRepository.MailFolder.INBOX
                                    )
                                }
                            }.getOrNull()?.take(3000) ?: unavailable
                        }
                        parts += "=== MAIL [$n] ===\n$text"
                    }
                    return parts.joinToString("\n\n")
                }
                // Agent-Modus Stufe 2: Beginnt die Antwort mit der
                // Marker-Zeile "LESEN: …", fordert die KI die Volltexte
                // bestimmter Mails an. Maximal EINE Lese-Runde.
                val firstLine = raw.lineSequence()
                    .firstOrNull { it.isNotBlank() }?.trim().orEmpty()
                if (firstLine.uppercase().startsWith("LESEN:")) {
                    // Deckel: höchstens 15 Volltexte — überzählige
                    // Nummern werden ignoriert
                    val toRead = Regex("\\d+")
                        .findAll(firstLine.substringAfter(":"))
                        .mapNotNull { it.value.toIntOrNull() }
                        .distinct()
                        .mapNotNull { n -> indexed.getOrNull(n - 1)?.let { n to it } }
                        .take(15)
                        .toList()
                    if (toRead.isNotEmpty()) {
                        aiReadingCount = toRead.size
                        val contents = buildContents(toRead)
                        aiReadingCount = 0
                        aiPhase = 2
                        answerRaw = com.jakober.klarmail.ai.ClaudeClient.answerWithContents(
                            question, list, contents
                        )
                    }
                }
                // Marker-Zeile "TREFFER: 3,7,12" bzw. "TREFFER: -" auswerten.
                // Defensiv: erneute "LESEN:"-Zeilen fliegen raus.
                fun applyAnswer(answer: String) {
                    val lines = answer.lines().filterNot {
                        it.trim().uppercase().startsWith("LESEN:")
                    }
                    val hitIdx = lines.indexOfFirst {
                        it.trim().uppercase().startsWith("TREFFER:")
                    }
                    val nums = if (hitIdx >= 0) {
                        Regex("\\d+").findAll(lines[hitIdx].substringAfter(":"))
                            .mapNotNull { it.value.toIntOrNull() }.toList()
                    } else emptyList()
                    aiHits = nums.mapNotNull { indexed.getOrNull(it - 1) }
                        .distinctBy { "${it.folder.name}:${it.mail.account}:${it.mail.uid}" }
                    aiAnswer = lines.filterIndexed { i, _ -> i != hitIdx }
                        .joinToString("\n").trim()
                        .ifBlank { context.getString(R.string.inbox_ai_ask_no_hits) }
                }
                applyAnswer(answerRaw)
                // Nachbrenner: Behauptet die KI im Antworttext, sie müsste
                // erst die Mail-Inhalte lesen (statt die LESEN:-Zeile zu
                // nutzen), lesen wir die Treffer-Mails selbst und fragen
                // einmal automatisch mit Volltexten nach — nur, wenn noch
                // keine Lese-Runde gelaufen ist
                val claimsNeedContents = Regex(
                    "volltext|m.sste ich|kann ich nicht|nicht sichtbar|" +
                        "nicht ersichtlich|nicht erkennbar|kopfdaten|" +
                        "betreffzeile|keine konkreten|enthalten keine|" +
                        "nennen[^.]{0,30}keine|zeigen nur|geht nicht hervor|" +
                        "full text|would need|cannot|not visible|not shown|" +
                        "header data|subject line|no specific|only show|" +
                        "not contain|only indicate",
                    RegexOption.IGNORE_CASE
                ).containsMatchIn(aiAnswer.orEmpty())
                // Kandidaten für die Lese-Runde: zuerst die TREFFER der KI;
                // hat sie keine genannt (TREFFER: -), wählen wir selbst die
                // Stichwort-Treffer aus dem Pool (Absender/Adresse/Betreff,
                // neueste zuerst) — z. B. alle Amazon-Mails bei einer
                // Amazon-Frage
                val readCandidates = aiHits.ifEmpty {
                    if (keywords.isEmpty()) emptyList() else indexed
                        .filter { h ->
                            keywords.any { k ->
                                h.mail.from.contains(k, ignoreCase = true) ||
                                    h.mail.fromAddress.contains(k, ignoreCase = true) ||
                                    h.mail.subject.contains(k, ignoreCase = true)
                            }
                        }
                        .sortedByDescending { it.mail.date }
                }
                if (answerRaw === raw && claimsNeedContents && readCandidates.isNotEmpty()) {
                    val toRead = readCandidates.take(15).mapNotNull { h ->
                        val n = indexed.indexOf(h) + 1
                        if (n > 0) n to h else null
                    }
                    if (toRead.isNotEmpty()) {
                        aiReadingCount = toRead.size
                        val contents = buildContents(toRead)
                        aiReadingCount = 0
                        aiPhase = 2
                        applyAnswer(
                            com.jakober.klarmail.ai.ClaudeClient.answerWithContents(
                                question, list, contents
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                snackbar.showSnackbar(context.getString(R.string.inbox_ai_error, e.message))
            } finally {
                aiAskBusy = false
                aiReadingCount = 0
                aiPhase = 0
            }
        }
    }

    // Entwürfe: Liste der automatisch gespeicherten Entwürfe mit Fortsetzen/Löschen
    if (showDraftsDialog) {
        val draftList by Prefs.draftsFlow.collectAsState()
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDraftsDialog = false },
            title = { Text(stringResource(R.string.inbox_drafts_title)) },
            text = {
                if (draftList.isEmpty()) {
                    Text(
                        stringResource(R.string.inbox_drafts_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(
                            androidx.compose.foundation.rememberScrollState()
                        )
                    ) {
                        Text(
                            stringResource(R.string.inbox_drafts_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        draftList.forEach { d ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showDraftsDialog = false
                                        onOpenDraft(d.id)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        d.subject.ifBlank {
                                            stringResource(R.string.inbox_drafts_no_subject)
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        listOfNotNull(
                                            d.to.ifBlank { null }?.let {
                                                stringResource(R.string.inbox_drafts_to, it)
                                            },
                                            java.text.SimpleDateFormat(
                                                "d. MMM, HH:mm", java.util.Locale.GERMAN
                                            ).format(java.util.Date(d.savedAt))
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { Prefs.removeDraft(d.id) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = stringResource(R.string.inbox_drafts_delete),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showDraftsDialog = false }) {
                    Text(stringResource(R.string.inbox_close))
                }
            }
        )
    }

    LaunchedEffect(Unit) {
        if (Prefs.isConfigured) MailRepository.refresh()
    }
    LaunchedEffect(error) {
        error?.let {
            snackbar.showSnackbar(it)
            MailRepository.clearError()
        }
    }

    // Box um den Scaffold: Die Tour-Abdunklung muss auch die Kopfzeile
    // überdecken können
    Box(Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            if (selectionMode) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { selected.clear() }) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = stringResource(R.string.inbox_selection_close)
                            )
                        }
                    },
                    title = {
                        Text(
                            stringResource(R.string.inbox_selected_count, selected.size),
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    actions = {
                        IconButton(onClick = {
                            val uids = selected.toList()
                            scope.launch { MailRepository.setSeenBatch(uids, true) }
                            selected.clear()
                        }) {
                            Icon(
                                Icons.Filled.Drafts,
                                contentDescription = stringResource(R.string.inbox_mark_read)
                            )
                        }
                        IconButton(onClick = {
                            val uids = selected.toList()
                            scope.launch { MailRepository.deleteBatch(uids) }
                            selected.clear()
                        }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.inbox_delete)
                            )
                        }
                    }
                )
            } else {
                CenterAlignedTopAppBar(
                    title = {
                        val currentFolder by MailRepository.currentFolder.collectAsState()
                        val customFolder by MailRepository.customFolder.collectAsState()
                        var folderMenuOpen by remember { mutableStateOf(false) }
                        // Tour-Schritt "Anhänge": Ordner-Menü automatisch
                        // öffnen, damit der Eintrag sichtbar ist
                        LaunchedEffect(InboxTour.active, InboxTour.step) {
                            if (InboxTour.active) folderMenuOpen = InboxTour.step == 2
                        }
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .tourTarget("folderMenu")
                                    .clickable(enabled = configured) {
                                        folderMenuOpen = true
                                    }
                            ) {
                                // Lokaler Wert: Bei einer per "by" gehaltenen
                                // Variablen kann Kotlin nicht smart-casten
                                val customName = customFolder?.substringAfterLast('/')
                                // Bei mehreren Postfächern steht unter dem Ordner,
                                // in welchem Konto man sich gerade befindet — sonst
                                // sieht "Posteingang" in jedem Konto gleich aus.
                                val activeEmail by Prefs.activeEmailFlow.collectAsState()
                                val titleAccount = remember(activeEmail, unified, starredFolder) {
                                    if (unified || starredFolder || Prefs.pushAccounts().size < 2) {
                                        null
                                    } else activeEmail.ifBlank { null }
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Text(
                                        when {
                                            starredFolder -> stringResource(R.string.inbox_starred)
                                            unified -> stringResource(R.string.inbox_all_accounts)
                                            customName != null -> customName
                                            else -> currentFolder.label
                                        },
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (titleAccount != null) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Prefs.accountColor(titleAccount)?.let { c ->
                                                Box(
                                                    Modifier
                                                        .size(8.dp)
                                                        .background(Color(c), CircleShape)
                                                )
                                                Spacer(Modifier.width(5.dp))
                                            }
                                            Text(
                                                Prefs.accountLabel(titleAccount),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (configured) {
                                    Icon(
                                        Icons.Filled.ArrowDropDown,
                                        contentDescription = stringResource(R.string.inbox_folder_switch)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = folderMenuOpen,
                                onDismissRequest = { folderMenuOpen = false },
                                shape = RoundedCornerShape(20.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                offset = androidx.compose.ui.unit.DpOffset(0.dp, 8.dp),
                                modifier = Modifier.widthIn(min = 220.dp),
                                properties = androidx.compose.ui.window.PopupProperties(
                                    focusable = !InboxTour.active
                                )
                            ) {
                                // Vom Nutzer ausgeblendete Ordner dieses Kontos weglassen
                                val hiddenVersion by Prefs.hiddenFoldersFlow.collectAsState()
                                val hiddenFolders = remember(hiddenVersion, folderMenuOpen) {
                                    Prefs.hiddenFolders(Prefs.email)
                                }
                                MailRepository.MailFolder.entries
                                    .filter { it.name !in hiddenFolders }
                                    .forEach { f ->
                                        val active = !unified && !starredFolder &&
                                            customFolder == null && f == currentFolder
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    f.label,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = if (active) FontWeight.SemiBold
                                                    else FontWeight.Normal
                                                )
                                            },
                                            leadingIcon = { Icon(folderIcon(f), null) },
                                            trailingIcon = if (active) {
                                                { Icon(Icons.Filled.Check, null) }
                                            } else null,
                                            colors = if (active) {
                                                androidx.compose.material3.MenuDefaults.itemColors(
                                                    textColor = MaterialTheme.colorScheme.primary,
                                                    leadingIconColor = MaterialTheme.colorScheme.primary,
                                                    trailingIconColor = MaterialTheme.colorScheme.primary
                                                )
                                            } else {
                                                androidx.compose.material3.MenuDefaults.itemColors()
                                            },
                                            onClick = {
                                                folderMenuOpen = false
                                                scope.launch {
                                                    if (MailRepository.unified.value) {
                                                        if (f == MailRepository.MailFolder.INBOX) {
                                                            MailRepository.setUnified(false)
                                                        } else {
                                                            MailRepository.setUnified(false, reload = false)
                                                            MailRepository.switchFolder(f)
                                                        }
                                                    } else {
                                                        MailRepository.switchFolder(f)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                // Virtueller Ordner: alle mit Stern markierten
                                // Mails, kontoübergreifend
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(R.string.inbox_starred),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (starredFolder) FontWeight.SemiBold
                                            else FontWeight.Normal
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.Filled.Star, null) },
                                    trailingIcon = if (starredFolder) {
                                        { Icon(Icons.Filled.Check, null) }
                                    } else null,
                                    colors = if (starredFolder) {
                                        androidx.compose.material3.MenuDefaults.itemColors(
                                            textColor = MaterialTheme.colorScheme.primary,
                                            leadingIconColor = MaterialTheme.colorScheme.primary,
                                            trailingIconColor = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        androidx.compose.material3.MenuDefaults.itemColors()
                                    },
                                    onClick = {
                                        folderMenuOpen = false
                                        scope.launch {
                                            if (MailRepository.unified.value) {
                                                MailRepository.setUnified(false, reload = false)
                                            }
                                            MailRepository.switchStarred()
                                        }
                                    }
                                )
                                // Zusätzlich eingeblendete Server-Ordner
                                // (Einstellungen → Konten → Sichtbare Ordner)
                                val extraFolders = remember(hiddenVersion, folderMenuOpen) {
                                    Prefs.extraFolders(Prefs.email).sortedBy { it.lowercase() }
                                }
                                extraFolders.forEach { path ->
                                    val active = !unified && customFolder == path
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                path.substringAfterLast('/'),
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = if (active) FontWeight.SemiBold
                                                else FontWeight.Normal
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.FolderOpen, null) },
                                        trailingIcon = if (active) {
                                            { Icon(Icons.Filled.Check, null) }
                                        } else null,
                                        colors = if (active) {
                                            androidx.compose.material3.MenuDefaults.itemColors(
                                                textColor = MaterialTheme.colorScheme.primary,
                                                leadingIconColor = MaterialTheme.colorScheme.primary,
                                                trailingIconColor = MaterialTheme.colorScheme.primary
                                            )
                                        } else {
                                            androidx.compose.material3.MenuDefaults.itemColors()
                                        },
                                        onClick = {
                                            folderMenuOpen = false
                                            scope.launch {
                                                if (MailRepository.unified.value) {
                                                    MailRepository.setUnified(false, reload = false)
                                                }
                                                MailRepository.switchCustomFolder(path)
                                            }
                                        }
                                    )
                                }
                                // Lokale Entwürfe (automatisch beim Verlassen des
                                // Verfassen-Fensters gespeichert)
                                val draftList by Prefs.draftsFlow.collectAsState()
                                if (draftList.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.inbox_drafts_count, draftList.size),
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.Drafts, null) },
                                        onClick = {
                                            folderMenuOpen = false
                                            showDraftsDialog = true
                                        }
                                    )
                                }
                                if (Prefs.Feature.ATTACHMENTS !in featuresOff) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.inbox_attachments),
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.AttachFile, null) },
                                        onClick = {
                                            folderMenuOpen = false
                                            onOpenAttachments()
                                        }
                                    )
                                }
                                if (Prefs.Feature.STATS !in featuresOff) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.inbox_stats),
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.BarChart, null) },
                                        onClick = {
                                            folderMenuOpen = false
                                            onOpenStats()
                                        }
                                    )
                                }
                                // Konten-Wechsler (nur bei mehreren gespeicherten Konten)
                                val accounts = remember(folderMenuOpen) {
                                    if (folderMenuOpen) {
                                        Prefs.snapshotActiveAccount()
                                        Prefs.accounts()
                                    } else emptyList()
                                }
                                if (accounts.size > 1) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                    )
                                    // Sammel-Posteingang: alle Konten in einer Liste
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.inbox_all_accounts),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (unified) FontWeight.SemiBold
                                                else FontWeight.Normal
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.AllInbox, null) },
                                        trailingIcon = if (unified) {
                                            { Icon(Icons.Filled.Check, null) }
                                        } else null,
                                        colors = if (unified) {
                                            androidx.compose.material3.MenuDefaults.itemColors(
                                                textColor = MaterialTheme.colorScheme.primary,
                                                leadingIconColor = MaterialTheme.colorScheme.primary,
                                                trailingIconColor = MaterialTheme.colorScheme.primary
                                            )
                                        } else {
                                            androidx.compose.material3.MenuDefaults.itemColors()
                                        },
                                        onClick = {
                                            folderMenuOpen = false
                                            switchToUnified()
                                        }
                                    )
                                    accounts.forEach { acc ->
                                        val active = !unified &&
                                            acc.email.equals(Prefs.email, ignoreCase = true)
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        Prefs.accountLabel(acc.email),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        fontWeight = if (active) FontWeight.SemiBold
                                                        else FontWeight.Normal,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    // Ungelesene Mails dieses Postfachs
                                                    val n = unreadByAccount[
                                                        acc.email.trim().lowercase()
                                                    ] ?: 0
                                                    if (n > 0) {
                                                        Spacer(Modifier.width(8.dp))
                                                        UnreadPill(n)
                                                    }
                                                }
                                            },
                                            leadingIcon = {
                                                val accColor = Prefs.accountColor(acc.email)
                                                if (accColor != null) {
                                                    Box(
                                                        Modifier
                                                            .size(18.dp)
                                                            .background(Color(accColor), CircleShape)
                                                    )
                                                } else {
                                                    Icon(Icons.Filled.AccountCircle, null)
                                                }
                                            },
                                            trailingIcon = if (active) {
                                                { Icon(Icons.Filled.Check, null) }
                                            } else null,
                                            colors = if (active) {
                                                androidx.compose.material3.MenuDefaults.itemColors(
                                                    textColor = MaterialTheme.colorScheme.primary,
                                                    leadingIconColor = MaterialTheme.colorScheme.primary,
                                                    trailingIconColor = MaterialTheme.colorScheme.primary
                                                )
                                            } else {
                                                androidx.compose.material3.MenuDefaults.itemColors()
                                            },
                                            onClick = {
                                                folderMenuOpen = false
                                                if (!active) switchToAccount(acc)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        if (configured) {
                            Row(Modifier.tourTarget("headerLeft")) {
                                // Hell/Dunkel direkt umschalten — exakt derselbe
                                // Mechanismus wie früher der Eintrag im ⋮-Menü
                                val darkModeSetting by Prefs.darkModeFlow.collectAsState()
                                val systemDark =
                                    androidx.compose.foundation.isSystemInDarkTheme()
                                val isDarkNow = when (darkModeSetting) {
                                    "dark" -> true
                                    "light" -> false
                                    else -> systemDark
                                }
                                IconButton(onClick = {
                                    Prefs.darkMode = if (isDarkNow) "light" else "dark"
                                }) {
                                    Icon(
                                        if (isDarkNow) Icons.Filled.LightMode
                                        else Icons.Filled.DarkMode,
                                        contentDescription = if (isDarkNow) {
                                            stringResource(R.string.inbox_theme_light)
                                        } else {
                                            stringResource(R.string.inbox_theme_dark)
                                        }
                                    )
                                }
                                // Farbwechsler: Symbol zeigt die AKTUELLE
                                // Schemafarbe; Klick rotiert durch die Schemata
                                // aus Theme.kt ("custom" wird übersprungen und
                                // führt zurück zum ersten Listen-Schema)
                                val schemeId by Prefs.colorSchemeFlow.collectAsState()
                                val customColor by Prefs.customColorFlow.collectAsState()
                                val accent = if (schemeId == "custom") {
                                    Color(customColor)
                                } else {
                                    (colorSchemes.find { it.id == schemeId }
                                        ?: colorSchemes.first()).preview
                                }
                                IconButton(onClick = {
                                    val ids = colorSchemes.map { it.id }
                                    // indexOf: bei "custom" (oder unbekannt) -1
                                    // → (−1+1) % n = 0 = erstes Listen-Schema
                                    val idx = ids.indexOf(schemeId)
                                    Prefs.colorScheme = ids[(idx + 1) % ids.size]
                                }) {
                                    Icon(
                                        Icons.Filled.Palette,
                                        contentDescription = stringResource(
                                            R.string.inbox_color_scheme_next
                                        ),
                                        tint = accent
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        // Beide Aktionen (Ansicht-Wechsler + Menü) in einem
                        // Row, damit das Tour-Spotlight sie GEMEINSAM umrahmt
                        Row(Modifier.tourTarget("headerRight")) {
                        // Schnellwechsler für die Ansicht: Das Icon zeigt die
                        // NÄCHSTE Ansicht im Kreis Liste → 2er-Kacheln → 3er-Kacheln
                        val nextLayout = when (inboxLayout) {
                            "list" -> "blocks"
                            "blocks" -> "blocks3"
                            else -> "list"
                        }
                        IconButton(onClick = { Prefs.inboxLayout = nextLayout }) {
                            Icon(
                                when (nextLayout) {
                                    "blocks" -> Icons.Filled.GridView
                                    "blocks3" -> Icons.Filled.ViewModule
                                    else -> Icons.AutoMirrored.Filled.ViewList
                                },
                                contentDescription = stringResource(R.string.inbox_view_quick_switch)
                            )
                        }
                        // Dreipunkt-Menü hält die Leiste schlank: Design,
                        // Ansicht und Einstellungen wandern hier hinein
                        var overflowOpen by remember { mutableStateOf(false) }
                        // Tour-Schritt "Ansicht & Menü": Menü automatisch
                        // öffnen, damit man den Inhalt sieht; beim nächsten
                        // Schritt (oder Tour-Ende) wieder schließen
                        LaunchedEffect(InboxTour.active, InboxTour.step) {
                            overflowOpen = InboxTour.active && InboxTour.step == 1
                        }
                        Box {
                            IconButton(onClick = { overflowOpen = true }) {
                                Icon(
                                    Icons.Filled.MoreVert,
                                    contentDescription = stringResource(R.string.inbox_more)
                                )
                            }
                            DropdownMenu(
                                expanded = overflowOpen,
                                onDismissRequest = { overflowOpen = false },
                                shape = RoundedCornerShape(20.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                // Während der Tour nicht fokussierbar: Tipps
                                // daneben erreichen dann das Tour-Overlay
                                // (weiter) statt nur das Menü zu schließen
                                properties = androidx.compose.ui.window.PopupProperties(
                                    focusable = !InboxTour.active
                                )
                            ) {
                                if (configured) {
                                    // Hell/Dunkel auch als Menü-Eintrag —
                                    // zusätzlich zum Icon links in der Kopfzeile
                                    val menuDarkSetting by Prefs.darkModeFlow.collectAsState()
                                    val menuSystemDark =
                                        androidx.compose.foundation.isSystemInDarkTheme()
                                    val menuIsDark = when (menuDarkSetting) {
                                        "dark" -> true
                                        "light" -> false
                                        else -> menuSystemDark
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (menuIsDark) {
                                                    stringResource(R.string.inbox_theme_light)
                                                } else {
                                                    stringResource(R.string.inbox_theme_dark)
                                                }
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                if (menuIsDark) Icons.Filled.LightMode
                                                else Icons.Filled.DarkMode,
                                                null
                                            )
                                        },
                                        onClick = {
                                            overflowOpen = false
                                            Prefs.darkMode =
                                                if (menuIsDark) "light" else "dark"
                                        }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(
                                            horizontal = 16.dp, vertical = 4.dp
                                        )
                                    )
                                    // Ansicht wählen (aktuelle mit Haken)
                                    listOf(
                                        Triple(
                                            "list",
                                            stringResource(R.string.inbox_layout_list),
                                            Icons.AutoMirrored.Filled.ViewList
                                        ),
                                        Triple(
                                            "blocks",
                                            stringResource(R.string.inbox_layout_blocks),
                                            Icons.Filled.GridView
                                        ),
                                        Triple(
                                            "blocks3",
                                            stringResource(R.string.inbox_layout_blocks3),
                                            Icons.Filled.ViewModule
                                        )
                                    ).forEach { (value, label, icon) ->
                                        val active = inboxLayout == value
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    label,
                                                    fontWeight = if (active) FontWeight.SemiBold
                                                    else FontWeight.Normal
                                                )
                                            },
                                            leadingIcon = { Icon(icon, null) },
                                            trailingIcon = if (active) {
                                                { Icon(Icons.Filled.Check, null) }
                                            } else null,
                                            colors = if (active) {
                                                androidx.compose.material3.MenuDefaults.itemColors(
                                                    textColor = MaterialTheme.colorScheme.primary,
                                                    leadingIconColor = MaterialTheme.colorScheme.primary,
                                                    trailingIconColor = MaterialTheme.colorScheme.primary
                                                )
                                            } else {
                                                androidx.compose.material3.MenuDefaults.itemColors()
                                            },
                                            onClick = {
                                                overflowOpen = false
                                                Prefs.inboxLayout = value
                                            }
                                        )
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.padding(
                                            horizontal = 16.dp, vertical = 4.dp
                                        )
                                    )
                                    // Schlichtes Design direkt an-/abwählbar
                                    // (Haken = aktiv), wie in den Einstellungen
                                    val menuPlain by Prefs.plainDesignFlow.collectAsState()
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.settings_plain_design),
                                                fontWeight = if (menuPlain) FontWeight.SemiBold
                                                else FontWeight.Normal
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Filled.Tonality, null) },
                                        trailingIcon = if (menuPlain) {
                                            { Icon(Icons.Filled.Check, null) }
                                        } else null,
                                        colors = if (menuPlain) {
                                            androidx.compose.material3.MenuDefaults.itemColors(
                                                textColor = MaterialTheme.colorScheme.primary,
                                                leadingIconColor = MaterialTheme.colorScheme.primary,
                                                trailingIconColor = MaterialTheme.colorScheme.primary
                                            )
                                        } else {
                                            androidx.compose.material3.MenuDefaults.itemColors()
                                        },
                                        onClick = {
                                            overflowOpen = false
                                            Prefs.plainDesign = !menuPlain
                                        }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(
                                            horizontal = 16.dp, vertical = 4.dp
                                        )
                                    )
                                    // Schriftgröße: − / Prozent / + in
                                    // 10er-Schritten (80–120 %); das Menü
                                    // bleibt offen, damit man mehrfach
                                    // tippen und die Wirkung sehen kann
                                    val fontScale by Prefs.fontScaleFlow.collectAsState()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                Prefs.fontScalePercent = fontScale - 10
                                            },
                                            enabled = fontScale > 80
                                        ) {
                                            Icon(
                                                Icons.Filled.Remove,
                                                contentDescription = stringResource(
                                                    R.string.inbox_font_smaller
                                                )
                                            )
                                        }
                                        Text(
                                            "$fontScale %",
                                            modifier = Modifier.weight(1f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (fontScale != 100) {
                                                FontWeight.SemiBold
                                            } else FontWeight.Normal
                                        )
                                        IconButton(
                                            onClick = {
                                                Prefs.fontScalePercent = fontScale + 10
                                            },
                                            enabled = fontScale < 120
                                        ) {
                                            Icon(
                                                Icons.Filled.Add,
                                                contentDescription = stringResource(
                                                    R.string.inbox_font_larger
                                                )
                                            )
                                        }
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.padding(
                                            horizontal = 16.dp, vertical = 4.dp
                                        )
                                    )
                                }
                                if (Prefs.Feature.PDF !in featuresOff) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.inbox_new_pdf)) },
                                        leadingIcon = { Icon(Icons.Filled.NoteAdd, null) },
                                        onClick = {
                                            overflowOpen = false
                                            onNewPdf()
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.inbox_settings)) },
                                    leadingIcon = { Icon(Icons.Filled.Settings, null) },
                                    onClick = {
                                        overflowOpen = false
                                        onSettings()
                                    }
                                )
                            }
                        }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (configured && !selectionMode && query.isBlank() &&
                aiAnswer == null && serverResults == null
            ) {
                FloatingActionButton(
                    onClick = onCompose,
                    modifier = Modifier.tourTarget("fab"),
                    // Kräftige Grundfarbe des Schemas — auch im Dunkelmodus
                    // nicht aufgehellt, Symbol in Weiß
                    containerColor = LocalAccent.current,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.inbox_compose))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (!configured) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.MailOutline, contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.inbox_welcome_title),
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.inbox_welcome_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(24.dp))
                Button(onClick = onSettings) { Text(stringResource(R.string.inbox_welcome_connect)) }
            }
            return@Scaffold
        }

        // Löschen mit Rückgängig: Mail sofort ausblenden, Snackbar zeigen;
        // erst nach deren Ablauf wirklich am Server löschen
        val deleteWithUndo: (MailMessage) -> Unit = { mail ->
            scope.launch {
                // Rückgängig-Frist abgeschaltet: sofort am Server löschen
                if (!Prefs.featureOn(Prefs.Feature.UNDO)) {
                    MailRepository.deleteMail(mail.uid, mail.account)
                    return@launch
                }
                MailRepository.hideLocally(mail.uid, mail.account)
                val result = snackbar.showSnackbar(
                    message = context.getString(R.string.inbox_snackbar_deleted),
                    actionLabel = context.getString(R.string.inbox_undo),
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    MailRepository.restoreLocally(mail)
                } else {
                    MailRepository.deleteMail(mail.uid, mail.account)
                }
            }
        }

        // Archivieren mit Rückgängig: gleiches Muster wie beim Löschen
        val archiveWithUndo: (MailMessage) -> Unit = { mail ->
            scope.launch {
                if (!Prefs.featureOn(Prefs.Feature.UNDO)) {
                    MailRepository.moveMail(
                        mail.uid, MailRepository.MailFolder.ARCHIVE, mail.account
                    )
                    return@launch
                }
                MailRepository.hideLocally(mail.uid, mail.account)
                val result = snackbar.showSnackbar(
                    message = context.getString(R.string.inbox_snackbar_archived),
                    actionLabel = context.getString(R.string.inbox_undo),
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    MailRepository.restoreLocally(mail)
                } else {
                    MailRepository.moveMail(
                        mail.uid, MailRepository.MailFolder.ARCHIVE, mail.account
                    )
                }
            }
        }

        // Erinnern per Wisch: bis morgen 8 Uhr zurückstellen, mit Rückgängig
        val snoozeWithUndo: (MailMessage) -> Unit = { mail ->
            scope.launch {
                val until = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, 8)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                Prefs.addSnooze(
                    Prefs.Snooze(
                        uid = mail.uid,
                        until = until,
                        from = mail.from,
                        address = mail.fromAddress,
                        subject = mail.subject
                    )
                )
                val result = snackbar.showSnackbar(
                    message = context.getString(R.string.inbox_snackbar_snoozed),
                    actionLabel = context.getString(R.string.inbox_undo),
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    Prefs.removeSnooze(mail.uid)
                }
            }
        }

        // Wisch-Aktionen auf ganzen Konversations-Bündeln: wirken auf alle
        // Mails des Bündels; Löschen fragt vorher nach
        var confirmDeleteThread by remember { mutableStateOf<MailThread?>(null) }
        confirmDeleteThread?.let { t ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { confirmDeleteThread = null },
                title = { Text(stringResource(R.string.inbox_thread_delete_title)) },
                text = {
                    Text(stringResource(R.string.inbox_thread_delete_text, t.mails.size))
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        confirmDeleteThread = null
                        scope.launch {
                            MailRepository.deleteBatch(t.mails.map { it.uid })
                        }
                    }) { Text(stringResource(R.string.inbox_delete_all)) }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        confirmDeleteThread = null
                    }) { Text(stringResource(R.string.inbox_cancel)) }
                }
            )
        }

        val archiveThreadWithUndo: (MailThread) -> Unit = { t ->
            scope.launch {
                if (!Prefs.featureOn(Prefs.Feature.UNDO)) {
                    t.mails.forEach {
                        MailRepository.moveMail(
                            it.uid, MailRepository.MailFolder.ARCHIVE, it.account
                        )
                    }
                    return@launch
                }
                t.mails.forEach { MailRepository.hideLocally(it.uid, it.account) }
                val result = snackbar.showSnackbar(
                    message = context.getString(
                        R.string.inbox_snackbar_thread_archived, t.mails.size
                    ),
                    actionLabel = context.getString(R.string.inbox_undo),
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    t.mails.forEach { MailRepository.restoreLocally(it) }
                } else {
                    t.mails.forEach {
                        MailRepository.moveMail(
                            it.uid, MailRepository.MailFolder.ARCHIVE, it.account
                        )
                    }
                }
            }
        }

        val snoozeThreadWithUndo: (MailThread) -> Unit = { t ->
            scope.launch {
                val until = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, 8)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                t.mails.forEach { m ->
                    Prefs.addSnooze(
                        Prefs.Snooze(m.uid, until, m.from, m.fromAddress, m.subject)
                    )
                }
                val result = snackbar.showSnackbar(
                    message = context.getString(
                        R.string.inbox_snackbar_thread_snoozed, t.mails.size
                    ),
                    actionLabel = context.getString(R.string.inbox_undo),
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    t.mails.forEach { Prefs.removeSnooze(it.uid) }
                }
            }
        }

        // Die vom Nutzer gewählten Wisch-Aktionen (Einstellungen → Posteingang)
        val swipeLeft by Prefs.swipeLeftFlow.collectAsState()
        val swipeRight by Prefs.swipeRightFlow.collectAsState()
        // "Keine Aktion": Die Richtung lässt sich dann gar nicht wischen.
        // Dasselbe gilt für "Erinnern", solange die Funktion abgeschaltet ist.
        val snoozeOn = Prefs.Feature.SNOOZE !in featuresOff
        val noSwipe = SwipeSpec(R.string.inbox_delete, Icons.Filled.Delete, enabled = false) {}
        val specFor: (String, MailMessage) -> SwipeSpec = { action, mail ->
            when (if (action == "snooze" && !snoozeOn) "none" else action) {
                "none" -> noSwipe
                "archive" -> SwipeSpec(R.string.inbox_swipe_archive, Icons.Filled.Archive) {
                    archiveWithUndo(mail)
                }
                "read" -> SwipeSpec(
                    if (mail.seen) R.string.inbox_mark_unread else R.string.inbox_mark_read,
                    if (mail.seen) Icons.Filled.MarkEmailUnread else Icons.Filled.Drafts
                ) {
                    scope.launch { MailRepository.setSeen(mail.uid, !mail.seen, mail.account) }
                }
                "snooze" -> SwipeSpec(R.string.inbox_swipe_snooze, Icons.Filled.Schedule) {
                    snoozeWithUndo(mail)
                }
                else -> SwipeSpec(R.string.inbox_delete, Icons.Filled.Delete, destructive = true) {
                    deleteWithUndo(mail)
                }
            }
        }
        val threadSpecFor: (String, MailThread) -> SwipeSpec = { action, t ->
            when (if (action == "snooze" && !snoozeOn) "none" else action) {
                "none" -> noSwipe
                "archive" -> SwipeSpec(R.string.inbox_swipe_archive_all, Icons.Filled.Archive) {
                    archiveThreadWithUndo(t)
                }
                "read" -> SwipeSpec(
                    if (t.unread > 0) R.string.inbox_swipe_mark_read_all
                    else R.string.inbox_swipe_mark_unread_all,
                    if (t.unread > 0) Icons.Filled.Drafts else Icons.Filled.MarkEmailUnread
                ) {
                    scope.launch {
                        MailRepository.setSeenBatch(t.mails.map { it.uid }, t.unread > 0)
                    }
                }
                "snooze" -> SwipeSpec(R.string.inbox_swipe_snooze_all, Icons.Filled.Schedule) {
                    snoozeThreadWithUndo(t)
                }
                else -> SwipeSpec(R.string.inbox_delete_all, Icons.Filled.Delete, destructive = true) {
                    confirmDeleteThread = t
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Breite Such-/KI-Leiste (WhatsApp-Stil): Tippen filtert live wie
            // der frühere Suchmodus, Enter stellt die Frage der KI
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .tourTarget("search"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.width(14.dp))
                Icon(
                    Icons.Filled.Search,
                    contentDescription = stringResource(R.string.inbox_search),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        serverResults = null
                        // Tippen verlässt die KI-Antwort-Ansicht
                        aiAnswer = null
                        aiHits = emptyList()
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    // Pro-Gate: Mit Pro stellt Enter die Frage der KI, ohne
                    // Pro bleibt die Leiste eine reine Textsuche und Enter
                    // löst die bestehende Server-Volltextsuche aus (derselbe
                    // Pfad wie der Chip „Volltext (Server)“). Genauso, wenn
                    // das Monatskontingent aufgebraucht ist.
                    keyboardActions = KeyboardActions(onSearch = {
                        if (aiUsable) askAi(query) else runServerSearch()
                    }),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text(
                                    // KI-Anmutung des Platzhalters nur mit Pro
                                    stringResource(
                                        if (aiUsable) R.string.inbox_ai_ask_placeholder
                                        else R.string.inbox_search
                                    ),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            inner()
                        }
                    }
                )
                if (aiAskBusy) {
                    // Der Statustext wandert in die gut sichtbare Pille
                    // UNTER der Leiste — hier nur Abstand halten, damit
                    // nichts mit dem getippten Text kollidiert
                    Spacer(Modifier.width(14.dp))
                } else if (query.isNotEmpty()) {
                    IconButton(onClick = { exitSearch() }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.inbox_search_clear),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Spacer(Modifier.width(14.dp))
                }
            }

            // Warnung, wenn ein Postfach sich anhaltend nicht verbinden kann:
            // bei abgelehnter Anmeldung nach einer Minute, sonst nach zehn —
            // kurze Aussetzer (Funkloch, Neuverbinden) melden sich so nicht.
            // Bisher stand das nur versteckt in den Einstellungen.
            val nowMs = System.currentTimeMillis()
            val pushWarn = pushStates.entries.firstOrNull { (_, st) ->
                st.kind == com.jakober.klarmail.service.MailSyncService
                    .PushKind.DISCONNECTED_ERROR &&
                    st.failingSince > 0L &&
                    nowMs - st.failingSince > (if (st.authFailed) 60_000L else 600_000L)
            }
            val pushWarnKey = pushWarn?.let { "${it.key}:${it.value.failingSince}" }
            if (pushWarn != null && pushWarnKey != dismissedPushWarn && configured) {
                val st = pushWarn.value
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(
                            start = 14.dp, end = 6.dp, top = 10.dp, bottom = 2.dp
                        )
                    ) {
                        Text(
                            if (st.authFailed) {
                                stringResource(
                                    R.string.inbox_push_warn_auth,
                                    Prefs.accountLabel(pushWarn.key)
                                )
                            } else {
                                stringResource(
                                    R.string.inbox_push_warn_conn,
                                    Prefs.accountLabel(pushWarn.key),
                                    remember(st.failingSince) {
                                        SimpleDateFormat("HH:mm", Locale.getDefault())
                                            .format(Date(st.failingSince))
                                    }
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        if (st.detail.isNotBlank()) {
                            Text(
                                st.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                                    .copy(alpha = 0.75f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            androidx.compose.material3.TextButton(
                                onClick = { dismissedPushWarn = pushWarnKey }
                            ) { Text(stringResource(R.string.inbox_push_warn_dismiss)) }
                            androidx.compose.material3.TextButton(onClick = onSettings) {
                                Text(stringResource(R.string.inbox_push_warn_action))
                            }
                        }
                    }
                }
            }

            // Konto-Leiste: ein Tipp wechselt zwischen "Alle Konten" und den
            // einzelnen Postfächern (sonst nur über das Titel-Menü). Während
            // einer Suche/KI-Antwort ausgeblendet — dort zählt der Platz.
            if (configured && switchAccounts.size > 1 && query.isBlank() &&
                aiAnswer == null && serverResults == null && !starredFolder
            ) {
                // Segment-Leiste im Stil der Suchleiste darüber: dieselbe weiche,
                // voll abgerundete Fläche; das gewählte Konto liegt als helle
                // Pille darin. (Die umrandeten Chips davor wirkten daneben
                // wie ein Fremdkörper.)
                val segDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                val segSelectedBg = if (segDark) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                } else MaterialTheme.colorScheme.surface
                // Bis zu vier Segmente teilen sich die Breite gleichmäßig; bei
                // mehr Konten wird die Leiste seitlich wischbar
                val segFill = switchAccounts.size <= 3
                val totalUnread = switchAccounts
                    .map { unreadByAccount[it.email.trim().lowercase()] ?: 0 }
                    .sum()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 6.dp)
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .then(
                            if (segFill) Modifier
                            else Modifier.horizontalScroll(rememberScrollState())
                        )
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AccountSegment(
                        label = stringResource(R.string.inbox_all_accounts),
                        selected = unified,
                        unread = totalUnread,
                        dotColor = null,
                        allAccounts = true,
                        selectedBg = segSelectedBg,
                        modifier = if (segFill) Modifier.weight(1f) else Modifier,
                        onClick = { switchToUnified() }
                    )
                    switchAccounts.forEach { acc ->
                        val active = !unified &&
                            acc.email.equals(currentAccountEmail, ignoreCase = true)
                        AccountSegment(
                            label = accountChipLabel(acc.email, switchAccounts),
                            selected = active,
                            unread = unreadByAccount[acc.email.trim().lowercase()] ?: 0,
                            dotColor = Prefs.accountColor(acc.email)?.let { Color(it) },
                            allAccounts = false,
                            selectedBg = segSelectedBg,
                            modifier = if (segFill) Modifier.weight(1f) else Modifier,
                            onClick = { if (!active) switchToAccount(acc) }
                        )
                    }
                }
            }

            // KI-Status als eigene, gut sichtbare Pille unter der Leiste:
            // "Durchsuche Postfach …", "Frage KI …", "Lese X Mails …"
            if (aiAskBusy) {
                val busyLabel = when {
                    aiReadingCount > 0 ->
                        stringResource(R.string.inbox_ai_reading, aiReadingCount)
                    aiPhase == 2 -> stringResource(R.string.inbox_ai_phase_ask)
                    else -> stringResource(R.string.inbox_ai_phase_search)
                }
                Row(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        busyLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1
                    )
                }
            }

            val answer = aiAnswer
            if (answer != null) {
                // KI-Antwort-Karte; darunter NUR die Treffer-Mails in der
                // aktuellen Ansichtsart (Liste bzw. Kacheln)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp
                        ),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 1.dp)
                        )
                        IconButton(
                            onClick = { exitSearch() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription =
                                    stringResource(R.string.inbox_ai_answer_close),
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
                if (aiHits.isEmpty()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            stringResource(R.string.inbox_ai_ask_no_hits),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.weight(1f))
                } else if (inboxLayout.startsWith("blocks")) {
                    val compact = inboxLayout == "blocks3"
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(
                            minSize = if (compact) 108.dp else 164.dp
                        ),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = 10.dp, end = 10.dp, bottom = 10.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "header_ai_hits", span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader(
                                stringResource(R.string.inbox_ai_hits_header, aiHits.size)
                            )
                        }
                        gridItems(
                            aiHits,
                            key = { "${it.folder.name}:${it.mail.account}:${it.mail.uid}" },
                            contentType = { "mail" }
                        ) { hit ->
                            val mail = hit.mail
                            SwipeableMailBlock(
                                mail = mail,
                                onClick = { openFromSearch(mail, hit.folder) },
                                onLongClick = {},
                                selected = false,
                                selectionMode = false,
                                rightSpec = specFor(swipeRight, mail),
                                leftSpec = specFor(swipeLeft, mail),
                                modifier = Modifier.animateItem(),
                                compact = compact
                            )
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        item(key = "header_ai_hits") {
                            SectionHeader(
                                stringResource(R.string.inbox_ai_hits_header, aiHits.size)
                            )
                        }
                        items(
                            aiHits,
                            key = { "${it.folder.name}:${it.mail.account}:${it.mail.uid}" },
                            contentType = { "mail" }
                        ) { hit ->
                            val mail = hit.mail
                            SwipeableMailRow(
                                mail = mail,
                                onClick = { openFromSearch(mail, hit.folder) },
                                onLongClick = {},
                                selected = false,
                                selectionMode = false,
                                rightSpec = specFor(swipeRight, mail),
                                leftSpec = specFor(swipeLeft, mail),
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            } else if (query.isNotBlank() || serverResults != null) {
                // Suchansicht: exakt die frühere Suchlogik — Live-Filter über
                // die geladenen Mails, Filter-Chips, Server-Volltextsuche
                var filterUnread by remember { mutableStateOf(false) }
                var filterAttachment by remember { mutableStateOf(false) }
                var filterRecent by remember { mutableStateOf(false) }
                val unfiltered = serverResults ?: if (query.isBlank()) emptyList() else {
                    messages.filter {
                        it.subject.contains(query, ignoreCase = true) ||
                            it.from.contains(query, ignoreCase = true) ||
                            it.fromAddress.contains(query, ignoreCase = true)
                    }
                }
                val weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
                val results = unfiltered
                    .filter { !filterUnread || !it.seen }
                    .filter { !filterAttachment || it.hasAttachments }
                    .filter { !filterRecent || it.date >= weekAgo }
                // Stufe B: Ab 3 Zeichen läuft parallel (debounced) der lokale
                // Volltext-Index mit; Treffer, die nicht schon im Live-Filter
                // stehen, erscheinen unten unter "Aus dem Archiv". Ist der
                // Index leer oder deaktiviert, kommt nichts zurück und der
                // Abschnitt bleibt einfach unsichtbar.
                var archiveHits by remember {
                    mutableStateOf<List<MailRepository.AiSearchHit>>(emptyList())
                }
                LaunchedEffect(query) {
                    val q = query.trim()
                    if (q.length < 3) {
                        archiveHits = emptyList()
                        return@LaunchedEffect
                    }
                    delay(300) // Debounce: Neueingabe bricht den Lauf ab
                    val words = q.split(Regex("\\s+")).filter { it.isNotBlank() }
                    archiveHits = runCatching { MailIndex.search(words, limit = 50) }
                        .getOrDefault(emptyList())
                        .map { indexHitToAiHit(it) }
                }
                // Doppelte zum Live-Filter ausblenden (Konto normalisiert:
                // der Index trägt die Adresse, geladene Mails oft "")
                val shownKeys = results
                    .map { "${it.account.ifBlank { Prefs.email }.trim().lowercase()}:${it.uid}" }
                    .toSet()
                val archiveExtra = archiveHits.filter { h ->
                    h.folder != MailRepository.MailFolder.INBOX ||
                        "${h.mail.account}:${h.mail.uid}" !in shownKeys
                }
                // runServerSearch() ist nach oben gewandert (siehe Definition
                // bei exitSearch), damit auch die Suchleiste selbst — ohne
                // Pro — dieselbe Server-Volltextsuche auslösen kann.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.FilterChip(
                        selected = filterUnread,
                        onClick = { filterUnread = !filterUnread },
                        label = { Text(stringResource(R.string.inbox_filter_unread)) }
                    )
                    androidx.compose.material3.FilterChip(
                        selected = filterAttachment,
                        onClick = { filterAttachment = !filterAttachment },
                        label = { Text(stringResource(R.string.inbox_filter_attachment)) }
                    )
                    androidx.compose.material3.FilterChip(
                        selected = filterRecent,
                        onClick = { filterRecent = !filterRecent },
                        label = { Text(stringResource(R.string.inbox_filter_recent)) }
                    )
                    // Server-Volltextsuche (früher Enter im Suchmodus)
                    androidx.compose.material3.AssistChip(
                        onClick = { runServerSearch() },
                        enabled = !searching && query.isNotBlank(),
                        label = { Text(stringResource(R.string.inbox_search_server)) }
                    )
                }
                if (searching) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    if (query.isNotBlank()) {
                        item(key = "header_search") {
                            SectionHeader(
                                if (serverResults != null) {
                                    stringResource(R.string.inbox_search_results, results.size)
                                } else {
                                    stringResource(R.string.inbox_search_results_local, results.size)
                                }
                            )
                        }
                    }
                    items(results, key = { "${it.account}:${it.uid}" }) { mail ->
                        SwipeableMailRow(
                            mail = mail,
                            onClick = {
                                // Server-Treffer stammen aus dem je Konto
                                // durchsuchten Ordner (Archiv); der
                                // Live-Filter aus dem Posteingang
                                openFromSearch(
                                    mail,
                                    if (serverResults != null) {
                                        serverSearchFolders[mail.account]
                                            ?: MailRepository.MailFolder.INBOX
                                    } else MailRepository.MailFolder.INBOX
                                )
                            },
                            onLongClick = {},
                            selected = false,
                            selectionMode = false,
                            rightSpec = SwipeSpec(
                                if (mail.seen) R.string.inbox_mark_unread else R.string.inbox_mark_read,
                                if (mail.seen) Icons.Filled.MarkEmailUnread else Icons.Filled.Drafts
                            ) {
                                val newSeen = !mail.seen
                                scope.launch {
                                    MailRepository.setSeen(mail.uid, newSeen, mail.account)
                                }
                                serverResults = serverResults?.map {
                                    if (it.uid == mail.uid && it.account == mail.account) {
                                        it.copy(seen = newSeen)
                                    } else it
                                }
                            },
                            leftSpec = SwipeSpec(
                                R.string.inbox_delete, Icons.Filled.Delete, destructive = true
                            ) {
                                val prevResults = serverResults
                                serverResults = serverResults?.filter {
                                    !(it.uid == mail.uid && it.account == mail.account)
                                }
                                scope.launch {
                                    if (!Prefs.featureOn(Prefs.Feature.UNDO)) {
                                        MailRepository.deleteMail(mail.uid, mail.account)
                                        return@launch
                                    }
                                    MailRepository.hideLocally(mail.uid, mail.account)
                                    val result = snackbar.showSnackbar(
                                        message = context.getString(R.string.inbox_snackbar_deleted),
                                        actionLabel = context.getString(R.string.inbox_undo),
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        MailRepository.restoreLocally(mail)
                                        serverResults = prevResults
                                    } else {
                                        MailRepository.deleteMail(mail.uid, mail.account)
                                    }
                                }
                            },
                            modifier = Modifier.animateItem()
                        )
                    }
                    if (query.isNotBlank() && results.isEmpty() && !searching &&
                        archiveExtra.isEmpty()
                    ) {
                        item {
                            Text(
                                stringResource(R.string.inbox_search_no_results),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                    // "Aus dem Archiv": Volltext-Treffer aus dem lokalen
                    // Index, die der Live-Filter nicht kennt — gerendert wie
                    // die KI-Treffer
                    if (archiveExtra.isNotEmpty()) {
                        item(key = "header_archive") {
                            SectionHeader(
                                stringResource(R.string.inbox_search_archive_header)
                            )
                        }
                        items(
                            archiveExtra,
                            key = { "arch_${it.folder.name}:${it.mail.account}:${it.mail.uid}" },
                            contentType = { "mail" }
                        ) { hit ->
                            val mail = hit.mail
                            SwipeableMailRow(
                                mail = mail,
                                onClick = { openFromSearch(mail, hit.folder) },
                                onLongClick = {},
                                selected = false,
                                selectionMode = false,
                                rightSpec = specFor(swipeRight, mail),
                                leftSpec = specFor(swipeLeft, mail),
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            } else {

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .tourTarget("list")
        ) {
        PullToRefreshBox(
            isRefreshing = loading,
            onRefresh = { scope.launch { MailRepository.refresh() } },
            modifier = Modifier.fillMaxSize()
        ) {
            val unread = messages.filter { !it.seen }
            val read = messages.filter { it.seen }

            if (inboxLayout.startsWith("blocks")) {
                // Block-Ansicht: Mails als gleich große Blöcke im Raster
                // (passend zum BlockMail-Logo); Überschriften über volle Breite.
                // "blocks3" = kompakte Variante: 3 Spalten, ohne Vorschautext
                val compact = inboxLayout == "blocks3"
                LazyVerticalGrid(
                    // Adaptive Spalten: Die Anzahl richtet sich nach der
                    // verfügbaren Breite — im Querformat mit verschiebbarer
                    // Trennlinie werden es automatisch mehr oder weniger
                    columns = GridCells.Adaptive(
                        minSize = if (compact) 108.dp else 164.dp
                    ),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (focusMode) {
                        // Fokus-Blöcke: nach Wichtigkeit gruppiert statt nach Zeit
                        item(key = "focus_toolbar", span = { GridItemSpan(maxLineSpan) }) {
                            FocusToolbar(
                                busy = focusAiBusy,
                                refined = focusAiDone,
                                onRefine = { refineFocusWithAi() }
                            )
                        }
                        focusSections.forEach { (labelRes, mails) ->
                            item(key = "header_$labelRes", span = { GridItemSpan(maxLineSpan) }) {
                                SectionHeader(
                                    stringResource(
                                        R.string.inbox_section_label_count,
                                        stringResource(labelRes), mails.size
                                    )
                                )
                            }
                            gridItems(
                                mails,
                                key = { "${it.account}:${it.uid}" },
                                contentType = { "mail" }
                            ) { mail ->
                                SwipeableMailBlock(
                                    mail = mail,
                                    onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                    onLongClick = { toggleSelect(mail.uid) },
                                    selected = selected.contains(mail.uid),
                                    selectionMode = selectionMode,
                                    rightSpec = specFor(swipeRight, mail),
                                    leftSpec = specFor(swipeLeft, mail),
                                    modifier = Modifier.animateItem(),
                                    compact = compact
                                )
                            }
                        }
                    } else if (!conversationView) {
                    if (unread.isNotEmpty()) {
                        item(key = "header_unread", span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader(stringResource(R.string.inbox_section_new, unread.size))
                        }
                        gridItems(
                            unread,
                            key = { "${it.account}:${it.uid}" },
                            contentType = { "mail" }
                        ) { mail ->
                            SwipeableMailBlock(
                                mail = mail,
                                onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                onLongClick = { toggleSelect(mail.uid) },
                                selected = selected.contains(mail.uid),
                                selectionMode = selectionMode,
                                rightSpec = specFor(swipeRight, mail),
                                leftSpec = specFor(swipeLeft, mail),
                                modifier = Modifier.animateItem(),
                                compact = compact
                            )
                        }
                    }
                    groupReadByTime(read).forEach { (label, mails) ->
                        item(key = "header_$label", span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader(stringResource(label))
                        }
                        gridItems(
                            mails,
                            key = { "${it.account}:${it.uid}" },
                            contentType = { "mail" }
                        ) { mail ->
                            SwipeableMailBlock(
                                mail = mail,
                                onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                onLongClick = { toggleSelect(mail.uid) },
                                selected = selected.contains(mail.uid),
                                selectionMode = selectionMode,
                                rightSpec = specFor(swipeRight, mail),
                                leftSpec = specFor(swipeLeft, mail),
                                modifier = Modifier.animateItem(),
                                compact = compact
                            )
                        }
                    }
                    } else {
                        // Konversations-Ansicht im Raster: Bündel-Kachel mit
                        // Zähler; Antippen klappt die Mitglieder auf/zu
                        val threads = buildThreads(messages)
                        fun renderThreadBlocks(t: MailThread) {
                            if (t.mails.size == 1) {
                                val mail = t.mails.first()
                                item(
                                    key = "${mail.account}:${mail.uid}",
                                    contentType = "mail"
                                ) {
                                    SwipeableMailBlock(
                                        mail = mail,
                                        onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                        onLongClick = { toggleSelect(mail.uid) },
                                        selected = selected.contains(mail.uid),
                                        selectionMode = selectionMode,
                                        rightSpec = specFor(swipeRight, mail),
                                        leftSpec = specFor(swipeLeft, mail),
                                        modifier = Modifier.animateItem(),
                                        compact = compact
                                    )
                                }
                            } else {
                                item(key = "thread_${t.key}", contentType = "mail") {
                                    SwipeableMailBlock(
                                        mail = t.newest.copy(seen = t.unread == 0),
                                        onClick = {
                                            if (expandedThreads.contains(t.key)) {
                                                expandedThreads.remove(t.key)
                                            } else {
                                                expandedThreads.add(t.key)
                                            }
                                        },
                                        onLongClick = {},
                                        selected = false,
                                        selectionMode = false,
                                        rightSpec = threadSpecFor(swipeRight, t),
                                        leftSpec = threadSpecFor(swipeLeft, t),
                                        modifier = Modifier.animateItem(),
                                        compact = compact,
                                        threadCount = t.mails.size,
                                        threadExpanded = expandedThreads.contains(t.key)
                                    )
                                }
                                if (expandedThreads.contains(t.key)) {
                                    gridItems(
                                        t.mails,
                                        key = { "${it.account}:${it.uid}" },
                                        contentType = { "mail" }
                                    ) { mail ->
                                        SwipeableMailBlock(
                                            mail = mail,
                                            onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                            onLongClick = { toggleSelect(mail.uid) },
                                            selected = selected.contains(mail.uid),
                                            selectionMode = selectionMode,
                                            rightSpec = specFor(swipeRight, mail),
                                            leftSpec = specFor(swipeLeft, mail),
                                            modifier = Modifier.animateItem(),
                                            inThread = true,
                                            compact = compact
                                        )
                                    }
                                }
                            }
                        }
                        val unreadThreads = threads.filter { it.unread > 0 }
                        if (unreadThreads.isNotEmpty()) {
                            item(key = "header_unread", span = { GridItemSpan(maxLineSpan) }) {
                                SectionHeader(
                                    stringResource(
                                        R.string.inbox_section_new,
                                        unreadThreads.sumOf { it.unread }
                                    )
                                )
                            }
                            unreadThreads.forEach { renderThreadBlocks(it) }
                        }
                        groupByTime(threads.filter { it.unread == 0 }) { it.newest.date }
                            .forEach { (label, ts) ->
                                item(key = "header_$label", span = { GridItemSpan(maxLineSpan) }) {
                                    SectionHeader(stringResource(label))
                                }
                                ts.forEach { renderThreadBlocks(it) }
                            }
                    }
                    if (canLoadMore && messages.isNotEmpty()) {
                        item(key = "load_more", span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 3.dp
                                )
                            }
                            LaunchedEffect(messages.size) {
                                MailRepository.loadMore()
                            }
                        }
                    }
                    if (messages.isEmpty() && !loading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    stringResource(R.string.inbox_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                if (showProAd) {
                    item(key = "pro_ad") {
                        ProAdCard(
                            onOpen = {
                                Prefs.proAdLastShown = System.currentTimeMillis()
                                proAdClosed = true
                                showProUpsell = true
                            },
                            onLater = {
                                Prefs.proAdLastShown = System.currentTimeMillis()
                                proAdClosed = true
                            },
                            onNever = {
                                Prefs.proAdEnabled = false
                                proAdClosed = true
                            }
                        )
                    }
                }
                if (focusMode) {
                    // Fokus-Blöcke: nach Wichtigkeit gruppiert statt nach Zeit
                    item(key = "focus_toolbar") {
                        FocusToolbar(
                            busy = focusAiBusy,
                            refined = focusAiDone,
                            onRefine = { refineFocusWithAi() }
                        )
                    }
                    focusSections.forEach { (labelRes, mails) ->
                        item(key = "header_$labelRes") {
                            SectionHeader(
                                stringResource(
                                    R.string.inbox_section_label_count,
                                    stringResource(labelRes), mails.size
                                ),
                                Modifier.animateItem()
                            )
                        }
                        items(mails, key = { "${it.account}:${it.uid}" }, contentType = { "mail" }) { mail ->
                            SwipeableMailRow(
                                mail = mail,
                                onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                onLongClick = { toggleSelect(mail.uid) },
                                selected = selected.contains(mail.uid),
                                selectionMode = selectionMode,
                                rightSpec = specFor(swipeRight, mail),
                                leftSpec = specFor(swipeLeft, mail),
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                } else if (!conversationView) {
                    if (unread.isNotEmpty()) {
                        item(key = "header_unread") {
                            SectionHeader(
                                stringResource(R.string.inbox_section_new, unread.size),
                                Modifier.animateItem()
                            )
                        }
                        items(unread, key = { "${it.account}:${it.uid}" }, contentType = { "mail" }) { mail ->
                            SwipeableMailRow(
                                mail = mail,
                                onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                onLongClick = { toggleSelect(mail.uid) },
                                selected = selected.contains(mail.uid),
                                selectionMode = selectionMode,
                                rightSpec = specFor(swipeRight, mail),
                                leftSpec = specFor(swipeLeft, mail),
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                    groupReadByTime(read).forEach { (label, mails) ->
                        item(key = "header_$label") {
                            SectionHeader(stringResource(label), Modifier.animateItem())
                        }
                        items(mails, key = { "${it.account}:${it.uid}" }, contentType = { "mail" }) { mail ->
                            SwipeableMailRow(
                                mail = mail,
                                onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                onLongClick = { toggleSelect(mail.uid) },
                                selected = selected.contains(mail.uid),
                                selectionMode = selectionMode,
                                rightSpec = specFor(swipeRight, mail),
                                leftSpec = specFor(swipeLeft, mail),
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                } else {
                    // Konversations-Ansicht: Mails mit gleichem Betreff gebündelt;
                    // Bündel-Zeile antippen klappt die einzelnen Mails auf/zu
                    val threads = buildThreads(messages)
                    fun renderThread(t: MailThread) {
                        if (t.mails.size == 1) {
                            val mail = t.mails.first()
                            item(key = "${mail.account}:${mail.uid}") {
                                SwipeableMailRow(
                                    mail = mail,
                                    onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                    onLongClick = { toggleSelect(mail.uid) },
                                    selected = selected.contains(mail.uid),
                                    selectionMode = selectionMode,
                                    rightSpec = specFor(swipeRight, mail),
                                    leftSpec = specFor(swipeLeft, mail),
                                    modifier = Modifier.animateItem()
                                )
                            }
                        } else {
                            item(key = "thread_${t.key}") {
                                SwipeableMailRow(
                                    mail = t.newest.copy(seen = t.unread == 0),
                                    onClick = {
                                        if (expandedThreads.contains(t.key)) expandedThreads.remove(t.key)
                                        else expandedThreads.add(t.key)
                                    },
                                    onLongClick = {},
                                    selected = false,
                                    selectionMode = false,
                                    rightSpec = threadSpecFor(swipeRight, t),
                                    leftSpec = threadSpecFor(swipeLeft, t),
                                    modifier = Modifier.animateItem(),
                                    threadCount = t.mails.size
                                )
                            }
                            if (expandedThreads.contains(t.key)) {
                                items(
                                    t.mails,
                                    key = { "${it.account}:${it.uid}" },
                                    contentType = { "mail" }
                                ) { mail ->
                                    SwipeableMailRow(
                                        mail = mail,
                                        onClick = { if (selectionMode) toggleSelect(mail.uid) else onOpenMail(mail.uid, mail.account.ifBlank { Prefs.email }) },
                                        onLongClick = { toggleSelect(mail.uid) },
                                        selected = selected.contains(mail.uid),
                                        selectionMode = selectionMode,
                                        rightSpec = specFor(swipeRight, mail),
                                        leftSpec = specFor(swipeLeft, mail),
                                        modifier = Modifier
                                            .animateItem()
                                            .padding(start = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                    val unreadThreads = threads.filter { it.unread > 0 }
                    if (unreadThreads.isNotEmpty()) {
                        item(key = "header_unread") {
                            SectionHeader(
                                stringResource(
                                    R.string.inbox_section_new,
                                    unreadThreads.sumOf { it.unread }
                                ),
                                Modifier.animateItem()
                            )
                        }
                        unreadThreads.forEach { renderThread(it) }
                    }
                    groupByTime(threads.filter { it.unread == 0 }) { it.newest.date }
                        .forEach { (label, ts) ->
                            item(key = "header_$label") {
                                SectionHeader(stringResource(label), Modifier.animateItem())
                            }
                            ts.forEach { renderThread(it) }
                        }
                }
                if (canLoadMore && messages.isNotEmpty()) {
                    item(key = "load_more") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp
                            )
                        }
                        // Wird das Lade-Icon sichtbar (Nutzer ist unten angekommen),
                        // das nächste Paket holen; messages.size als Schlüssel löst
                        // erneut aus, solange der Nutzer unten bleibt
                        LaunchedEffect(messages.size) {
                            MailRepository.loadMore()
                        }
                    }
                }
                if (messages.isEmpty() && !loading) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                stringResource(R.string.inbox_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            }
        }

        // KI-Knopf unten links (Gegenstück zum Verfassen-Knopf rechts)
        if (!selectionMode && aiOn) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                androidx.compose.material3.SmallFloatingActionButton(
                    // Pro-Gate: Tages-Überblick & Co. (KI-Zusammenfassungen)
                    // nur mit Pro und nur solange Kontingent da ist — sonst
                    // der jeweils passende Hinweis-Dialog
                    onClick = {
                        if (!isPro) showProUpsell = true
                        else if (!aiUsable) showQuotaOut = true
                        else if (!aiBusy) aiMenuOpen = true
                    },
                    modifier = Modifier.tourTarget("aiFab"),
                    containerColor = if (aiUsable)
                        MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (aiUsable)
                        MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                ) {
                    if (aiBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    } else {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = stringResource(R.string.inbox_ai_functions)
                        )
                    }
                }
                DropdownMenu(
                    expanded = aiMenuOpen,
                    onDismissRequest = { aiMenuOpen = false },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.inbox_ai_summarize_day)) },
                        leadingIcon = { Icon(Icons.Filled.AutoAwesome, null) },
                        onClick = {
                            aiMenuOpen = false
                            val startOfToday = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                            summarizeMails(
                                context.getString(R.string.inbox_ai_day_title),
                                messages.filter { it.date >= startOfToday }
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.inbox_ai_summarize_unread)) },
                        leadingIcon = { Icon(Icons.Filled.MarkEmailUnread, null) },
                        onClick = {
                            aiMenuOpen = false
                            summarizeMails(
                                context.getString(R.string.inbox_ai_unread_title),
                                messages.filter { !it.seen }
                            )
                        }
                    )
                }
            }
        }
        }
            }
        }
    }
    if (InboxTour.active) {
        TourOverlay()
    }
    }
}

/**
 * Spotlight-Overlay der Live-Tour: dunkelt alles ab, stanzt ein Loch um
 * das aktuelle Ziel und zeigt eine Erklär-Karte daneben. Tipp irgendwo
 * (oder "Weiter") springt zum nächsten Schritt.
 */
@Composable
private fun TourOverlay() {
    data class TourStep(val key: String, val titleRes: Int, val textRes: Int)
    val steps = remember {
        listOf(
            TourStep(
                "headerLeft",
                R.string.tour_step_theme_title, R.string.tour_step_theme_text
            ),
            TourStep(
                "headerRight",
                R.string.tour_step_menu_title, R.string.tour_step_menu_text
            ),
            TourStep(
                "folderMenu",
                R.string.tour_step_attachments_title,
                R.string.tour_step_attachments_text
            ),
            TourStep("search", R.string.tour_2_title, R.string.tour_2_text),
            // KI-Knopf unten links: Tages-Überblick & Co. + Pro-Hinweis
            TourStep(
                "aiFab",
                R.string.tour_step_ai_title, R.string.tour_step_ai_text
            ),
            TourStep("list", R.string.tour_3_title, R.string.tour_3_text),
            // Ohne Ziel: zentrierte Karte zu den Zusatzfunktionen
            TourStep(
                "",
                R.string.tour_step_extras_title, R.string.tour_step_extras_text
            ),
            TourStep(
                "fab",
                R.string.tour_step_compose_title, R.string.tour_step_compose_text
            )
        )
    }
    val idx = InboxTour.step.coerceIn(0, steps.lastIndex)
    val s = steps[idx]
    val density = androidx.compose.ui.platform.LocalDensity.current
    // Wisch-Schritt: nicht die ganze Liste ausstanzen, sondern nur die
    // oberste Mail-Zeile — sonst bleibt kein Platz für die Erklär-Karte
    val rect = InboxTour.targets[s.key]?.let { raw ->
        if (s.key == "list") {
            val cap = with(density) { 116.dp.toPx() }
            androidx.compose.ui.geometry.Rect(
                raw.left, raw.top, raw.right,
                minOf(raw.bottom, raw.top + cap)
            )
        } else {
            raw
        }
    }
    fun next() {
        if (idx >= steps.lastIndex) InboxTour.finish() else InboxTour.step = idx + 1
    }
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier
            .fillMaxSize()
            // Schluckt alle Tipps auf den Untergrund; Tipp = weiter
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { next() }
    ) {
        val heightPx = constraints.maxHeight.toFloat()
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val dim = Color.Black.copy(alpha = 0.7f)
            if (rect != null) {
                val hole = androidx.compose.ui.geometry.Rect(
                    rect.left - 12f, rect.top - 12f,
                    rect.right + 12f, rect.bottom + 12f
                )
                val corner = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
                val path = androidx.compose.ui.graphics.Path().apply {
                    fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                    addRect(
                        androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height)
                    )
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(hole, corner)
                    )
                }
                drawPath(path, dim)
                // Feiner heller Rahmen ums Spotlight
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = hole.topLeft,
                    size = hole.size,
                    cornerRadius = corner,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = with(density) { 2.dp.toPx() }
                    )
                )
            } else {
                drawRect(dim)
            }
        }
        // Erklär-Karte: dort platzieren, wo wirklich Platz ist. Beim
        // Menü-Schritt ist das geöffnete Menü oben — Karte fest nach unten;
        // ohne Ziel (Extras-Schritt) mittig.
        val placement = when {
            rect == null -> "center"
            s.key == "headerRight" || s.key == "folderMenu" -> "bottom"
            (heightPx - rect.bottom) >= rect.top -> "below"
            else -> "above"
        }
        val padTop = if (placement == "below") {
            with(density) { (rect!!.bottom + 28f).toDp() }
        } else 0.dp
        val padBottom = when (placement) {
            "above" -> with(density) { (heightPx - rect!!.top + 28f).toDp() }
            "bottom" -> 32.dp
            else -> 0.dp
        }
        Card(
            modifier = Modifier
                .align(
                    when (placement) {
                        "below" -> Alignment.TopCenter
                        "center" -> Alignment.Center
                        else -> Alignment.BottomCenter
                    }
                )
                .padding(top = padTop, bottom = padBottom)
                .padding(horizontal = 20.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    stringResource(s.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(s.textRes),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.TextButton(
                        onClick = { InboxTour.finish() }
                    ) { Text(stringResource(R.string.tour_skip)) }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${idx + 1}/${steps.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    androidx.compose.material3.Button(onClick = { next() }) {
                        Text(
                            if (idx == steps.lastIndex) {
                                stringResource(R.string.tour_done)
                            } else {
                                stringResource(R.string.tour_next)
                            }
                        )
                    }
                }
            }
        }
    }
}

/** Überschriften der Fokus-Blöcke in fester Reihenfolge (Index = Kategorie). */
private val focusLabelRes = listOf(
    R.string.inbox_focus_needs_reply, R.string.inbox_focus_important,
    R.string.inbox_focus_can_wait, R.string.inbox_focus_promo
)

/**
 * Schnelle Fokus-Heuristik ohne KI: Werbung an Absender/Schlagworten erkennen,
 * offene Fragen an ungelesenen Mails, Wichtiges an VIP- und Schreib-Kontakten.
 */
private fun focusCategory(m: MailMessage, knownContacts: Set<String>): Int {
    val addr = m.fromAddress.trim().lowercase()
    val subj = m.subject.lowercase()
    val snip = m.snippet?.lowercase().orEmpty()
    val automated = listOf(
        "noreply", "no-reply", "no_reply", "donotreply", "newsletter",
        "news@", "marketing", "mailer", "notification"
    ).any { addr.contains(it) }
    val promoHits = listOf(
        "rabatt", "sale", "% ", "angebot", "deal", "gutschein", "newsletter",
        "abmelden", "unsubscribe", "gratis", "jetzt sichern", "nur heute"
    ).count { subj.contains(it) || snip.contains(it) }
    val vip = Prefs.isVip(m.fromAddress)
    val known = addr in knownContacts
    val question = subj.contains('?') || snip.contains('?')
    // Geldbezug (Zahlung, Rechnung, Abbuchung) ist immer wichtig — nie Werbung
    val money = moneyRegex.containsMatchIn("$subj $snip")
    return when {
        (automated || promoHits >= 2) && !vip && !money -> 3
        question && !m.seen && !automated -> 0
        vip || known || money -> 1
        else -> 2
    }
}

/** Kopfzeile der Fokus-Blöcke mit KI-Verfeinerungs-Knopf. */
@Composable
private fun FocusToolbar(busy: Boolean, refined: Boolean, onRefine: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(R.string.inbox_focus_grouped),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(12.dp))
        } else {
            androidx.compose.material3.TextButton(onClick = onRefine) {
                Text(
                    if (refined) stringResource(R.string.inbox_focus_refine_again)
                    else stringResource(R.string.inbox_focus_refine)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    // Überschrift beginnt auf der Höhe des Absendernamens (Zeilen-Außenrand
    // 10 + Innenrand 16 + Avatar 44 + Abstand 14 = 84 dp), links und rechts
    // je eine feine Linie
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.width(64.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

/** Ordnet Einträge Zeitgruppen zu (Reihenfolge der Liste bleibt erhalten). */
private fun <T> groupByTime(items: List<T>, dateOf: (T) -> Long): List<Pair<Int, List<T>>> {
    val zone = java.time.ZoneId.systemDefault()
    val today = java.time.LocalDate.now(zone)
    val yesterday = today.minusDays(1)
    val weekStart = today.with(java.time.DayOfWeek.MONDAY)
    fun labelFor(millis: Long): Int {
        val d = java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
        return when {
            !d.isBefore(today) -> R.string.inbox_time_today
            d == yesterday -> R.string.inbox_time_yesterday
            !d.isBefore(weekStart) -> R.string.inbox_time_this_week
            else -> R.string.inbox_time_older
        }
    }
    val grouped = items.groupBy { labelFor(dateOf(it)) }
    return listOf(
        R.string.inbox_time_today, R.string.inbox_time_yesterday,
        R.string.inbox_time_this_week, R.string.inbox_time_older
    ).mapNotNull { label -> grouped[label]?.let { label to it } }
}

private fun groupReadByTime(read: List<MailMessage>): List<Pair<Int, List<MailMessage>>> =
    groupByTime(read) { it.date }

/** Konversation: Mails mit gleichem (normalisiertem) Betreff. */
private data class MailThread(val key: String, val mails: List<MailMessage>) {
    val newest: MailMessage get() = mails.first()
    val unread: Int get() = mails.count { !it.seen }
}

/** Betreff normalisieren: Re:/AW:/Fwd:/WG:-Präfixe (auch mehrfach) entfernen. */
private fun threadKey(subject: String): String {
    var s = subject.trim().lowercase()
    while (true) {
        val t = s.replace(Regex("^(re|aw|fwd|fw|wg)\\s*:\\s*"), "")
        if (t == s) break
        s = t
    }
    return s.trim()
}

private fun buildThreads(messages: List<MailMessage>): List<MailThread> =
    messages.groupBy { m -> threadKey(m.subject).ifBlank { "uid:${m.uid}" } }
        .map { (key, mails) -> MailThread(key, mails.sortedByDescending { it.date }) }
        .sortedByDescending { it.newest.date }

private const val SWIPE_THRESHOLD = 0.30f

/**
 * Deutlich spürbarer Impuls beim Erreichen der Wischschwelle. Die
 * System-Haptik (performHapticFeedback) fällt je nach Gerät und
 * Einstellung sehr schwach aus — deshalb ein eigener, kräftiger Impuls
 * direkt über den Vibrationsmotor. Wer haptisches Feedback systemweit
 * abgeschaltet hat, bekommt auch hier keines; ohne Vibrationsmotor oder
 * bei einem Fehler greift [fallback] (die System-Haptik).
 */
private fun swipeThresholdBuzz(context: android.content.Context, fallback: () -> Unit) {
    // In den Einstellungen abgeschaltet: gar nicht vibrieren
    if (!Prefs.featureOn(Prefs.Feature.SWIPE_HAPTIC)) return
    try {
        val hapticsOff = android.provider.Settings.System.getInt(
            context.contentResolver,
            android.provider.Settings.System.HAPTIC_FEEDBACK_ENABLED,
            1
        ) == 0
        if (hapticsOff) return
        val vibrator: android.os.Vibrator? = if (android.os.Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(android.os.VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(android.os.Vibrator::class.java)
        }
        if (vibrator == null || !vibrator.hasVibrator()) {
            fallback()
            return
        }
        val effect = when {
            // Volle Stärke, kurz und knackig — wo der Motor die Stärke regeln kann
            vibrator.hasAmplitudeControl() ->
                android.os.VibrationEffect.createOneShot(40L, 255)
            android.os.Build.VERSION.SDK_INT >= 29 ->
                android.os.VibrationEffect.createPredefined(
                    android.os.VibrationEffect.EFFECT_HEAVY_CLICK
                )
            else -> android.os.VibrationEffect.createOneShot(
                40L, android.os.VibrationEffect.DEFAULT_AMPLITUDE
            )
        }
        vibrator.vibrate(effect)
    } catch (_: Exception) {
        fallback()
    }
}

/** Beschreibt eine Wisch-Aktion (Label-Ressource, Symbol, rot eingefärbt?, Ausführung). */
class SwipeSpec(
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val destructive: Boolean = false,
    /** false = "Keine Aktion": In diese Richtung lässt sich nicht wischen. */
    val enabled: Boolean = true,
    val onTrigger: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableMailRow(
    mail: MailMessage,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    selected: Boolean,
    selectionMode: Boolean,
    rightSpec: SwipeSpec,
    leftSpec: SwipeSpec,
    modifier: Modifier = Modifier,
    threadCount: Int? = null
) {
    // Schlichtes Design: Zeilen rücken enger zusammen (keine Kartenoptik,
    // die Luft bräuchte)
    val plainRow by Prefs.plainDesignFlow.collectAsState()
    val rowVPad = if (plainRow) 0.dp else 3.dp
    // Im Auswahlmodus keine Wischgesten – nur antippen/lange drücken
    if (selectionMode) {
        MailRow(
            mail, selected, true, onClick, onLongClick,
            modifier.padding(horizontal = 10.dp, vertical = rowVPad),
            threadCount = threadCount
        )
        return
    }
    // Abstand hier außen, damit widthPx (Basis der 30-%-Wischschwelle)
    // exakt der sichtbaren Kartenbreite entspricht
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier.padding(horizontal = 10.dp, vertical = rowVPad)
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
        val buzzContext = LocalContext.current.applicationContext
        // Bewusst KEIN rememberSaveable (rememberSwipeToDismissBoxState):
        // Der gespeicherte "weggewischt"-Zustand würde sonst beim
        // Wiederherstellen einer Mail über "Rückgängig" restauriert und die
        // Zeile sofort erneut löschen (Endlosschleife).
        //
        // Die Aktion wird direkt in confirmValueChange ausgelöst und der
        // Wechsel mit "false" abgelehnt: Die Zeile schnappt von selbst zurück.
        // Das frühere Muster (erst Zustand wechseln, dann per Effekt
        // zurücksetzen) konnte abgebrochen werden und ließ einzelne Zeilen
        // in einem Zustand hängen, in dem Wischen nicht mehr reagierte.
        val currentRight = androidx.compose.runtime.rememberUpdatedState(rightSpec)
        val currentLeft = androidx.compose.runtime.rememberUpdatedState(leftSpec)
        // Schutz vor Doppel-Auslösung: erst wieder scharf, wenn die Zeile
        // nahezu zurückgeschnappt ist (siehe snapshotFlow unten)
        val triggered = remember(mail.uid) { mutableStateOf(false) }
        // Die Aktion darf NUR auslösen, wenn beim Loslassen wirklich die
        // Schwelle überschritten ist — dieselbe, an der es vibriert. Die
        // Komponente meldet das Ziel sonst auch bei bloßer Geschwindigkeit:
        // Ein kurzer Schnipser über wenige Pixel löste die Aktion aus, ohne
        // dass die Schwelle (und damit die Vibration) je erreicht wurde.
        // Der Halter ist nötig, weil confirmValueChange die Wischstrecke des
        // Zustands braucht, der gerade erst erzeugt wird.
        val stateHolder = remember(mail.uid) { arrayOfNulls<SwipeToDismissBoxState>(1) }
        val currentWidth = androidx.compose.runtime.rememberUpdatedState(widthPx)
        val swipedFarEnough: (Boolean) -> Boolean = { toEnd ->
            val off = try {
                stateHolder[0]?.requireOffset() ?: 0f
            } catch (e: Exception) {
                0f
            }
            (if (toEnd) off else -off) / currentWidth.value >= SWIPE_THRESHOLD
        }
        val dismissState = remember(mail.uid) {
            SwipeToDismissBoxState(
                initialValue = SwipeToDismissBoxValue.Settled,
                density = density,
                confirmValueChange = { value ->
                    when (value) {
                        SwipeToDismissBoxValue.StartToEnd -> {
                            if (!triggered.value && swipedFarEnough(true)) {
                                triggered.value = true
                                currentRight.value.onTrigger()
                            }
                            false
                        }
                        SwipeToDismissBoxValue.EndToStart -> {
                            if (!triggered.value && swipedFarEnough(false)) {
                                triggered.value = true
                                currentLeft.value.onTrigger()
                            }
                            false
                        }
                        else -> true
                    }
                },
                // Erst ab 30 % Wischstrecke auslösen; vorher schnappt die Zeile zurück
                positionalThreshold = { totalDistance -> totalDistance * SWIPE_THRESHOLD }
            ).also { stateHolder[0] = it }
        }

        // Vibrieren, sobald die Auslöseschwelle überschritten wird
        var thresholdReached by remember { mutableStateOf(false) }
        LaunchedEffect(dismissState, widthPx) {
            androidx.compose.runtime.snapshotFlow {
                val off = try { dismissState.requireOffset() } catch (e: Exception) { 0f }
                kotlin.math.abs(off) / widthPx
            }.collect { fraction ->
                if (fraction >= SWIPE_THRESHOLD && !thresholdReached) {
                    thresholdReached = true
                    swipeThresholdBuzz(buzzContext) {
                        haptics.performHapticFeedback(
                            androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                        )
                    }
                } else if (fraction < SWIPE_THRESHOLD - 0.04f && thresholdReached) {
                    thresholdReached = false
                }
                // Zeile ist (fast) zurückgeschnappt: nächste Auslösung freigeben
                if (fraction < 0.05f) triggered.value = false
            }
        }

        SwipeToDismissBox(
            state = dismissState,
            // Auf Kartenform clippen: die farbigen Wisch-Flächen dürfen nicht
            // über die abgerundeten Ecken hinausragen
            modifier = Modifier.clip(MailCardShape),
            enableDismissFromStartToEnd = rightSpec.enabled,
            enableDismissFromEndToStart = leftSpec.enabled,
            backgroundContent = {
                val off = try { dismissState.requireOffset() } catch (e: Exception) { 0f }
                val fraction = (kotlin.math.abs(off) / widthPx).coerceIn(0f, 1f)
                // Farbe wird bis zur Schwelle immer kräftiger, danach voll gesättigt
                val ramp = (fraction / SWIPE_THRESHOLD).coerceIn(0f, 1f)
                val reached = fraction >= SWIPE_THRESHOLD
                // Farbwelt je nach Aktion: Löschen rot, alles andere in Primärfarbe
                // (Schema vorab lesen: in der lokalen Funktion ist kein
                // Composable-Aufruf wie MaterialTheme.colorScheme erlaubt)
                val scheme = MaterialTheme.colorScheme
                fun swipeColors(spec: SwipeSpec): Pair<Color, Color> = if (spec.destructive) {
                    val bg = if (reached) scheme.error
                    else scheme.errorContainer.copy(alpha = ramp)
                    val fg = if (reached) scheme.onError
                    else scheme.onErrorContainer.copy(alpha = 0.4f + 0.6f * ramp)
                    bg to fg
                } else {
                    val bg = if (reached) scheme.primary
                    else scheme.primaryContainer.copy(alpha = ramp)
                    val fg = if (reached) scheme.onPrimary
                    else scheme.onPrimaryContainer.copy(alpha = 0.4f + 0.6f * ramp)
                    bg to fg
                }
                when (dismissState.dismissDirection) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        val (bg, fg) = swipeColors(rightSpec)
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bg)
                                .padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(rightSpec.icon, contentDescription = null, tint = fg)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                stringResource(rightSpec.labelRes),
                                color = fg,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        val (bg, fg) = swipeColors(leftSpec)
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bg)
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(leftSpec.labelRes),
                                color = fg,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.width(12.dp))
                            Icon(
                                leftSpec.icon,
                                contentDescription = null,
                                tint = fg
                            )
                        }
                    }
                    else -> {}
                }
            }
        ) {
            MailRow(mail, selected, false, onClick, onLongClick, threadCount = threadCount)
        }
    }
}

/** Kartenform der Mail-Einträge — auch fürs Clipping der Wisch-Hintergründe. */
private val MailCardShape = RoundedCornerShape(16.dp)

/** Kachelform der Block-Ansicht (etwas runder als die Listen-Karten). */
private val MailBlockShape = RoundedCornerShape(18.dp)

/** Symbol für einen Ordner im Ordner-Menü. */
private fun folderIcon(f: MailRepository.MailFolder) = when (f) {
    MailRepository.MailFolder.INBOX -> Icons.Filled.Inbox
    MailRepository.MailFolder.SENT -> Icons.AutoMirrored.Filled.Send
    MailRepository.MailFolder.DRAFTS -> Icons.Filled.Drafts
    MailRepository.MailFolder.ARCHIVE -> Icons.Filled.Archive
    MailRepository.MailFolder.TRASH -> Icons.Filled.Delete
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun MailRow(
    mail: MailMessage,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    threadCount: Int? = null
) {
    val scheme = MaterialTheme.colorScheme
    // Schlichtes Design (Einstellungen → Aussehen): keine Verläufe, Zeilen
    // im Grundton des Bildschirms — DECKEND, nicht transparent, damit die
    // Wischgesten-Aktionsfläche darunter nicht durchscheint; nur die
    // Auswahl bleibt eingefärbt
    val plain by Prefs.plainDesignFlow.collectAsState()
    // Gleiche Optik wie die Kacheln: sanfter Verlauf gibt den Zeilen Tiefe.
    // Im Hellmodus liegen die Flächentöne nah beieinander — dort kräftigere
    // Endpunkte wählen, sonst ist der Verlauf unsichtbar.
    val isLight = scheme.surface.luminance() > 0.5f
    val bgBrush = when {
        selected -> Brush.verticalGradient(
            listOf(scheme.primaryContainer, scheme.primaryContainer)
        )
        // Ungelesene behalten IMMER den gewohnten farbigen Verlauf —
        // auch im schlichten Design
        !mail.seen -> Brush.verticalGradient(
            listOf(
                scheme.secondaryContainer.copy(alpha = if (isLight) 0.9f else 0.55f),
                scheme.surfaceContainerLow
            )
        )
        plain -> SolidColor(scheme.background)
        else -> Brush.verticalGradient(
            listOf(
                if (isLight) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
                scheme.surfaceContainerLowest
            )
        )
    }
    // Beim Antippen federt die Zeile sanft ein (Ripple bleibt erhalten)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        label = "rowPressScale"
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .fillMaxWidth()
            .clip(MailCardShape)
            .background(bgBrush)
            .combinedClickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onLongClick = onLongClick,
                onClick = onClick
            )
    ) {
        // Balken vorne: zeigt nur Ungelesene in Primärfarbe an. Das Postfach
        // einer Mail steht im Sammel-Posteingang „Alle Konten“ als Mini-Badge
        // mit dem Kontonamen rechts unter der Uhrzeit (siehe MailRowContent).
        val colorsVersion by Prefs.accountColorsFlow.collectAsState()
        val unified by MailRepository.unified.collectAsState()
        val accountEmail = mail.account.ifBlank { Prefs.email }
        val accountColor = remember(colorsVersion, accountEmail, unified) {
            if (!unified) null else Prefs.accountColor(accountEmail)?.let { Color(it) }
        }
        // Vergebener Name; ohne ihn die Domain (die volle Adresse wäre für
        // ein Mini-Badge zu lang)
        val accountBadge = remember(colorsVersion, accountEmail, unified) {
            if (!unified) null
            else Prefs.accountName(accountEmail).ifBlank {
                accountEmail.substringAfterLast('@', accountEmail)
            }.takeIf { it.isNotBlank() }
        }
        if (!mail.seen && !selected) {
            // matchParentSize: erst nach dem Inhalt gemessen, damit der Streifen
            // die volle Kartenhöhe bekommt (fillMaxHeight wäre hier unbegrenzt)
            Box(Modifier.matchParentSize()) {
                Box(
                    Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
        MailRowContent(
            mail, selected, selectionMode, threadCount,
            accountBadge = accountBadge, accountColor = accountColor
        )
    }
}

@Composable
private fun MailRowContent(
    mail: MailMessage,
    selected: Boolean,
    selectionMode: Boolean,
    threadCount: Int? = null,
    /** Kontoname fürs Mini-Badge (nur im Sammel-Posteingang gesetzt). */
    accountBadge: String? = null,
    /** Gewählte Konto-Farbe des Badges; ohne Farbe ein neutrales Grau. */
    accountColor: Color? = null
) {
    // Schlichtes Design: kompaktere Zeilen (weniger Innenabstand)
    val plain by Prefs.plainDesignFlow.collectAsState()
    Row(
        // Links knapper als rechts: Das (kleine) Logo rückt an den Rand,
        // damit der Abstand zum Rand nicht größer wirkt als der zum Text
        modifier = Modifier.padding(
            start = 9.dp,
            end = 16.dp,
            top = if (plain) 7.dp else 12.dp,
            bottom = if (plain) 7.dp else 12.dp
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selectionMode && selected) {
            Box(
                modifier = Modifier
                    .size(31.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        } else {
            SenderAvatar(
                name = mail.from,
                address = mail.fromAddress,
                // Logos bewusst klein (30 % kleiner als früher): Sie sollen
                // den Absender kennzeichnen, nicht die Liste dominieren
                size = 31.dp
            )
        }
        Spacer(Modifier.width(15.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = mail.from,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (mail.seen) FontWeight.Normal else FontWeight.Bold,
                    // Ungelesen: Absender in der gewählten Farbe
                    color = if (mail.seen) Color.Unspecified else unreadSenderColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (threadCount != null && threadCount > 1) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            "$threadCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            Text(
                text = mail.subject,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (mail.seen) FontWeight.Normal else FontWeight.Medium,
                color = if (mail.seen) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Vorschau immer als genau eine Zeile rendern, damit alle Karten
            // gleich hoch sind: null = noch nicht geladen (leere Zeile),
            // Leerstring = geladen ohne Text ("Kein Inhalt"), sonst der Text.
            val snip = mail.snippet
            if (featureEnabled(Prefs.Feature.SNIPPETS)) Text(
                text = if (snip != null && snip.isBlank()) {
                    stringResource(R.string.inbox_no_content)
                } else snip.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                fontStyle = if (snip != null && snip.isBlank()) FontStyle.Italic else FontStyle.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Phishing-Wächter: kleines rotes Ausrufezeichen statt Rahmen
                val phishingSet by Prefs.phishingFlow.collectAsState()
                val phishingOn = featureEnabled(Prefs.Feature.PHISHING)
                val phishingWarning = remember(phishingSet, mail.account, mail.uid, phishingOn) {
                    phishingOn && Prefs.phishingKey(mail.account, mail.uid) in phishingSet
                }
                if (phishingWarning) {
                    Icon(
                        Icons.Filled.Error,
                        contentDescription = stringResource(R.string.inbox_phishing_warning),
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(3.dp))
                }
                if (isAnswered(mail)) {
                    Icon(
                        Icons.AutoMirrored.Filled.Reply,
                        contentDescription = stringResource(R.string.inbox_answered_mail),
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(3.dp))
                }
                if (mail.flagged) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = stringResource(R.string.inbox_starred_mail),
                        modifier = Modifier.size(14.dp),
                        tint = StarGold
                    )
                    Spacer(Modifier.width(3.dp))
                }
                if (mail.hasAttachments) {
                    Icon(
                        Icons.Filled.AttachFile,
                        contentDescription = stringResource(R.string.inbox_has_attachment),
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(3.dp))
                }
                Text(
                    text = formatMailDate(mail.date, stringResource(R.string.inbox_time_today)),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (mail.seen) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.primary,
                    fontWeight = if (mail.seen) FontWeight.Normal else FontWeight.Bold
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = formatMailTime(mail.date),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Unter der Uhrzeit: Ungelesen-Punkt und (im Sammel-Posteingang)
            // das Mini-Badge mit dem Kontonamen — nebeneinander, damit die
            // Zeile dadurch nicht höher wird
            if (!mail.seen || accountBadge != null) {
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!mail.seen) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                        )
                    }
                    if (accountBadge != null) {
                        if (!mail.seen) Spacer(Modifier.width(5.dp))
                        AccountBadge(accountBadge, accountColor)
                    }
                }
            }
        }
    }
}

/**
 * Mini-Badge mit dem Kontonamen: zeigt im Sammel-Posteingang, in welchem
 * Postfach eine Mail liegt. Gefüllt in der Konto-Farbe; die Schriftfarbe
 * richtet sich nach deren Helligkeit, damit der Name lesbar bleibt.
 */
@Composable
private fun AccountBadge(name: String, color: Color?) {
    val bg = color ?: MaterialTheme.colorScheme.surfaceContainerHighest
    val fg = when {
        color == null -> MaterialTheme.colorScheme.onSurfaceVariant
        color.luminance() > 0.55f -> Color(0xFF1A1A1A)
        else -> Color.White
    }
    Box(
        modifier = Modifier
            .widthIn(max = 84.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(
            name,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            fontWeight = FontWeight.Medium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatMailDate(millis: Long, todayLabel: String): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { time = Date(millis) }
    val sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    val pattern = when {
        sameDay -> return todayLabel
        now.get(Calendar.YEAR) == then.get(Calendar.YEAR) -> "d. MMM"
        else -> "dd.MM.yy"
    }
    return SimpleDateFormat(pattern, Locale.GERMAN).format(Date(millis))
}

fun formatMailTime(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.GERMAN).format(Date(millis))

/** Eine Zeile der KI-Zusammenfassung: Überschrift oder (antippbarer) Punkt. */
private data class SummaryLine(
    val text: String,
    val isHeader: Boolean,
    val mail: MailMessage?
)

/** Erkennungsmuster für Geldbezug (Zahlungen, Rechnungen, Abbuchungen). */
private val moneyRegex = Regex(
    "zahlung|abbuchung|gebucht|rechnung|mahnung|lastschrift|überweisung|" +
        "abrechnung|beleg|bezahlt|kontoauszug|payment|receipt|invoice|" +
        "\\d+[.,]\\d{2}\\s*(€|eur)",
    RegexOption.IGNORE_CASE
)

/**
 * Sicherheitsnetz nach der KI-Antwort: Zeilen mit Geldbezug, die fälschlich
 * unter „Werbung“ gelandet sind, werden nach WICHTIG verschoben — egal wie
 * die KI entschieden hat. Leere Abschnitte verschwinden dabei.
 */
private fun fixSummaryCategories(lines: List<SummaryLine>): List<SummaryLine> {
    if (lines.isEmpty()) return lines
    class Section(val header: SummaryLine?, val items: MutableList<SummaryLine>)
    val sections = mutableListOf<Section>()
    lines.forEach { l ->
        if (l.isHeader) {
            sections.add(Section(l, mutableListOf()))
        } else {
            if (sections.isEmpty()) sections.add(Section(null, mutableListOf()))
            sections.last().items.add(l)
        }
    }
    fun hasMoney(l: SummaryLine): Boolean {
        val hay = l.text + " " + (l.mail?.subject ?: "") + " " + (l.mail?.snippet ?: "")
        return moneyRegex.containsMatchIn(hay)
    }
    val moved = mutableListOf<SummaryLine>()
    sections.filter { it.header?.text?.contains("WERBUNG", ignoreCase = true) == true }
        .forEach { s ->
            val hits = s.items.filter(::hasMoney)
            moved.addAll(hits)
            s.items.removeAll(hits)
        }
    if (moved.isNotEmpty()) {
        var target = sections.firstOrNull {
            it.header?.text?.contains("WICHTIG", ignoreCase = true) == true
        }
        if (target == null) {
            target = Section(SummaryLine("WICHTIG", true, null), mutableListOf())
            sections.add(0, target)
        }
        target.items.addAll(moved)
    }
    return sections.filter { it.items.isNotEmpty() }
        .flatMap { s -> listOfNotNull(s.header) + s.items }
}

/**
 * Zerlegt die KI-Antwort in Abschnitts-Überschriften und Punkte; Zeilen mit
 * [Nr]-Verweis werden der jeweiligen Mail zugeordnet (→ antippbar).
 */
private fun parseSummary(raw: String, indexed: List<MailMessage>): List<SummaryLine> {
    val refRegex = Regex("^[-•*]?\\s*\\[(\\d+)\\]\\s*[:.\\-–]?\\s*(.*)")
    val out = mutableListOf<SummaryLine>()
    raw.lines().map { it.trim() }.filter { it.isNotBlank() }.forEach { line ->
        val m = refRegex.find(line)
        when {
            m != null -> {
                val idx = m.groupValues[1].toIntOrNull()
                val text = m.groupValues[2].trim().ifBlank { line }
                out += SummaryLine(text, false, idx?.let { indexed.getOrNull(it - 1) })
            }
            line.endsWith(":") && line.length <= 40 -> {
                out += SummaryLine(line.removeSuffix(":").trim(), true, null)
            }
            else -> {
                out += SummaryLine(
                    line.removePrefix("•").removePrefix("-").removePrefix("*").trim(),
                    false,
                    null
                )
            }
        }
    }
    return out
}

/**
 * Block-Ansicht: eine Mail als kompakter, quadratisch anmutender Block im
 * 2-Spalten-Raster. Feste Zeilenzahlen (Betreff 2, Vorschau 1) halten alle
 * Blöcke gleich hoch; das kleine Farbquadrat oben rechts greift das
 * BlockMail-Logo auf und zeigt die Konto-Farbe bzw. Ungelesen-Status.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun MailBlock(
    mail: MailMessage,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    threadCount: Int? = null,
    threadExpanded: Boolean = false,
    inThread: Boolean = false,
    compact: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    // Schlichtes Design: Kacheln ohne Verlauf im Grundton des Bildschirms —
    // DECKEND, nicht transparent, damit die Wischgesten-Aktionsfläche
    // darunter nicht durchscheint; die feine Kontur (siehe borderMod)
    // hält das Raster ablesbar
    val plain by Prefs.plainDesignFlow.collectAsState()
    // Sanfter Verlauf gibt den Kacheln Tiefe; Ungelesene leuchten oben.
    // Im Hellmodus kräftigere Endpunkte, sonst ist der Verlauf unsichtbar.
    val isLight = scheme.surface.luminance() > 0.5f
    val bgBrush = when {
        selected -> Brush.verticalGradient(
            listOf(scheme.primaryContainer, scheme.primaryContainer)
        )
        // Ungelesene behalten IMMER den gewohnten farbigen Verlauf —
        // auch im schlichten Design
        !mail.seen -> Brush.verticalGradient(
            listOf(
                scheme.secondaryContainer.copy(alpha = if (isLight) 0.9f else 0.55f),
                scheme.surfaceContainerLow
            )
        )
        plain -> SolidColor(scheme.background)
        else -> Brush.verticalGradient(
            listOf(
                if (isLight) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
                scheme.surfaceContainerLowest
            )
        )
    }
    // Phishing-Wächter: markierte Mails zeigen ein kleines rotes Ausrufezeichen
    val phishingSet by Prefs.phishingFlow.collectAsState()
    val phishingOn = featureEnabled(Prefs.Feature.PHISHING)
    val phishingWarning = remember(phishingSet, mail.account, mail.uid, phishingOn) {
        phishingOn && Prefs.phishingKey(mail.account, mail.uid) in phishingSet
    }
    val borderMod = when {
        selected -> Modifier.border(1.5.dp, scheme.primary, MailBlockShape)
        // Aufgeklappte Bündel-Kachel deutlich markieren
        threadCount != null && threadCount > 1 && threadExpanded ->
            Modifier.border(1.5.dp, scheme.primary.copy(alpha = 0.6f), MailBlockShape)
        !mail.seen -> Modifier.border(
            1.dp, scheme.primary.copy(alpha = 0.35f), MailBlockShape
        )
        // Mitglieder eines aufgeklappten Bündels dezent einrahmen
        inThread -> Modifier.border(
            1.dp, scheme.secondary.copy(alpha = 0.45f), MailBlockShape
        )
        // Schlicht: feine Kontur ersetzt den Kachel-Hintergrund
        plain -> Modifier.border(0.75.dp, scheme.outlineVariant, MailBlockShape)
        else -> Modifier
    }
    // Konto-Farbe (Mini-Logo) nur im Sammel-Posteingang „Alle Konten“ —
    // im Einzelkonto bleibt der Ungelesen-Fallback in Primärfarbe.
    val colorsVersion by Prefs.accountColorsFlow.collectAsState()
    val unifiedInbox by MailRepository.unified.collectAsState()
    val accountColor = remember(colorsVersion, mail.account, unifiedInbox) {
        if (!unifiedInbox) null
        else Prefs.accountColor(mail.account.ifBlank { Prefs.email })
            ?.let { Color(it) }
    }
    val chipColor = accountColor
        ?: if (!mail.seen && !selected) scheme.primary else null
    // Beim Antippen federt die Kachel sanft ein (Ripple bleibt erhalten)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        label = "blockPressScale"
    )
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .fillMaxWidth()
            .clip(MailBlockShape)
            .background(bgBrush)
            .then(borderMod)
            .combinedClickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onLongClick = onLongClick,
                onClick = onClick
            )
            .padding(if (compact) 10.dp else 14.dp)
    ) {
        // Kompakt-Variante (3 Spalten): kleinere Maße, kein Vorschautext
        val avatarFrame = if (compact) 24.dp else 30.dp
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Fester Rahmen hält alle Kacheln gleich hoch — mit feinem
            // Ring um den Avatar bei ungelesenen Mails
            Box(
                modifier = Modifier.size(avatarFrame),
                contentAlignment = Alignment.Center
            ) {
                when {
                    selectionMode && selected -> Box(
                        modifier = Modifier
                            .size(if (compact) 22.dp else 28.dp)
                            .background(scheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(if (compact) 13.dp else 16.dp),
                            tint = scheme.onPrimary
                        )
                    }
                    !mail.seen -> Box(
                        modifier = Modifier
                            .size(avatarFrame)
                            .border(
                                2.dp,
                                scheme.primary.copy(alpha = 0.55f),
                                RoundedCornerShape(if (compact) 8.dp else 9.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        SenderAvatar(
                            name = mail.from,
                            address = mail.fromAddress,
                            size = if (compact) 18.dp else 24.dp
                        )
                    }
                    else -> SenderAvatar(
                        name = mail.from,
                        address = mail.fromAddress,
                        size = if (compact) 22.dp else 28.dp
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (compact) {
                // Kompakt: Symbole in eigener Mini-Zeile ÜBER dem Datum —
                // in der schmalen Kachel bricht das Datum sonst um und die
                // Kachel wird höher als ihre Nachbarn. Die Zeile wird immer
                // gerendert (feste Höhe), damit alle Kacheln gleich hoch sind.
                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        modifier = Modifier.height(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (phishingWarning) {
                            Icon(
                                Icons.Filled.Error,
                                contentDescription = stringResource(R.string.inbox_phishing_warning),
                                modifier = Modifier.size(12.dp),
                                tint = scheme.error
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        if (isAnswered(mail)) {
                            Icon(
                                Icons.AutoMirrored.Filled.Reply,
                                contentDescription = stringResource(R.string.inbox_answered_mail),
                                modifier = Modifier.size(12.dp),
                                tint = scheme.primary
                            )
                            Spacer(Modifier.width(3.dp))
                        }
                        if (mail.flagged) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = stringResource(R.string.inbox_starred_mail),
                                modifier = Modifier.size(12.dp),
                                tint = StarGold
                            )
                            Spacer(Modifier.width(3.dp))
                        }
                        if (mail.hasAttachments) {
                            Icon(
                                Icons.Filled.AttachFile,
                                contentDescription = stringResource(R.string.inbox_has_attachment),
                                modifier = Modifier.size(12.dp),
                                tint = scheme.primary
                            )
                        }
                        if (chipColor != null) {
                            if (mail.hasAttachments) Spacer(Modifier.width(4.dp))
                            MiniBlocksLogo(chipColor)
                        }
                    }
                    Text(
                        text = formatMailDate(mail.date, stringResource(R.string.inbox_time_today)),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mail.seen) scheme.onSurfaceVariant else scheme.primary,
                        fontWeight = if (mail.seen) FontWeight.Normal else FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = formatMailTime(mail.date),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            } else {
                // Warn- und Anhang-Symbol zwischen Logo und Datum
                if (phishingWarning) {
                    Icon(
                        Icons.Filled.Error,
                        contentDescription = stringResource(R.string.inbox_phishing_warning),
                        modifier = Modifier.size(15.dp),
                        tint = scheme.error
                    )
                    Spacer(Modifier.width(6.dp))
                }
                if (isAnswered(mail)) {
                    Icon(
                        Icons.AutoMirrored.Filled.Reply,
                        contentDescription = stringResource(R.string.inbox_answered_mail),
                        modifier = Modifier.size(15.dp),
                        tint = scheme.primary
                    )
                    Spacer(Modifier.width(6.dp))
                }
                if (mail.flagged) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = stringResource(R.string.inbox_starred_mail),
                        modifier = Modifier.size(15.dp),
                        tint = StarGold
                    )
                    Spacer(Modifier.width(6.dp))
                }
                if (mail.hasAttachments) {
                    Icon(
                        Icons.Filled.AttachFile,
                        contentDescription = stringResource(R.string.inbox_has_attachment),
                        modifier = Modifier.size(15.dp),
                        tint = scheme.primary
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (chipColor != null) {
                            MiniBlocksLogo(chipColor)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = formatMailDate(mail.date, stringResource(R.string.inbox_time_today)),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (mail.seen) scheme.onSurfaceVariant else scheme.primary,
                            fontWeight = if (mail.seen) FontWeight.Normal else FontWeight.Bold
                        )
                    }
                    Text(
                        text = formatMailTime(mail.date),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Zugehörigkeits-Pfeil: markiert Mails eines aufgeklappten Bündels
            if (inThread) {
                Icon(
                    Icons.Filled.SubdirectoryArrowRight,
                    contentDescription = stringResource(R.string.inbox_thread_part),
                    modifier = Modifier.size(14.dp),
                    tint = scheme.secondary
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = mail.from,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (mail.seen) FontWeight.Medium else FontWeight.SemiBold,
                color = if (mail.seen) Color.Unspecified else unreadSenderColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (threadCount != null && threadCount > 1) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(scheme.secondaryContainer)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        "$threadCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSecondaryContainer
                    )
                }
                Spacer(Modifier.width(3.dp))
                Icon(
                    if (threadExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (threadExpanded) {
                        stringResource(R.string.inbox_thread_collapse)
                    } else {
                        stringResource(R.string.inbox_thread_expand)
                    },
                    modifier = Modifier.size(16.dp),
                    tint = scheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = mail.subject,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (mail.seen) FontWeight.Normal else FontWeight.Medium,
            color = if (mail.seen) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (!compact && featureEnabled(Prefs.Feature.SNIPPETS)) {
            Spacer(Modifier.height(4.dp))
            // Vorschau über drei Zeilen: nutzt die Blockhöhe voll aus; feste
            // Zeilenzahl hält alle Blöcke weiterhin gleich hoch
            val snip = mail.snippet
            Text(
                text = if (snip != null && snip.isBlank()) {
                    stringResource(R.string.inbox_no_content)
                } else snip.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                fontStyle = if (snip != null && snip.isBlank()) FontStyle.Italic else FontStyle.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                minLines = 3,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Mini-Ausgabe des BlockMail-Logos: vier kleine Blöcke mit Lücken in der
 * Konto- bzw. Akzentfarbe; unterschiedliche Deckkraft macht es lebendig.
 */
@Composable
private fun MiniBlocksLogo(color: Color, modifier: Modifier = Modifier) {
    val alphas = listOf(1f, 0.7f, 0.45f, 0.85f)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
        listOf(0, 2).forEach { rowStart ->
            Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                (rowStart..rowStart + 1).forEach { i ->
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(color.copy(alpha = alphas[i]))
                    )
                }
            }
        }
    }
}

/** Wischbarer Block: gleiche Aktionen wie in der Liste, Hintergrund nur mit Symbol. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableMailBlock(
    mail: MailMessage,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    selected: Boolean,
    selectionMode: Boolean,
    rightSpec: SwipeSpec,
    leftSpec: SwipeSpec,
    modifier: Modifier = Modifier,
    inThread: Boolean = false,
    compact: Boolean = false,
    threadCount: Int? = null,
    threadExpanded: Boolean = false
) {
    // Im Auswahlmodus keine Wischgesten – nur antippen/lange drücken
    if (selectionMode) {
        MailBlock(
            mail, selected, true, onClick, onLongClick, modifier,
            inThread = inThread, compact = compact,
            threadCount = threadCount, threadExpanded = threadExpanded
        )
        return
    }
    androidx.compose.foundation.layout.BoxWithConstraints(modifier = modifier) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
        val buzzContext = LocalContext.current.applicationContext
        // Gleiches Muster wie SwipeableMailRow: Aktion direkt in
        // confirmValueChange auslösen, Block schnappt von selbst zurück
        val currentRight = androidx.compose.runtime.rememberUpdatedState(rightSpec)
        val currentLeft = androidx.compose.runtime.rememberUpdatedState(leftSpec)
        val triggered = remember(mail.uid) { mutableStateOf(false) }
        // Die Aktion darf NUR auslösen, wenn beim Loslassen wirklich die
        // Schwelle überschritten ist — dieselbe, an der es vibriert. Die
        // Komponente meldet das Ziel sonst auch bei bloßer Geschwindigkeit:
        // Ein kurzer Schnipser über wenige Pixel löste die Aktion aus, ohne
        // dass die Schwelle (und damit die Vibration) je erreicht wurde.
        // Der Halter ist nötig, weil confirmValueChange die Wischstrecke des
        // Zustands braucht, der gerade erst erzeugt wird.
        val stateHolder = remember(mail.uid) { arrayOfNulls<SwipeToDismissBoxState>(1) }
        val currentWidth = androidx.compose.runtime.rememberUpdatedState(widthPx)
        val swipedFarEnough: (Boolean) -> Boolean = { toEnd ->
            val off = try {
                stateHolder[0]?.requireOffset() ?: 0f
            } catch (e: Exception) {
                0f
            }
            (if (toEnd) off else -off) / currentWidth.value >= SWIPE_THRESHOLD
        }
        val dismissState = remember(mail.uid) {
            SwipeToDismissBoxState(
                initialValue = SwipeToDismissBoxValue.Settled,
                density = density,
                confirmValueChange = { value ->
                    when (value) {
                        SwipeToDismissBoxValue.StartToEnd -> {
                            if (!triggered.value && swipedFarEnough(true)) {
                                triggered.value = true
                                currentRight.value.onTrigger()
                            }
                            false
                        }
                        SwipeToDismissBoxValue.EndToStart -> {
                            if (!triggered.value && swipedFarEnough(false)) {
                                triggered.value = true
                                currentLeft.value.onTrigger()
                            }
                            false
                        }
                        else -> true
                    }
                },
                positionalThreshold = { totalDistance -> totalDistance * SWIPE_THRESHOLD }
            ).also { stateHolder[0] = it }
        }

        var thresholdReached by remember { mutableStateOf(false) }
        LaunchedEffect(dismissState, widthPx) {
            androidx.compose.runtime.snapshotFlow {
                val off = try { dismissState.requireOffset() } catch (e: Exception) { 0f }
                kotlin.math.abs(off) / widthPx
            }.collect { fraction ->
                if (fraction >= SWIPE_THRESHOLD && !thresholdReached) {
                    thresholdReached = true
                    swipeThresholdBuzz(buzzContext) {
                        haptics.performHapticFeedback(
                            androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                        )
                    }
                } else if (fraction < SWIPE_THRESHOLD - 0.04f && thresholdReached) {
                    thresholdReached = false
                }
                if (fraction < 0.05f) triggered.value = false
            }
        }

        SwipeToDismissBox(
            state = dismissState,
            modifier = Modifier.clip(MailBlockShape),
            enableDismissFromStartToEnd = rightSpec.enabled,
            enableDismissFromEndToStart = leftSpec.enabled,
            backgroundContent = {
                val off = try { dismissState.requireOffset() } catch (e: Exception) { 0f }
                val fraction = (kotlin.math.abs(off) / widthPx).coerceIn(0f, 1f)
                val ramp = (fraction / SWIPE_THRESHOLD).coerceIn(0f, 1f)
                val reached = fraction >= SWIPE_THRESHOLD
                val scheme = MaterialTheme.colorScheme
                fun swipeColors(spec: SwipeSpec): Pair<Color, Color> = if (spec.destructive) {
                    val bg = if (reached) scheme.error
                    else scheme.errorContainer.copy(alpha = ramp)
                    val fg = if (reached) scheme.onError
                    else scheme.onErrorContainer.copy(alpha = 0.4f + 0.6f * ramp)
                    bg to fg
                } else {
                    val bg = if (reached) scheme.primary
                    else scheme.primaryContainer.copy(alpha = ramp)
                    val fg = if (reached) scheme.onPrimary
                    else scheme.onPrimaryContainer.copy(alpha = 0.4f + 0.6f * ramp)
                    bg to fg
                }
                // Symbol + Aktionstext (wortweise untereinander — in der
                // schmalen Kachel ist nebeneinander kein Platz)
                @Composable
                fun blockSwipeContent(spec: SwipeSpec, fg: Color, end: Boolean) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = if (end) Alignment.End else Alignment.Start,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val specLabel = stringResource(spec.labelRes)
                        Icon(spec.icon, contentDescription = specLabel, tint = fg)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            specLabel.replace(' ', '\n'),
                            color = fg,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                lineHeight = 12.sp
                            ),
                            textAlign = if (end) androidx.compose.ui.text.style.TextAlign.End
                            else androidx.compose.ui.text.style.TextAlign.Start,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                when (dismissState.dismissDirection) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        val (bg, fg) = swipeColors(rightSpec)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bg)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            blockSwipeContent(rightSpec, fg, end = false)
                        }
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        val (bg, fg) = swipeColors(leftSpec)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bg)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            blockSwipeContent(leftSpec, fg, end = true)
                        }
                    }
                    else -> {}
                }
            }
        ) {
            MailBlock(
                mail, selected, false, onClick, onLongClick,
                inThread = inThread, compact = compact,
                threadCount = threadCount, threadExpanded = threadExpanded
            )
        }
    }
}
