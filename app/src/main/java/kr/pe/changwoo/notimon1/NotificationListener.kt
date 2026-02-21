package kr.pe.changwoo.notimon1

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class NotificationListener: NotificationListenerService() {
    // 새로운 알림이 게시되었을 때 호출
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName // 알림을 보낸 앱의 패키지명
        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) // 알림 제목
        val text = extras.getCharSequence(Notification.EXTRA_TEXT).toString() // 알림 내용

        Log.d("NotiMon1Log", "앱: $packageName, 제목: $title, 내용: $text")
    }

    // 알림이 삭제되었을 때 호출
    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        Log.d("NotiMon1Log", "알림 삭제됨: ${sbn.packageName}")
    }
}
