package kr.pe.changwoo.notimon1

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.edit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val sharedPreferences = getSharedPreferences("notimon1", Context.MODE_PRIVATE)
            var savePathUri by remember { mutableStateOf(sharedPreferences.getString("save_path_uri", "")) }

            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocumentTree(),
                onResult = { uri: Uri? ->
                    if (uri != null) {
                        val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        contentResolver.takePersistableUriPermission(uri, takeFlags)

                        sharedPreferences.edit {
                            putString("save_path_uri", uri.toString())
                        }
                        savePathUri = uri.toString() // 상태 업데이트
                        Toast.makeText(this, "저장 경로가 설정되었습니다.", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Button(onClick = {
                    startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                }) {
                    Text("1. 알림 접근 권한 설정")
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(onClick = {
                    val intent = Intent(this@MainActivity, AppListActivity::class.java)
                    startActivity(intent)
                }) {
                    Text("2. 설치된 앱 목록 보기")
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(onClick = {
                    launcher.launch(null)
                }) {
                    Text("3. 저장 경로 설정")
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    if (savePathUri.isNullOrEmpty()) "저장경로를 지정해 주세요" else "저장경로: $savePathUri",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}
