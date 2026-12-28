package com.example.capture

import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import com.example.data.local.MisGastosDatabase
import com.example.data.local.PendingDetectedTransactionEntity
import com.example.data.local.TransactionEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BankNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return
        if (sbn.isOngoing) return

        val notification = sbn.notification ?: return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?: ""

        if (title.isBlank() && text.isBlank()) return

        val postedAt = if (sbn.postTime > 0L) sbn.postTime else System.currentTimeMillis()
        val appLabel = resolveAppLabel(pkg)

        serviceScope.launch {
            runCatching {
                val prefs = UserPreferencesRepository(applicationContext).preferences.first()
                if (!prefs.autoCaptureEnabled) return@launch

                val parsed = NotificationExpenseParser.parseNotification(
                    packageName = pkg,
                    appLabel = appLabel,
                    title = title,
                    body = text,
                    timestampMillis = postedAt,
                    banksOnly = prefs.autoCaptureBanksOnly,
                ) ?: return@launch

                val repository = FinanceRepository(MisGastosDatabase.getInstance(applicationContext).financeDao())
                if (repository.isDuplicateExternalKey(parsed.externalKey)) return@launch

                if (prefs.autoCaptureReviewBeforeSave) {
                    repository.insertPendingDetected(
                        PendingDetectedTransactionEntity(
                            title = parsed.title,
                            amount = parsed.amount,
                            type = parsed.type.key,
                            category = parsed.category.key,
                            note = "Detectado desde ${parsed.sourceApp}",
                            sourceApp = parsed.sourceApp,
                            rawSnippet = parsed.rawSnippet,
                            externalKey = parsed.externalKey,
                            detectedAtMillis = postedAt,
                        ),
                    )
                } else {
                    repository.insertTransactionIgnoreDuplicate(
                        TransactionEntity(
                            title = parsed.title,
                            amount = parsed.amount,
                            type = parsed.type.key,
                            category = parsed.category.key,
                            note = "Registrado automáticamente desde ${parsed.sourceApp}",
                            dateEpochMillis = postedAt,
                            sourceApp = parsed.sourceApp,
                            externalKey = parsed.externalKey,
                        ),
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun resolveAppLabel(pkg: String): String {
        return runCatching {
            val pm = applicationContext.packageManager
            val info = pm.getApplicationInfo(pkg, PackageManager.GET_META_DATA)
            pm.getApplicationLabel(info).toString()
        }.getOrDefault("")
    }

    companion object {
        fun isPermissionGranted(context: Context): Boolean {
            return NotificationManagerCompat.getEnabledListenerPackages(context)
                .contains(context.packageName)
        }
    }
}
