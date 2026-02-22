package kr.pe.changwoo.notimon1

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import com.opencsv.CSVWriter
import java.io.IOException
import java.io.OutputStreamWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class NotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val sharedPreferences = getSharedPreferences("notimon1", Context.MODE_PRIVATE)
        val selectedPackages = sharedPreferences.getStringSet("selected_packages", emptySet()) ?: emptySet()

        val packageName = sbn.packageName
        if (packageName !in selectedPackages) {
            return
        }

        val savePathUriString = sharedPreferences.getString("save_path_uri", null)
        if (savePathUriString == null) {
            Log.e("NotiMon1Log", "저장 경로가 설정되지 않았습니다.")
            return
        }

        try {
            val rootUri = savePathUriString.toUri()
            val rootDir = DocumentFile.fromTreeUri(this, rootUri)
            if (rootDir == null || !rootDir.canWrite()) {
                Log.e("NotiMon1Log", "저장 경로에 쓸 수 없습니다.")
                return
            }

            val now = LocalDateTime.now()
            val yearDir = findOrCreateDirectory(rootDir, now.year.toString())
            val monthDir = findOrCreateDirectory(yearDir, now.format(DateTimeFormatter.ofPattern("MM")))
            val fileName = "${now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))}.csv"
            val logFile = findOrCreateFile(monthDir, fileName, "text/csv")

            val isNewFile = logFile.length() == 0L

            contentResolver.openOutputStream(logFile.uri, "wa")?.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    CSVWriter(writer).use { csvWriter ->
                        if (isNewFile) {
                            csvWriter.writeNext(arrayOf("Timestamp", "Package", "Title", "Text"))
                        }

                        val extras = sbn.notification.extras
                        val time = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
                        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
                        csvWriter.writeNext(arrayOf(time, packageName, title, text))
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("NotiMon1Log", "알림 저장 중 오류 발생", e)
        }
    }

    private fun findOrCreateDirectory(parent: DocumentFile, name: String): DocumentFile {
        return parent.findFile(name)?.takeIf { it.isDirectory } 
            ?: parent.createDirectory(name) 
            ?: throw IOException("폴더를 생성할 수 없습니다: $name")
    }

    private fun findOrCreateFile(parent: DocumentFile, name: String, mimeType: String): DocumentFile {
        return parent.findFile(name)?.takeIf { it.isFile } 
            ?: parent.createFile(mimeType, name) 
            ?: throw IOException("파일을 생성할 수 없습니다: $name")
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {}
}
