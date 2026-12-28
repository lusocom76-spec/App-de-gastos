package com.example.capture

import com.example.data.model.FinanceCategory
import com.example.data.model.TransactionType
import java.security.MessageDigest
import java.util.Locale

data class ParsedExpense(
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: FinanceCategory,
    val sourceApp: String,
    val rawSnippet: String,
    val externalKey: String,
)

object NotificationExpenseParser {

    private val knownFinancePackages = mapOf(
        "com.google.android.apps.walletnfcrel" to "Google Wallet",
        "com.google.android.gms" to "Google Pay",
        "com.paypal.android.p2pmobile" to "PayPal",
        "com.mercadopago.wallet" to "Mercado Pago",
        "com.nu.production" to "Nu",
        "com.bbva.bbvacontigo" to "BBVA",
        "com.bancomer.mbanking" to "BBVA",
        "com.bbva.netcash" to "BBVA",
        "com.santander.app" to "Santander",
        "mx.bancosantander.supermovil" to "Santander",
        "com.banorte.movil" to "Banorte",
        "com.citibanamex.banamexmobile" to "Citibanamex",
        "com.hsbc.hsbcmexico" to "HSBC",
        "com.scotiabank.mobile" to "Scotiabank",
        "com.bancolombia.app.personas" to "Bancolombia",
        "com.nequi.MobileApp" to "Nequi",
        "com.davivienda.daviplataapp" to "Daviplata",
        "com.bcp.innovacxion.yapeapp" to "Yape",
        "com.bcp.bank.bcp" to "BCP",
        "pe.com.interbank.mobilebanking" to "Interbank",
        "ar.com.uala" to "Ualá",
        "com.brubank" to "Brubank",
        "com.revolut.revolut" to "Revolut",
        "com.transferwise.android" to "Wise",
        "es.caixabank.caixabanknow" to "CaixaBank",
        "net.inverline.bancosabadell.oficialandroid" to "Sabadell",
        "com.bankinter.movil" to "Bankinter",
        "com.ing.diba.mbbr2" to "ING",
        "com.spinbyoxxo" to "Spin",
        "com.hey.banco" to "Hey Banco",
        "com.klar.app" to "Klar",
        "com.stori" to "Stori",
        "com.clip.android" to "Clip",
        "com.samsung.android.spay" to "Samsung Pay",
        "com.chase.sig.android" to "Chase",
        "com.infonow.bofa" to "Bank of America",
        "com.wellsfargo.mobile.android" to "Wells Fargo",
        "com.citi.citimobile" to "Citi",
        "com.americanexpress.android.acctsvcs.us" to "Amex",
        "com.venmo" to "Venmo",
        "com.squareup.cash" to "Cash App",
    )

    private val financePackageKeywords = listOf(
        "bank", "banco", "wallet", "pay", "bbva", "santander", "banorte",
        "banamex", "hsbc", "scotiabank", "nequi", "daviplata", "yape", "plin",
        "mercado", "paypal", "revolut", "wise", "uala", "brubank", "bizum",
        "card", "credit", "debit", "fintech", "caja", "bcp", "interbank",
        "bancolombia", "itau", "bradesco", "nubank", "billetera", "cartera",
    )

    private val blockedPackages = setOf(
        "com.whatsapp",
        "com.whatsapp.w4b",
        "org.telegram.messenger",
        "com.facebook.orca",
        "com.facebook.katana",
        "com.instagram.android",
        "com.zhiliaoapp.musically",
        "com.twitter.android",
        "com.snapchat.android",
        "com.discord",
        "com.example",
    )

    private val incomeKeywords = listOf(
        "recibiste", "te transfirieron", "te envió", "te envio", "depósito",
        "deposito", "abono", "abonado", "acreditado", "ingreso", "reembolso",
        "devolución", "devolucion", "nómina", "nomina", "cobro recibido",
        "received", "deposited", "refund", "credit posted", "cashback",
        "transferencia recibida", "pago recibido", "salario",
    )

    private val expenseKeywords = listOf(
        "compra", "compraste", "pagaste", "pago realizado", "pago por", "pago de",
        "pago con", "cargo", "cobro", "consumo", "retiro", "transferencia enviada",
        "enviaste", "transferiste", "débito", "debito", "gasto", "transacción",
        "transaccion", "autorizada", "aprobada", "purchase", "spent", "charged",
        "paid", "payment of", "sent", "withdrawal", "debit", "order total",
        "cobrado", "descontado", "facturado",
    )

    private val ignoreKeywords = listOf(
        "código de verificación", "codigo de verificacion", "otp", "token",
        "clave dinámica", "clave dinamica", "contraseña", "contrasena",
        "iniciar sesión", "inicio de sesión", "verificación en dos pasos",
        "descuento", "promoción", "promocion", "cupón", "cupon", "oferta",
        "gana hasta", "meses sin intereses", "cashback hasta", "verifica tu",
        "has won", "special offer", "% off", "verification code",
    )

    private val amountRegexes = listOf(
        Regex("""(?:USD|EUR|MXN|COP|ARS|PEN|CLP|GBP|US\$|S/|\$|€|£)\s*([0-9]{1,3}(?:[.,][0-9]{3})*(?:[.,][0-9]{1,2})|[0-9]+(?:[.,][0-9]{1,2})?)""", RegexOption.IGNORE_CASE),
        Regex("""([0-9]{1,3}(?:[.,][0-9]{3})*(?:[.,][0-9]{1,2})|[0-9]+(?:[.,][0-9]{1,2})?)\s*(?:USD|EUR|MXN|COP|ARS|PEN|CLP|GBP|euros?|pesos?|dólares?|dolares?|soles?)""", RegexOption.IGNORE_CASE),
    )

    private val merchantRegexes = listOf(
        Regex("""(?:\ben\b|\bat\b)\s+([A-Za-z0-9ÁÉÍÓÚáéíóúÑñÜü&.'\- ]{2,36})""", RegexOption.IGNORE_CASE),
        Regex("""(?:\ba\b|\bto\b)\s+([A-Za-z0-9ÁÉÍÓÚáéíóúÑñÜü&.'\- ]{2,36})""", RegexOption.IGNORE_CASE),
        Regex("""(?:\bde\b|\bfrom\b)\s+([A-Za-z0-9ÁÉÍÓÚáéíóúÑñÜü&.'\- ]{2,36})""", RegexOption.IGNORE_CASE),
    )

    fun isFinancePackage(packageName: String): Boolean {
        if (packageName.isBlank()) return false
        if (packageName in knownFinancePackages) return true
        val lower = packageName.lowercase(Locale.ROOT)
        if (blockedPackages.any { lower == it || lower.startsWith("$it.") }) return false
        return financePackageKeywords.any { lower.contains(it) }
    }

    fun isBlockedPackage(packageName: String): Boolean {
        val lower = packageName.lowercase(Locale.ROOT)
        return blockedPackages.any { lower == it || lower.startsWith("$it.") }
    }

    fun friendlyAppName(packageName: String, fallbackLabel: String = ""): String {
        knownFinancePackages[packageName]?.let { return it }
        if (fallbackLabel.isNotBlank()) return fallbackLabel.take(24)
        val segment = packageName.substringAfterLast('.').ifBlank { "Celular" }
        return segment.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }

    fun parseNotification(
        packageName: String,
        appLabel: String,
        title: String,
        body: String,
        timestampMillis: Long,
        banksOnly: Boolean,
    ): ParsedExpense? {
        if (isBlockedPackage(packageName)) return null
        if (banksOnly && !isFinancePackage(packageName)) return null

        val combined = listOf(title.trim(), body.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" · ")
        if (combined.length < 6) return null

        return parseText(
            rawText = combined,
            sourceApp = friendlyAppName(packageName, appLabel),
            packageKey = packageName,
            timestampMillis = timestampMillis,
            requireTransactionKeyword = !isFinancePackage(packageName),
        )
    }

    fun parseText(
        rawText: String,
        sourceApp: String = "Texto importado",
        packageKey: String = "manual_text",
        timestampMillis: Long = System.currentTimeMillis(),
        requireTransactionKeyword: Boolean = false,
    ): ParsedExpense? {
        val clean = rawText.replace(Regex("\\s+"), " ").trim()
        if (clean.length < 5) return null

        val lower = clean.lowercase(Locale.forLanguageTag("es"))
        if (ignoreKeywords.any { lower.contains(it) }) return null

        val hasIncome = incomeKeywords.any { lower.contains(it) }
        val hasExpense = expenseKeywords.any { lower.contains(it) }

        if (requireTransactionKeyword && !hasIncome && !hasExpense) return null
        if (!hasIncome && !hasExpense) return null

        val type = when {
            hasIncome && !hasExpense -> TransactionType.INCOME
            hasExpense && !hasIncome -> TransactionType.EXPENSE
            lower.contains("recibiste") || lower.contains("abono") || lower.contains("depósito") || lower.contains("deposito") ->
                TransactionType.INCOME
            else -> TransactionType.EXPENSE
        }

        val amount = extractAmount(clean) ?: return null
        if (amount <= 0.0 || amount > 100_000_000.0) return null

        val merchant = extractMerchant(clean, type, sourceApp)
        val category = inferCategory("$merchant $lower", type)
        val minuteBucket = timestampMillis / 60_000L
        val externalKey = sha256("$packageKey|$type|${"%.2f".format(Locale.US, amount)}|$merchant|$minuteBucket")

        return ParsedExpense(
            title = merchant,
            amount = amount,
            type = type,
            category = category,
            sourceApp = sourceApp,
            rawSnippet = clean.take(160),
            externalKey = externalKey,
        )
    }

    private fun extractAmount(text: String): Double? {
        for (regex in amountRegexes) {
            val match = regex.find(text) ?: continue
            val raw = match.groupValues.getOrNull(1) ?: continue
            val parsed = normalizeNumber(raw)
            if (parsed != null && parsed > 0.0) return parsed
        }
        return null
    }

    private fun normalizeNumber(raw: String): Double? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val lastComma = trimmed.lastIndexOf(',')
        val lastDot = trimmed.lastIndexOf('.')

        val normalized = when {
            lastComma > lastDot -> {
                // Likely 1.234,56 -> European / LatAm decimal comma
                val decimals = trimmed.length - lastComma - 1
                if (decimals in 1..2) {
                    trimmed.replace(".", "").replace(",", ".")
                } else {
                    trimmed.replace(",", "")
                }
            }
            lastDot > lastComma -> {
                // Likely 1,234.56 OR 50.000 (thousands dot)
                val decimals = trimmed.length - lastDot - 1
                if (decimals == 3 && lastComma == -1 && trimmed.count { it == '.' } >= 1) {
                    trimmed.replace(".", "")
                } else {
                    trimmed.replace(",", "")
                }
            }
            else -> trimmed
        }
        return normalized.toDoubleOrNull()
    }

    private fun extractMerchant(text: String, type: TransactionType, sourceApp: String): String {
        val stopWords = listOf(
            " con ", " por ", " el ", " la ", " tu ", " tarjeta ", " cuenta ",
            " el día ", " hoy ", " using ", " with ", " on ", " via ", " card ",
        )
        for (regex in merchantRegexes) {
            val raw = regex.find(text)?.groupValues?.getOrNull(1) ?: continue
            var candidate = raw.trim().trimEnd('.', ',', ';', ':', '-', '·')
            val lowerCand = candidate.lowercase(Locale.ROOT)
            for (stop in stopWords) {
                val idx = lowerCand.indexOf(stop)
                if (idx > 1) {
                    candidate = candidate.substring(0, idx).trim()
                    break
                }
            }
            if (candidate.length in 2..36 && !candidate.all { it.isDigit() }) {
                return candidate.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                }
            }
        }
        return if (type == TransactionType.INCOME) {
            "Ingreso · $sourceApp"
        } else {
            "Gasto · $sourceApp"
        }
    }

    private fun inferCategory(text: String, type: TransactionType): FinanceCategory {
        val lower = text.lowercase(Locale.forLanguageTag("es"))
        if (type == TransactionType.INCOME) {
            return when {
                containsAny(lower, "nómina", "nomina", "salario", "sueldo", "quincena", "payroll") -> FinanceCategory.SALARY
                containsAny(lower, "freelance", "honorarios", "proyecto") -> FinanceCategory.FREELANCE
                containsAny(lower, "dividendo", "interés", "interes", "rendimiento", "inversión", "inversion", "cashback") -> FinanceCategory.INVESTMENTS
                containsAny(lower, "venta", "mercado libre", "shopify", "stripe", "cliente") -> FinanceCategory.SALES
                containsAny(lower, "regalo", "cumple", "gift") -> FinanceCategory.GIFT
                else -> FinanceCategory.OTHER_INCOME
            }
        }
        return when {
            containsAny(lower, "uber eats", "rappi", "didi food", "pedidosya", "starbucks", "mcdonald", "kfc", "burger", "pizza", "restaurante", "café", "cafe", "super", "walmart", "oxxo", "soriana", "chedraui", "carrefour", "mercadona", "éxito", "exito", "jumbo", "panadería", "alimento") ->
                FinanceCategory.FOOD
            containsAny(lower, "uber", "didi", "cabify", "lyft", "taxi", "metro", "bus", "autobús", "gasolina", "pemex", "shell", "repsol", "peaje", "estacionamiento", "parking", "aeromexico", "avianca", "latam", "vuelo") ->
                FinanceCategory.TRANSPORT
            containsAny(lower, "netflix", "spotify", "disney", "hbo", "max", "prime video", "youtube", "icloud", "apple", "google one", "suscrip", "chatgpt", "playstation", "xbox") ->
                FinanceCategory.SUBSCRIPTIONS
            containsAny(lower, "cfe", "luz", "agua", "gas", "internet", "telmex", "izzi", "totalplay", "claro", "movistar", "telcel", "at&t", "vodafone", "electricidad", "servicio") ->
                FinanceCategory.UTILITIES
            containsAny(lower, "renta", "alquiler", "hipoteca", "condominio", "inmobiliaria", "departamento", "vivienda") ->
                FinanceCategory.HOUSING
            containsAny(lower, "farmacia", "guadalajara", "similares", "benavides", "hospital", "clínica", "clinica", "doctor", "médico", "medico", "dentista", "laboratorio", "salud", "seguro") ->
                FinanceCategory.HEALTH
            containsAny(lower, "amazon", "mercado libre", "shein", "zara", "h&m", "nike", "adidas", "liverpool", "palacio", "tienda", "mall", "compra") ->
                FinanceCategory.SHOPPING
            containsAny(lower, "cine", "cinépolis", "cinepolis", "cinemex", "concierto", "ticketmaster", "teatro", "bar", "juego", "steam", "ocio", "entretenimiento") ->
                FinanceCategory.ENTERTAINMENT
            containsAny(lower, "universidad", "colegio", "escuela", "curso", "udemy", "coursera", "platzi", "libro", "educación", "educacion") ->
                FinanceCategory.EDUCATION
            else -> FinanceCategory.OTHER_EXPENSE
        }
    }

    private fun containsAny(text: String, vararg words: String): Boolean =
        words.any { text.contains(it) }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }.take(24)
    }
}
