package com.jakober.klarmail.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONObject

object Prefs {

    private lateinit var sp: SharedPreferences

    val colorSchemeFlow = MutableStateFlow("klarmail")
    val customColorFlow = MutableStateFlow(0xFFEE5F0F.toInt())
    val darkModeFlow = MutableStateFlow("dark")
    val conversationViewFlow = MutableStateFlow(false)
    val inboxLayoutFlow = MutableStateFlow("blocks")
    val aiEngineFlow = MutableStateFlow("auto")
    val swipeLeftFlow = MutableStateFlow("delete")
    val swipeRightFlow = MutableStateFlow("read")
    val devModeFlow = MutableStateFlow(false)
    val pushModeFlow = MutableStateFlow("push")

    /** Aktions-Knöpfe der Mail-Benachrichtigung (Android zeigt max. 3). */
    val notifActionsFlow = MutableStateFlow(listOf("reply", "read", "delete"))

    /** Automatisch gespeicherte Entwürfe (neueste zuerst). */
    val draftsFlow = MutableStateFlow<List<Draft>>(emptyList())

    /** Vom Phishing-Wächter markierte Mails ("konto:uid"). */
    val phishingFlow = MutableStateFlow<Set<String>>(emptySet())

    /**
     * Abschaltbare Funktionen (Einstellungen → Funktionen). Alle sind
     * standardmäßig an; gespeichert wird je Funktion ein Schalter.
     */
    enum class Feature(val key: String) {
        AI("feat_ai"),
        PHISHING("feat_phishing"),
        SNIPPETS("feat_snippets"),
        PREFETCH("feat_prefetch"),
        AUTO_READ("feat_auto_read"),
        UNDO("feat_undo"),
        SWIPE_HAPTIC("feat_swipe_haptic"),
        BADGE("feat_badge"),
        SEND_LATER("feat_send_later"),
        SNOOZE("feat_snooze"),
        ATTACHMENTS("feat_attachments"),
        STATS("feat_stats"),
        PDF("feat_pdf")
    }

    /** Die ABGESCHALTETEN Funktionen — leer heißt: alles an. */
    val featuresOffFlow = MutableStateFlow<Set<Feature>>(emptySet())

    /** Ist die Funktion eingeschaltet? (Für Dienste und Hintergrund-Code.) */
    fun featureOn(f: Feature): Boolean = sp.getBoolean(f.key, true)

    fun setFeature(f: Feature, on: Boolean) {
        sp.edit().putBoolean(f.key, on).apply()
        featuresOffFlow.value = loadFeaturesOff()
    }

    private fun loadFeaturesOff(): Set<Feature> =
        Feature.values().filter { !sp.getBoolean(it.key, true) }.toSet()

    /** Antwort-Radar aktiv? */
    val radarFlow = MutableStateFlow(true)

    /** Fokus-Blöcke im Posteingang aktiv? */
    val focusModeFlow = MutableStateFlow(false)

    /** Lokalen Suchindex automatisch im Hintergrund aufbauen? */
    val indexEnabledFlow = MutableStateFlow(true)

    /** Zeitraum des Suchindex in Jahren (0 = alles indexieren). */
    val indexYearsFlow = MutableStateFlow(1)

    /** Schlichtes Design: Mail-Zeilen/-Kacheln ohne farbige Verläufe. */
    val plainDesignFlow = MutableStateFlow(true)

    /** Wie stark die gewählte Farbe die Flächen tönt: "off", "soft", "strong". */
    val colorIntensityFlow = MutableStateFlow("soft")

    /** Darstellung der Absender-Logos: "color", "muted", "gray", "off". */
    val logoStyleFlow = MutableStateFlow("color")

    /** Schriftgröße der App in Prozent (80–120, Standard 100). */
    val fontScaleFlow = MutableStateFlow(100)

    /** Hinweiskarte zu BlockMail Pro im Posteingang zeigen? */
    val proAdFlow = MutableStateFlow(true)

    /** Änderungszähler der Konto-Farben (löst Neuzeichnen der Listen aus). */
    val accountColorsFlow = MutableStateFlow(0)

    /** Adresse des aktiven Kontos — die Oberfläche zeigt damit an, in
     *  welchem Postfach man sich gerade befindet (Kontowechsel live). */
    val activeEmailFlow = MutableStateFlow("")

    /** Änderungszähler der ausgeblendeten Ordner je Konto. */
    val hiddenFoldersFlow = MutableStateFlow(0)

    /** Stumm geschaltete Absender: als gelesen markieren, keine Benachrichtigung. */
    val mutedFlow = MutableStateFlow<Set<String>>(emptySet())

    /** Blockierte Absender: nach Ankunft direkt löschen, keine Benachrichtigung. */
    val blockedFlow = MutableStateFlow<Set<String>>(emptySet())

    /** VIP-Absender: bei „Nur VIP benachrichtigen“ die einzigen mit Benachrichtigung. */
    val vipFlow = MutableStateFlow<Set<String>>(emptySet())
    val vipOnlyFlow = MutableStateFlow(false)

    fun init(context: Context) {
        if (::sp.isInitialized) return
        sp = try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "klarmail_secure",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            // Fallback, falls das Keystore-Backend auf dem Gerät nicht verfügbar ist
            context.getSharedPreferences("klarmail_prefs", Context.MODE_PRIVATE)
        }
        colorSchemeFlow.value = colorScheme
        customColorFlow.value = customColor
        darkModeFlow.value = darkMode
        snoozedFlow.value = snoozes().map { it.uid }.toSet()
        conversationViewFlow.value = conversationView
        inboxLayoutFlow.value = inboxLayout
        aiEngineFlow.value = aiEngine
        swipeLeftFlow.value = swipeLeftAction
        swipeRightFlow.value = swipeRightAction
        devModeFlow.value = devMode
        pushModeFlow.value = pushMode
        activeEmailFlow.value = email
        // Aktives Konto in der Kontenliste sichern (für den Konten-Wechsler)
        snapshotActiveAccount()
        mutedFlow.value = loadSet("muted_senders")
        blockedFlow.value = loadSet("blocked_senders")
        vipFlow.value = loadSet("vip_senders")
        vipOnlyFlow.value = vipOnlyNotifications
        notifActionsFlow.value = notifActions
        draftsFlow.value = drafts()
        phishingFlow.value = loadSet("phishing_mails")
        radarFlow.value = radarEnabled
        focusModeFlow.value = focusMode
        indexEnabledFlow.value = indexEnabled
        indexYearsFlow.value = indexYears
        plainDesignFlow.value = plainDesign
        colorIntensityFlow.value = colorIntensity
        logoStyleFlow.value = logoStyle
        fontScaleFlow.value = fontScalePercent
        proAdFlow.value = proAdEnabled
        featuresOffFlow.value = loadFeaturesOff()
    }

    // ---- Backup & Umzug: Einstellungen als JSON sichern/wiederherstellen ----
    // Bewusst OHNE Zugangsdaten (Passwörter, Tokens, API-Schlüssel, Konten).

    private val backupKeys = setOf(
        "color_scheme", "custom_color", "dark_mode", "inbox_layout", "plain_design",
        "color_intensity", "logo_style",
        "font_scale",
        "conversation_view", "swipe_left", "swipe_right", "signature",
        "mail_templates", "muted_senders", "blocked_senders", "vip_senders",
        "vip_only_notif", "notif_actions", "push_mode", "default_send_account",
        "ai_engine", "known_recipients"
    ) + Feature.values().map { it.key }
    private val backupPrefixes = listOf("account_color_", "account_name_", "hidden_folders_")

    fun exportSettingsJson(): String {
        val values = JSONObject()
        sp.all.forEach { (k, v) ->
            if (k in backupKeys || backupPrefixes.any { k.startsWith(it) }) {
                val o = JSONObject()
                when (v) {
                    is String -> { o.put("t", "s"); o.put("v", v) }
                    is Boolean -> { o.put("t", "b"); o.put("v", v) }
                    is Int -> { o.put("t", "i"); o.put("v", v) }
                    is Long -> { o.put("t", "l"); o.put("v", v) }
                    else -> return@forEach
                }
                values.put(k, o)
            }
        }
        return JSONObject().apply {
            put("app", "BlockMail")
            put("backupVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("values", values)
        }.toString(2)
    }

    /** Spielt eine Sicherung ein und liefert die Zahl übernommener Einstellungen. */
    fun importSettingsJson(json: String): Int {
        val root = JSONObject(json)
        if (root.optString("app") != "BlockMail") {
            throw IllegalArgumentException("Das ist keine BlockMail-Sicherungsdatei")
        }
        val values = root.getJSONObject("values")
        val ed = sp.edit()
        var count = 0
        values.keys().forEach { k ->
            // Nur bekannte Einstellungs-Schlüssel übernehmen — niemals Zugangsdaten
            if (k !in backupKeys && backupPrefixes.none { k.startsWith(it) }) return@forEach
            val o = values.optJSONObject(k) ?: return@forEach
            when (o.optString("t")) {
                "s" -> ed.putString(k, o.optString("v"))
                "b" -> ed.putBoolean(k, o.optBoolean("v"))
                "i" -> ed.putInt(k, o.optInt("v"))
                "l" -> ed.putLong(k, o.optLong("v"))
                else -> return@forEach
            }
            count++
        }
        ed.apply()
        refreshFlowsAfterImport()
        return count
    }

    private fun refreshFlowsAfterImport() {
        colorSchemeFlow.value = colorScheme
        customColorFlow.value = customColor
        darkModeFlow.value = darkMode
        conversationViewFlow.value = conversationView
        inboxLayoutFlow.value = inboxLayout
        aiEngineFlow.value = aiEngine
        swipeLeftFlow.value = swipeLeftAction
        swipeRightFlow.value = swipeRightAction
        pushModeFlow.value = pushMode
        mutedFlow.value = loadSet("muted_senders")
        blockedFlow.value = loadSet("blocked_senders")
        vipFlow.value = loadSet("vip_senders")
        vipOnlyFlow.value = vipOnlyNotifications
        notifActionsFlow.value = notifActions
        accountColorsFlow.value++
        hiddenFoldersFlow.value++
        plainDesignFlow.value = plainDesign
        colorIntensityFlow.value = colorIntensity
        logoStyleFlow.value = logoStyle
        fontScaleFlow.value = fontScalePercent
        featuresOffFlow.value = loadFeaturesOff()
    }

    private fun loadSet(key: String): Set<String> = try {
        val a = org.json.JSONArray(sp.getString(key, "[]") ?: "[]")
        (0 until a.length()).map { a.getString(it).lowercase() }.toSet()
    } catch (e: Exception) {
        emptySet()
    }

    private fun saveSet(key: String, set: Set<String>) {
        sp.edit().putString(key, org.json.JSONArray(set.toList()).toString()).apply()
    }

    fun addMuted(address: String) {
        val key = address.trim().lowercase()
        if (key.isBlank() || !key.contains("@")) return
        val set = mutedFlow.value + key
        saveSet("muted_senders", set); mutedFlow.value = set
    }

    fun removeMuted(address: String) {
        val set = mutedFlow.value - address.trim().lowercase()
        saveSet("muted_senders", set); mutedFlow.value = set
    }

    fun addBlocked(address: String) {
        val key = address.trim().lowercase()
        if (key.isBlank() || !key.contains("@")) return
        val set = blockedFlow.value + key
        saveSet("blocked_senders", set); blockedFlow.value = set
    }

    fun removeBlocked(address: String) {
        val set = blockedFlow.value - address.trim().lowercase()
        saveSet("blocked_senders", set); blockedFlow.value = set
    }

    fun isMuted(address: String) = address.trim().lowercase() in mutedFlow.value
    fun isBlocked(address: String) = address.trim().lowercase() in blockedFlow.value

    fun addVip(address: String) {
        val key = address.trim().lowercase()
        if (key.isBlank() || !key.contains("@")) return
        val set = vipFlow.value + key
        saveSet("vip_senders", set); vipFlow.value = set
    }

    fun removeVip(address: String) {
        val set = vipFlow.value - address.trim().lowercase()
        saveSet("vip_senders", set); vipFlow.value = set
    }

    fun isVip(address: String) = address.trim().lowercase() in vipFlow.value

    /** Nur VIP-Absender lösen Benachrichtigungen aus (Rest kommt lautlos an). */
    var vipOnlyNotifications: Boolean
        get() = sp.getBoolean("vip_only_notif", false)
        set(v) {
            sp.edit().putBoolean("vip_only_notif", v).apply()
            vipOnlyFlow.value = v
        }

    /**
     * Aktions-Knöpfe der Mail-Benachrichtigung, in fester Reihenfolge
     * (reply/read/archive/delete). Android zeigt höchstens 3 Aktionen an,
     * deshalb werden maximal 3 gespeichert.
     */
    var notifActions: List<String>
        get() = try {
            val a = org.json.JSONArray(
                sp.getString("notif_actions", null) ?: """["reply","read","delete"]"""
            )
            (0 until a.length()).map { a.getString(it) }
                .filter { it in listOf("reply", "read", "archive", "delete") }
                .take(3)
        } catch (e: Exception) {
            listOf("reply", "read", "delete")
        }
        set(v) {
            // Reihenfolge des Nutzers beibehalten (per Drag & Drop änderbar)
            val cleaned = v
                .filter { it in listOf("reply", "read", "archive", "delete") }
                .distinct()
                .take(3)
            sp.edit().putString("notif_actions", org.json.JSONArray(cleaned).toString()).apply()
            notifActionsFlow.value = cleaned
        }

    /**
     * Standard-Absender für NEUE Mails ("" = aktives Konto). Antworten gehen
     * unabhängig davon immer über das Konto, in dem die Mail ankam.
     */
    var defaultSendAccount: String
        get() = sp.getString("default_send_account", "") ?: ""
        set(v) = sp.edit().putString("default_send_account", v.trim()).apply()

    /** Wurde der Willkommens-Bildschirm beim ersten Start bereits gezeigt? */
    var welcomeShown: Boolean
        get() = sp.getBoolean("welcome_shown", false)
        set(v) = sp.edit().putBoolean("welcome_shown", v).apply()

    /** Einführungs-Tour bereits gezeigt? (einmalig nach der Einrichtung) */
    var tourShown: Boolean
        get() = sp.getBoolean("tour_shown", false)
        set(v) = sp.edit().putBoolean("tour_shown", v).apply()

    /**
     * Einmalige Aufräumaktion: Absender-Verknüpfungen, die frühere
     * Versionen im Startbildschirm-Menü hinterlassen haben, entfernen.
     */
    var senderShortcutsCleaned: Boolean
        get() = sp.getBoolean("sender_shortcuts_cleaned", false)
        set(v) = sp.edit().putBoolean("sender_shortcuts_cleaned", v).apply()

    /**
     * Play-Kauf-Token des laufenden „BlockMail Pro“-Abos ("" = kein Abo).
     * Wird an den BlockMail-Server mitgeschickt, damit dieser das Abo bei
     * Google gegenprüfen kann. Bewusst NICHT im Backup (gerätegebunden).
     */
    var purchaseToken: String
        get() = sp.getString("purchase_token", "") ?: ""
        set(v) = sp.edit().putString("purchase_token", v).apply()

    /**
     * Gebuchter Basis-Tarif des laufenden Abos ("" = kein Abo), also
     * [com.jakober.klarmail.data.BillingManager.BASE_PLAN_PRO] oder
     * [com.jakober.klarmail.data.BillingManager.BASE_PLAN_PLUS]. Nur für die
     * Anzeige; verbindlich ist immer die Auskunft des BlockMail-Servers.
     */
    var proPlan: String
        get() = sp.getString("pro_plan", "") ?: ""
        set(v) = sp.edit().putString("pro_plan", v).apply()

    /**
     * Wann Google Play das Abo zuletzt bestätigt hat. Bleibt die
     * Bestätigung zu lange aus (siehe BillingManager.VERIFY_GRACE_MS),
     * erlischt Pro — sonst liefe ein längst abgelaufenes Abo einfach
     * weiter, nur weil die Abfrage scheitert.
     */
    var proVerifiedAt: Long
        get() = sp.getLong("pro_verified_at", 0L)
        set(v) = sp.edit().putLong("pro_verified_at", v).apply()

    /**
     * Kauf-Token, den Play (oder der Server) als ungültig abgelehnt hat.
     * Solange die zwischengespeicherte Kaufliste weiter genau diesen Token
     * als „aktiv“ meldet, wird er nicht mehr geglaubt — sie hinkt nach
     * einem Ablauf gern stundenlang hinterher. Ein anderer Token oder eine
     * leere Kaufliste räumen den Merker wieder ab; zur Sicherheit läuft er
     * zusätzlich nach 48 Stunden ab (siehe BillingManager).
     */
    var deadPurchaseToken: String
        get() = sp.getString("dead_purchase_token", "") ?: ""
        set(v) = sp.edit().putString("dead_purchase_token", v).apply()

    var deadPurchaseTokenAt: Long
        get() = sp.getLong("dead_purchase_token_at", 0L)
        set(v) = sp.edit().putLong("dead_purchase_token_at", v).apply()

    /**
     * Auf dem Gerät mitgezählte KI-Anfragen des laufenden Monats. Damit
     * kennt die App das Kontingent auch ohne Server-Auskunft (siehe
     * [com.jakober.klarmail.data.AiQuota]) — meldet der Server einen Stand,
     * gewinnt dieser.
     */
    var aiUsedLocal: Int
        get() = sp.getInt("ai_used_local", 0)
        set(v) = sp.edit().putInt("ai_used_local", v.coerceAtLeast(0)).apply()

    /** Monat, auf den sich [aiUsedLocal] bezieht (Format "yyyy-MM"). */
    var aiQuotaPeriod: String
        get() = sp.getString("ai_quota_period", "") ?: ""
        set(v) = sp.edit().putString("ai_quota_period", v).apply()

    var email: String
        get() = sp.getString("email", "") ?: ""
        set(v) {
            sp.edit().putString("email", v.trim()).apply()
            activeEmailFlow.value = v.trim()
        }

    var appPassword: String
        get() = sp.getString("app_password", "") ?: ""
        set(v) = sp.edit().putString("app_password", v.replace(" ", "")).apply()

    /** Eigener Claude-API-Schlüssel (Altbestand): wird derzeit nicht mehr
     *  genutzt — die KI läuft ausschließlich über den BlockMail-Proxy.
     *  Getter/Setter bleiben für Migration/Altdaten erhalten. */
    var claudeApiKey: String
        get() = sp.getString("claude_key", "") ?: ""
        set(v) = sp.edit().putString("claude_key", v.trim()).apply()

    /**
     * Installations-Token: wird beim ersten Zugriff als zufällige UUID
     * erzeugt und dauerhaft gespeichert. Dient als Bearer-Token beim
     * KI-Proxy des App-Betreibers (blockwerk-orange.de/blockmail) und wird
     * später durch das Play-Abo-Token ersetzt.
     */
    val installToken: String
        get() {
            val existing = sp.getString("install_token", null)
            if (!existing.isNullOrBlank()) return existing
            val token = java.util.UUID.randomUUID().toString()
            sp.edit().putString("install_token", token).apply()
            return token
        }

    /** "oauth" = Google-Anmeldung, "password" = App-Passwort */
    var authMethod: String
        get() = sp.getString("auth_method", "password") ?: "password"
        set(v) = sp.edit().putString("auth_method", v).apply()

    var refreshToken: String
        get() = sp.getString("g_refresh_token", "") ?: ""
        set(v) = sp.edit().putString("g_refresh_token", v).apply()

    var accessToken: String
        get() = sp.getString("g_access_token", "") ?: ""
        set(v) = sp.edit().putString("g_access_token", v).apply()

    var accessTokenExpiry: Long
        get() = sp.getLong("g_access_token_expiry", 0L)
        set(v) = sp.edit().putLong("g_access_token_expiry", v).apply()

    /** Bekannte Empfänger (Adresse → Anzeigename) für Vorschläge beim Verfassen. */
    fun knownRecipients(): Map<String, String> = try {
        val o = JSONObject(sp.getString("known_recipients", "{}") ?: "{}")
        o.keys().asSequence().associateWith { o.optString(it) }
    } catch (e: Exception) {
        emptyMap()
    }

    fun addKnownRecipients(entries: List<Pair<String, String>>) {
        if (entries.isEmpty()) return
        try {
            val o = JSONObject(sp.getString("known_recipients", "{}") ?: "{}")
            entries.forEach { (address, name) ->
                val key = address.trim().lowercase()
                if (key.isNotBlank() && key.contains("@")) {
                    val existing = o.optString(key)
                    o.put(key, name.ifBlank { existing })
                }
            }
            sp.edit().putString("known_recipients", o.toString()).apply()
        } catch (e: Exception) {
        }
    }

    fun removeKnownRecipient(address: String) {
        try {
            val o = JSONObject(sp.getString("known_recipients", "{}") ?: "{}")
            o.remove(address.trim().lowercase())
            sp.edit().putString("known_recipients", o.toString()).apply()
        } catch (e: Exception) {
        }
    }

    /** Lokaler Suchindex: automatisch im Hintergrund indexieren? Standard: an. */
    var indexEnabled: Boolean
        get() = sp.getBoolean("index_enabled", true)
        set(v) {
            sp.edit().putBoolean("index_enabled", v).apply()
            indexEnabledFlow.value = v
        }

    /**
     * Entwickler-Freischaltung: alle Pro-Funktionen dauerhaft an, ohne Abo.
     * Wird über das versteckte Code-Feld in den Einstellungen umgeschaltet
     * (siebenmal auf den Titel „Einstellungen“ tippen).
     */
    var devPro: Boolean
        get() = sp.getBoolean("dev_pro", false)
        set(v) = sp.edit().putBoolean("dev_pro", v).apply()

    /**
     * Der beim Freischalten eingegebene Entwickler-Code (verschlüsselt
     * gespeichert). Wird dem KI-Proxy als "X-Dev-Key" mitgeschickt, damit
     * die Server-KI auch ohne Play-Abo antwortet — der Server prüft nur
     * den SHA-256 des Codes. Im Code der App steht der Klartext nie.
     */
    var devKey: String
        get() = sp.getString("dev_key", "") ?: ""
        set(v) = sp.edit().putString("dev_key", v).apply()

    /** Einmalkauf „PDF-Editor für immer“ vorhanden? (Play ist maßgeblich.) */
    var pdfLifetime: Boolean
        get() = sp.getBoolean("pdf_lifetime", false)
        set(v) = sp.edit().putBoolean("pdf_lifetime", v).apply()

    /**
     * Letztes per KI erstelltes Dokument (Überschrift + Text) — dauerhaft
     * gespeichert, damit „Überarbeiten“ im PDF-erstellen-Dialog auch nach
     * einem App-Neustart angeboten werden kann.
     */
    var aiPdfTitle: String
        get() = sp.getString("ai_pdf_title", "") ?: ""
        set(v) = sp.edit().putString("ai_pdf_title", v).apply()

    var aiPdfBody: String
        get() = sp.getString("ai_pdf_body", "") ?: ""
        set(v) = sp.edit().putString("ai_pdf_body", v).apply()

    // ---- Antwort-Gedächtnis: wann und womit eine Mail beantwortet wurde.
    // Ergänzt das IMAP-\Answered-Kennzeichen um Zeitpunkt und Message-ID
    // der Antwort (fürs "Antwort ansehen" in der Detail-Ansicht). ----

    private var replyCache: JSONObject? = null

    private fun replyObj(): JSONObject {
        replyCache?.let { return it }
        val o = runCatching {
            JSONObject(sp.getString("reply_records", "{}") ?: "{}")
        }.getOrDefault(JSONObject())
        replyCache = o
        return o
    }

    private fun replyKey(account: String, uid: Long): String =
        account.trim().lowercase().ifBlank { email.trim().lowercase() } + ":" + uid

    /** (Zeitpunkt, Message-ID der Antwort) — null, wenn hier nie geantwortet. */
    fun replyRecord(account: String, uid: Long): Pair<Long, String>? {
        val e = replyObj().optJSONObject(replyKey(account, uid)) ?: return null
        return e.optLong("at") to e.optString("mid")
    }

    fun addReplyRecord(account: String, uid: Long, at: Long, messageId: String) {
        val o = replyObj()
        o.put(replyKey(account, uid), JSONObject().put("at", at).put("mid", messageId))
        // Deckel gegen unbegrenztes Wachsen: älteste Einträge verwerfen
        if (o.length() > 400) {
            o.keys().asSequence().toList()
                .sortedBy { o.optJSONObject(it)?.optLong("at") ?: 0L }
                .take(o.length() - 400)
                .forEach { o.remove(it) }
        }
        sp.edit().putString("reply_records", o.toString()).apply()
    }

    /**
     * Ist der automatische Voll-Aufbau des Suchindex (nachts bei WLAN +
     * Laden, siehe IndexBuildWorker) schon einmal durchgelaufen? Wird bei
     * jeder Kontoänderung zurückgesetzt, damit neue Konten nachziehen.
     */
    var indexAutoBuilt: Boolean
        get() = sp.getBoolean("index_auto_built", false)
        set(v) = sp.edit().putBoolean("index_auto_built", v).apply()

    /**
     * Lokaler Suchindex: nur Mails indexieren, die jünger sind als so viele
     * Jahre (0 = keine Zeitgrenze, alles indexieren). Standard: 1 Jahr.
     */
    var indexYears: Int
        get() = sp.getInt("index_years", 1)
        set(v) {
            sp.edit().putInt("index_years", v).apply()
            indexYearsFlow.value = v
        }

    /**
     * Hinweiskarte zu BlockMail Pro im Posteingang. Der Nutzer kann sie
     * dauerhaft abschalten („Nicht mehr anzeigen“) und in den Einstellungen
     * wieder einschalten.
     */
    var proAdEnabled: Boolean
        get() = sp.getBoolean("pro_ad_enabled", true)
        set(v) {
            sp.edit().putBoolean("pro_ad_enabled", v).apply()
            proAdFlow.value = v
        }

    /**
     * Zeitpunkt des allerersten App-Starts (ms). Dient nur dazu, die
     * Pro-Hinweiskarte nicht sofort nach der Installation zu zeigen —
     * erst wer die App eine Weile benutzt hat, versteht überhaupt, wofür
     * die KI gut wäre.
     */
    var firstStartAt: Long
        get() = sp.getLong("first_start_at", 0L)
        set(v) = sp.edit().putLong("first_start_at", v).apply()

    /** Wann die Pro-Hinweiskarte zuletzt weggetippt wurde (ms). */
    var proAdLastShown: Long
        get() = sp.getLong("pro_ad_last", 0L)
        set(v) = sp.edit().putLong("pro_ad_last", v).apply()

    /** Schlichtes Design: keine Verläufe/Hintergründe in den Mail-Listen (Standard: an). */
    var plainDesign: Boolean
        get() = sp.getBoolean("plain_design", true)
        set(v) {
            sp.edit().putBoolean("plain_design", v).apply()
            plainDesignFlow.value = v
        }

    /**
     * Tönung der Flächen (Hintergrund, Suchleiste, Menüs, Dialoge) in der
     * gewählten Farbe: "off" = neutrale Standardtöne wie früher, "soft" =
     * dezent (Standard), "strong" = kräftig.
     */
    var colorIntensity: String
        get() = sp.getString("color_intensity", "soft") ?: "soft"
        set(v) {
            sp.edit().putString("color_intensity", v).apply()
            colorIntensityFlow.value = v
        }

    /**
     * Absender-Logos: "color" = farbig (Standard), "muted" = gedämpft,
     * "gray" = Graustufen, "off" = keine Logos (Buchstaben-Kreis in der
     * gewählten Farbe).
     */
    var logoStyle: String
        get() = sp.getString("logo_style", "color") ?: "color"
        set(v) {
            sp.edit().putString("logo_style", v).apply()
            logoStyleFlow.value = v
        }

    /** Schriftgröße der App in Prozent (80–120, Standard 100). */
    var fontScalePercent: Int
        get() = sp.getInt("font_scale", 100).coerceIn(80, 120)
        set(v) {
            val c = v.coerceIn(80, 120)
            sp.edit().putInt("font_scale", c).apply()
            fontScaleFlow.value = c
        }

    /** Ungelesen-Zähler je Konto (JSON) für die Zahl am App-Symbol. */
    var badgeCounts: String
        get() = sp.getString("badge_counts", "") ?: ""
        set(v) = sp.edit().putString("badge_counts", v).apply()

    /** Höchste bereits per Push verarbeitete Mail-UID (für Lücken-Nachholung). */
    // Pro Konto eigene Merkliste; Schlüsselschema unverändert, damit
    // Bestandswerte nach dem Update weitergelten (keine Doppelmeldungen)
    private fun pushUidKey(accountEmail: String) =
        "last_push_uid_" + accountEmail.trim().lowercase()

    // KEIN Rückfall auf den alten globalen Schlüssel: Der kann die UID eines
    // anderen Kontos enthalten — dann gilt jede neue Mail als "schon gemeldet"
    // und der Push schweigt dauerhaft. Ohne Eintrag (0) wird beim ersten
    // Verbinden still der aktuelle Stand als Ausgangspunkt gemerkt.
    fun lastPushUidFor(accountEmail: String): Long =
        sp.getLong(pushUidKey(accountEmail.ifBlank { email }), 0L)

    fun setLastPushUidFor(accountEmail: String, v: Long) =
        sp.edit().putLong(pushUidKey(accountEmail.ifBlank { email }), v).apply()

    // Mail-Server des aktiven Kontos (Standard: Gmail)
    var imapHost: String
        get() = sp.getString("imap_host", "imap.gmail.com") ?: "imap.gmail.com"
        set(v) = sp.edit().putString("imap_host", v.trim()).apply()

    var imapPort: Int
        get() = sp.getInt("imap_port", 993)
        set(v) = sp.edit().putInt("imap_port", v).apply()

    var smtpHost: String
        get() = sp.getString("smtp_host", "smtp.gmail.com") ?: "smtp.gmail.com"
        set(v) = sp.edit().putString("smtp_host", v.trim()).apply()

    var smtpPort: Int
        get() = sp.getInt("smtp_port", 465)
        set(v) = sp.edit().putInt("smtp_port", v).apply()

    /**
     * Anmeldename beim Mail-Server, falls er von der Mail-Adresse abweicht
     * (manche Anbieter/Firmenpostfächer verlangen z. B. eine Kundennummer
     * oder ein Kürzel). Leer = mit der Mail-Adresse anmelden.
     */
    var loginUser: String
        get() = sp.getString("login_user", "") ?: ""
        set(v) = sp.edit().putString("login_user", v.trim()).apply()

    /** Gespeichertes Mail-Konto (Profil) für den Konten-Wechsler. */
    data class Account(
        val email: String,
        val authMethod: String,
        val appPassword: String,
        val refreshToken: String,
        val imapHost: String = "imap.gmail.com",
        val imapPort: Int = 993,
        val smtpHost: String = "smtp.gmail.com",
        val smtpPort: Int = 465,
        /** Abweichender Anmeldename ("" = Mail-Adresse). */
        val loginUser: String = ""
    ) {
        /** Name, mit dem sich die App beim Server anmeldet. */
        fun loginName(): String = loginUser.ifBlank { email }
    }

    fun accounts(): List<Account> = try {
        val arr = org.json.JSONArray(sp.getString("accounts", "[]") ?: "[]")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Account(
                email = o.optString("email"),
                authMethod = o.optString("authMethod", "password"),
                appPassword = o.optString("appPassword"),
                refreshToken = o.optString("refreshToken"),
                imapHost = o.optString("imapHost", "imap.gmail.com"),
                imapPort = o.optInt("imapPort", 993),
                smtpHost = o.optString("smtpHost", "smtp.gmail.com"),
                smtpPort = o.optInt("smtpPort", 465),
                loginUser = o.optString("loginUser")
            )
        }.filter { it.email.isNotBlank() }
    } catch (e: Exception) {
        emptyList()
    }

    /**
     * Konten, die der Push-Dienst überwacht: alle gespeicherten plus das
     * aktive Konto, falls es (noch) nicht in der Kontenliste steht — die
     * Liste wird erst beim ersten Kontowechsel/-anlegen befüllt.
     */
    fun pushAccounts(): List<Account> {
        val list = accounts()
        if (!isConfigured || email.isBlank()) return list
        val activeInList = list.any { it.email.equals(email, ignoreCase = true) }
        return if (activeInList) list
        else list + Account(
            email, authMethod, appPassword, refreshToken,
            imapHost, imapPort, smtpHost, smtpPort, loginUser
        )
    }

    private fun saveAccounts(list: List<Account>) {
        val arr = org.json.JSONArray()
        list.forEach { a ->
            arr.put(org.json.JSONObject().apply {
                put("email", a.email); put("authMethod", a.authMethod)
                put("appPassword", a.appPassword); put("refreshToken", a.refreshToken)
                put("imapHost", a.imapHost); put("imapPort", a.imapPort)
                put("smtpHost", a.smtpHost); put("smtpPort", a.smtpPort)
                if (a.loginUser.isNotBlank()) put("loginUser", a.loginUser)
            })
        }
        sp.edit().putString("accounts", arr.toString()).apply()
    }

    /** Sichert die aktuellen Zugangsdaten als Konto in der Kontenliste (Upsert). */
    fun snapshotActiveAccount() {
        if (email.isBlank() || !isConfigured) return
        val acc = Account(
            email, authMethod, appPassword, refreshToken,
            imapHost, imapPort, smtpHost, smtpPort, loginUser
        )
        // An ORT UND STELLE ersetzen: Die Reihenfolge der Liste ist die
        // Reihenfolge in Konto-Leiste und Konto-Menü. Früher wurde das Konto
        // herausgenommen und hinten angehängt — bei jedem Kontowechsel
        // sprangen die Konten dadurch an eine andere Position.
        val list = accounts()
        saveAccounts(
            if (list.any { it.email.equals(acc.email, ignoreCase = true) }) {
                list.map { if (it.email.equals(acc.email, ignoreCase = true)) acc else it }
            } else list + acc
        )
        // Kontostand hat sich geaendert: Der naechtliche Voll-Index darf
        // erneut laufen, damit auch dieses Konto die volle Historie bekommt
        indexAutoBuilt = false
    }

    /**
     * Überschreibt die gespeicherten Zugangsdaten EINES Kontos (Bearbeiten
     * in den Einstellungen) — ohne es dafür erst aktivieren zu müssen. Ist
     * es das aktive Konto, ziehen die aktiven Felder mit, sonst würden
     * Liste und laufende Verbindung auseinanderlaufen.
     */
    fun updateAccount(acc: Account) {
        if (acc.email.equals(email, ignoreCase = true)) {
            authMethod = acc.authMethod
            appPassword = acc.appPassword
            imapHost = acc.imapHost
            imapPort = acc.imapPort
            smtpHost = acc.smtpHost
            smtpPort = acc.smtpPort
            loginUser = acc.loginUser
        }
        saveAccounts(
            accounts().map { if (it.email.equals(acc.email, ignoreCase = true)) acc else it }
        )
    }

    /**
     * Verschiebt ein Konto in der Liste um eine Stelle (delta -1 = nach
     * vorn, +1 = nach hinten) — legt die Reihenfolge in Konto-Leiste und
     * Konto-Menü fest.
     */
    fun moveAccount(accountEmail: String, delta: Int) {
        val list = accounts().toMutableList()
        val from = list.indexOfFirst { it.email.equals(accountEmail, ignoreCase = true) }
        val to = from + delta
        if (from < 0 || to < 0 || to >= list.size) return
        val acc = list.removeAt(from)
        list.add(to, acc)
        saveAccounts(list)
    }

    fun removeAccount(accountEmail: String) =
        saveAccounts(accounts().filter { !it.email.equals(accountEmail, ignoreCase = true) })

    /** Aktiviert ein gespeichertes Konto (Zugangsdaten in die aktiven Felder). */
    fun activateAccount(acc: Account) {
        snapshotActiveAccount()
        email = acc.email
        authMethod = acc.authMethod
        appPassword = acc.appPassword
        refreshToken = acc.refreshToken
        imapHost = acc.imapHost
        imapPort = acc.imapPort
        smtpHost = acc.smtpHost
        smtpPort = acc.smtpPort
        loginUser = acc.loginUser
        accessToken = ""
        accessTokenExpiry = 0
        snoozedFlow.value = snoozes().map { it.uid }.toSet()
    }

    /** Dateiname des Posteingangs-Caches für das aktive Konto. */
    fun inboxCacheFileName(): String {
        val safe = email.trim().lowercase().replace(Regex("[^a-z0-9@._-]"), "_")
        return if (safe.isBlank()) "inbox_cache.json" else "inbox_cache_$safe.json"
    }

    /** Zurückgestellte Mail (Snooze): bis wann versteckt + Daten für die Erinnerung. */
    data class Snooze(
        val uid: Long,
        val until: Long,
        val from: String,
        val address: String,
        val subject: String
    )

    /** UIDs aller aktuell zurückgestellten Mails (für die Posteingangs-Filterung). */
    val snoozedFlow = MutableStateFlow<Set<Long>>(emptySet())

    // Pro Konto eigene Snooze-Liste (Fallback auf den alten globalen Schlüssel)
    private fun snoozeKey() = "snoozes_" + email.trim().lowercase()

    fun snoozes(): List<Snooze> = try {
        val arr = org.json.JSONArray(
            sp.getString(snoozeKey(), sp.getString("snoozes", "[]")) ?: "[]"
        )
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Snooze(
                uid = o.getLong("uid"),
                until = o.getLong("until"),
                from = o.optString("from"),
                address = o.optString("address"),
                subject = o.optString("subject")
            )
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun saveSnoozes(list: List<Snooze>) {
        val arr = org.json.JSONArray()
        list.forEach { s ->
            arr.put(org.json.JSONObject().apply {
                put("uid", s.uid); put("until", s.until)
                put("from", s.from); put("address", s.address); put("subject", s.subject)
            })
        }
        sp.edit().putString(snoozeKey(), arr.toString()).apply()
        snoozedFlow.value = list.map { it.uid }.toSet()
    }

    fun addSnooze(s: Snooze) = saveSnoozes(snoozes().filter { it.uid != s.uid } + s)

    fun removeSnooze(uid: Long) = saveSnoozes(snoozes().filter { it.uid != uid })

    /** Geplante Mail in der Ausgangs-Warteschlange. */
    data class ScheduledMail(
        val id: Long,
        val sendAt: Long,
        val to: String,
        val cc: String,
        val bcc: String,
        val subject: String,
        val body: String,
        val html: String?,
        /** Absender-Konto ("" = aktives Konto beim Senden). */
        val account: String = ""
    )

    fun outbox(): List<ScheduledMail> = try {
        val arr = org.json.JSONArray(sp.getString("outbox", "[]") ?: "[]")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ScheduledMail(
                id = o.getLong("id"),
                sendAt = o.getLong("sendAt"),
                to = o.optString("to"),
                cc = o.optString("cc"),
                bcc = o.optString("bcc"),
                subject = o.optString("subject"),
                body = o.optString("body"),
                html = if (o.has("html")) o.getString("html") else null,
                account = o.optString("account")
            )
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun saveOutbox(list: List<ScheduledMail>) {
        val arr = org.json.JSONArray()
        list.forEach { m ->
            arr.put(org.json.JSONObject().apply {
                put("id", m.id); put("sendAt", m.sendAt)
                put("to", m.to); put("cc", m.cc); put("bcc", m.bcc)
                put("subject", m.subject); put("body", m.body)
                m.html?.let { put("html", it) }
                if (m.account.isNotBlank()) put("account", m.account)
            })
        }
        sp.edit().putString("outbox", arr.toString()).apply()
    }

    fun addOutbox(m: ScheduledMail) = saveOutbox(outbox() + m)

    fun removeOutbox(id: Long) = saveOutbox(outbox().filter { it.id != id })

    /** Automatisch gespeicherter Entwurf aus dem Verfassen-Fenster. */
    data class Draft(
        val id: Long,
        val savedAt: Long,
        val to: String,
        val cc: String,
        val bcc: String,
        val subject: String,
        val html: String,
        val account: String = ""
    )

    fun drafts(): List<Draft> = try {
        val arr = org.json.JSONArray(sp.getString("drafts", "[]") ?: "[]")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Draft(
                id = o.getLong("id"),
                savedAt = o.getLong("savedAt"),
                to = o.optString("to"),
                cc = o.optString("cc"),
                bcc = o.optString("bcc"),
                subject = o.optString("subject"),
                html = o.optString("html"),
                account = o.optString("account")
            )
        }.sortedByDescending { it.savedAt }
    } catch (e: Exception) {
        emptyList()
    }

    private fun persistDrafts(list: List<Draft>) {
        val arr = org.json.JSONArray()
        // Neueste zuerst, höchstens 20 Entwürfe aufheben
        list.sortedByDescending { it.savedAt }.take(20).forEach { d ->
            arr.put(org.json.JSONObject().apply {
                put("id", d.id); put("savedAt", d.savedAt)
                put("to", d.to); put("cc", d.cc); put("bcc", d.bcc)
                put("subject", d.subject); put("html", d.html)
                put("account", d.account)
            })
        }
        sp.edit().putString("drafts", arr.toString()).apply()
        draftsFlow.value = drafts()
    }

    fun saveDraft(d: Draft) = persistDrafts(drafts().filter { it.id != d.id } + d)

    fun removeDraft(id: Long) = persistDrafts(drafts().filter { it.id != id })

    // ---- Phishing-Wächter: Markierungen für die Kachel-/Listenansicht ----

    fun phishingKey(account: String, uid: Long) = "${account.trim().lowercase()}:$uid"

    fun markPhishing(account: String, uid: Long, suspicious: Boolean) {
        val key = phishingKey(account, uid)
        val current = phishingFlow.value
        val updated = if (suspicious) current + key else current - key
        if (updated == current) return
        // Liste begrenzen, damit sie nicht endlos wächst
        val capped = if (updated.size > 200) updated.drop(updated.size - 200).toSet() else updated
        saveSet("phishing_mails", capped)
        phishingFlow.value = capped
    }

    fun isPhishing(account: String, uid: Long) =
        phishingKey(account, uid) in phishingFlow.value

    /** Nutzer-Freigabe: „Das ist kein Phishing“ — Warnung dauerhaft entfernen. */
    fun markNotPhishing(account: String, uid: Long) {
        val key = phishingKey(account, uid)
        val set = loadSet("phishing_ok") + key
        val capped = if (set.size > 300) set.drop(set.size - 300).toSet() else set
        saveSet("phishing_ok", capped)
        markPhishing(account, uid, false)
    }

    fun isPhishingCleared(account: String, uid: Long) =
        phishingKey(account, uid) in loadSet("phishing_ok")

    // ---- Antwort-Radar: offene Fragen und ausbleibende Antworten ----

    /** Fokus-Blöcke: Posteingang nach Wichtigkeit gruppieren statt nach Zeit. */
    var focusMode: Boolean
        get() = sp.getBoolean("focus_mode", false)
        set(v) {
            sp.edit().putBoolean("focus_mode", v).apply()
            focusModeFlow.value = v
        }

    /** Antwort-Radar aktiv? Erinnert täglich an Unbeantwortetes. */
    var radarEnabled: Boolean
        get() = sp.getBoolean("radar_enabled", true)
        set(v) {
            sp.edit().putBoolean("radar_enabled", v).apply()
            radarFlow.value = v
        }

    var lastRadarRunDay: String
        get() = sp.getString("last_radar_day", "") ?: ""
        set(v) = sp.edit().putString("last_radar_day", v).apply()

    /** Merkt: auf diese Mail wurde aus der App geantwortet. */
    fun addReplied(account: String, uid: Long) {
        val set = loadSet("replied_mails") + phishingKey(account, uid)
        val capped = if (set.size > 300) set.drop(set.size - 300).toSet() else set
        saveSet("replied_mails", capped)
    }

    fun isReplied(account: String, uid: Long) =
        phishingKey(account, uid) in loadSet("replied_mails")

    /** Gesendete Mails (Empfänger, Betreff, Zeit) für „wartet auf Antwort“. */
    data class SentEntry(val to: String, val subject: String, val at: Long)

    fun sentLog(): List<SentEntry> = try {
        val arr = org.json.JSONArray(sp.getString("sent_log", "[]") ?: "[]")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SentEntry(o.optString("to"), o.optString("subject"), o.optLong("at"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun addSentLog(to: String, subject: String) {
        val key = to.trim().lowercase()
        if (!key.contains("@")) return
        val list = (sentLog() + SentEntry(key, subject, System.currentTimeMillis()))
            .takeLast(50)
        val arr = org.json.JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().apply {
                put("to", e.to); put("subject", e.subject); put("at", e.at)
            })
        }
        sp.edit().putString("sent_log", arr.toString()).apply()
    }

    /** Signatur, die unter neue Mails gesetzt wird (leer = keine). */
    var signature: String
        get() = sp.getString("signature", "") ?: ""
        set(v) = sp.edit().putString("signature", v).apply()

    /** Wiederverwendbare Textvorlagen fürs Verfassen-Fenster (Titel + Text). */
    fun mailTemplates(): List<Pair<String, String>> = try {
        val arr = org.json.JSONArray(sp.getString("mail_templates", "[]") ?: "[]")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            o.optString("title") to o.optString("text")
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun saveMailTemplates(list: List<Pair<String, String>>) {
        val arr = org.json.JSONArray()
        list.forEach { (title, text) ->
            arr.put(org.json.JSONObject().apply { put("title", title); put("text", text) })
        }
        sp.edit().putString("mail_templates", arr.toString()).apply()
    }

    /**
     * Version des Vorschau-Algorithmus. Steigt sie, werden alle gespeicherten
     * Vorschauen einmalig verworfen und aus dem Inhalte-Cache neu aufgebaut.
     */
    var snippetVersion: Int
        get() = sp.getInt("snippet_version", 0)
        set(v) = sp.edit().putInt("snippet_version", v).apply()

    var colorScheme: String
        get() = sp.getString("color_scheme", "klarmail") ?: "klarmail"
        set(v) {
            sp.edit().putString("color_scheme", v).apply()
            colorSchemeFlow.value = v
        }

    /** Frei gewählte Akzentfarbe (ARGB) für das Farbschema „Eigene Farbe“. */
    var customColor: Int
        get() = sp.getInt("custom_color", 0xFFEE5F0F.toInt())
        set(v) {
            sp.edit().putInt("custom_color", v).apply()
            customColorFlow.value = v
        }

    /** Posteingangs-Darstellung: "blocks" (Raster, Standard) oder "list". */
    var inboxLayout: String
        get() = sp.getString("inbox_layout", "blocks") ?: "blocks"
        set(v) {
            sp.edit().putString("inbox_layout", v).apply()
            inboxLayoutFlow.value = v
        }

    /** Posteingang: Mails mit gleichem Betreff als Konversation bündeln. */
    var conversationView: Boolean
        get() = sp.getBoolean("conversation_view", false)
        set(v) {
            sp.edit().putBoolean("conversation_view", v).apply()
            conversationViewFlow.value = v
        }

    /** KI-Wahl: "auto" (Claude wenn Schlüssel da, sonst Geräte-KI), "claude", "gemini". */
    var aiEngine: String
        get() = sp.getString("ai_engine", "auto") ?: "auto"
        set(v) {
            sp.edit().putString("ai_engine", v).apply()
            aiEngineFlow.value = v
        }

    /**
     * Entwicklermodus (7-mal auf die Versionsnummer tippen): zeigt die
     * Google-Anmeldung, die ohne Google-Überprüfung nur für Testnutzer
     * des Entwicklers funktioniert.
     */
    var devMode: Boolean
        get() = sp.getBoolean("dev_mode", false)
        set(v) {
            sp.edit().putBoolean("dev_mode", v).apply()
            devModeFlow.value = v
        }

    /**
     * Benachrichtigungs-Modus: "push" = Dauerverbindung (Echtzeit, mit stiller
     * Dienst-Benachrichtigung), "eco" = Sparmodus (Prüfung alle ~15 Minuten
     * über den Wächter-Worker, ohne Dauer-Benachrichtigung).
     */
    var pushMode: String
        get() = sp.getString("push_mode", "push") ?: "push"
        set(v) {
            sp.edit().putString("push_mode", v).apply()
            pushModeFlow.value = v
        }

    /** Wisch-Aktion nach links: "delete", "archive", "read" oder "snooze". */
    var swipeLeftAction: String
        get() = sp.getString("swipe_left", "delete") ?: "delete"
        set(v) {
            sp.edit().putString("swipe_left", v).apply()
            swipeLeftFlow.value = v
        }

    /** Wisch-Aktion nach rechts: "delete", "archive", "read" oder "snooze". */
    var swipeRightAction: String
        get() = sp.getString("swipe_right", "read") ?: "read"
        set(v) {
            sp.edit().putString("swipe_right", v).apply()
            swipeRightFlow.value = v
        }

    /**
     * Vom Nutzer vergebener Anzeigename eines Kontos ("Privat", "Firma") —
     * leer, wenn keiner vergeben wurde.
     */
    fun accountName(accountEmail: String): String =
        sp.getString("account_name_" + accountEmail.trim().lowercase(), "") ?: ""

    fun setAccountName(accountEmail: String, name: String) {
        val key = "account_name_" + accountEmail.trim().lowercase()
        if (name.isBlank()) sp.edit().remove(key).apply()
        else sp.edit().putString(key, name.trim()).apply()
        // Derselbe Zähler wie bei der Farbe: "Darstellung der Konten geändert"
        accountColorsFlow.value++
    }

    /** Anzeige eines Kontos: der vergebene Name, sonst die Adresse. */
    fun accountLabel(accountEmail: String): String =
        accountName(accountEmail).ifBlank { accountEmail }

    /** Farbe eines Kontos (ARGB) oder null, wenn keine gewählt wurde. */
    fun accountColor(accountEmail: String): Int? {
        val v = sp.getInt("account_color_" + accountEmail.trim().lowercase(), 0)
        return if (v == 0) null else v
    }

    fun setAccountColor(accountEmail: String, color: Int?) {
        val key = "account_color_" + accountEmail.trim().lowercase()
        if (color == null) sp.edit().remove(key).apply()
        else sp.edit().putInt(key, color).apply()
        accountColorsFlow.value++
    }

    /**
     * Im Ordner-Menü ausgeblendete Ordner eines Kontos (MailFolder-Namen,
     * z. B. "ARCHIVE"). Standard: leer — alle Ordner sichtbar wie bisher.
     */
    /**
     * Zusätzlich eingeblendete Server-Ordner je Konto (voller IMAP-Pfad).
     * Standard: leer — nur die Standard-Ordner sind sichtbar.
     */
    fun extraFolders(accountEmail: String): Set<String> = try {
        val a = org.json.JSONArray(
            sp.getString("extra_folders_${accountEmail.lowercase()}", "[]") ?: "[]"
        )
        (0 until a.length()).map { a.getString(it) }.toSet()
    } catch (e: Exception) {
        emptySet()
    }

    fun setExtraFolders(accountEmail: String, folders: Set<String>) {
        sp.edit().putString(
            "extra_folders_${accountEmail.lowercase()}",
            org.json.JSONArray(folders.toList()).toString()
        ).apply()
        hiddenFoldersFlow.value++
    }

    fun hiddenFolders(accountEmail: String): Set<String> = try {
        val a = org.json.JSONArray(
            sp.getString("hidden_folders_" + accountEmail.trim().lowercase(), "[]") ?: "[]"
        )
        (0 until a.length()).map { a.getString(it) }.toSet()
    } catch (e: Exception) {
        emptySet()
    }

    fun setHiddenFolders(accountEmail: String, hidden: Set<String>) {
        sp.edit().putString(
            "hidden_folders_" + accountEmail.trim().lowercase(),
            org.json.JSONArray(hidden.toList()).toString()
        ).apply()
        hiddenFoldersFlow.value++
    }

    /** Erscheinungsbild: "dark" (Standard), "light" oder "system" (Gerät folgt). */
    var darkMode: String
        get() = sp.getString("dark_mode", "dark") ?: "dark"
        set(v) {
            sp.edit().putString("dark_mode", v).apply()
            darkModeFlow.value = v
        }

    val isConfigured: Boolean
        get() = email.isNotBlank() && (
            (authMethod == "oauth" && refreshToken.isNotBlank()) || appPassword.isNotBlank()
        )
}
