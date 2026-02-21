package kr.pe.changwoo.notimon1

import android.content.Context
import android.os.Bundle
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.graphics.drawable.toBitmap

class AppListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val installedApps = getInstalledApps()
        val sharedPreferences = getSharedPreferences("notimon1", Context.MODE_PRIVATE)

        setContent {
            var appList by remember { mutableStateOf(installedApps) }
            var searchQuery by remember { mutableStateOf("") }
            var showOnlySelected by remember { mutableStateOf(false) }

            val filteredAppList = appList.filter { app ->
                val matchesSearch = searchQuery.isBlank() ||
                        app.name.contains(searchQuery, ignoreCase = true) ||
                        app.packageName.contains(searchQuery, ignoreCase = true)

                val matchesSelection = !showOnlySelected || app.isChecked

                matchesSearch && matchesSelection
            }

            @OptIn(ExperimentalMaterial3Api::class)
            Scaffold(
                topBar = {
                    TopAppBar(title = { Text("설치된 앱 목록") })
                }
            ) { padding ->
                Column(modifier = Modifier.padding(padding)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("앱 검색") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = showOnlySelected,
                                role = Role.Checkbox,
                                onValueChange = { showOnlySelected = it }
                            )
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = showOnlySelected,
                            onCheckedChange = null
                        )
                        Text(
                            text = "선택한 패키지만 보기",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(items = filteredAppList, key = { it.packageName }) { app ->
                            AppItemRow(app = app, onCheckedChange = { isChecked ->
                                sharedPreferences.edit {
                                    val selectedPackages = sharedPreferences.getStringSet("selected_packages", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
                                    if (isChecked) {
                                        selectedPackages.add(app.packageName)
                                    } else {
                                        selectedPackages.remove(app.packageName)
                                    }
                                    putStringSet("selected_packages", selectedPackages)
                                }

                                val index = appList.indexOfFirst { it.packageName == app.packageName }
                                if (index != -1) {
                                    appList = appList.toMutableList().also {
                                        it[index] = app.copy(isChecked = isChecked)
                                    }
                                }
                            })
                        }
                    }
                }
            }
        }
    }

    private fun getInstalledApps(): List<AppInfo> {
        val sharedPreferences = getSharedPreferences("notimon1", Context.MODE_PRIVATE)
        val selectedPackages = sharedPreferences.getStringSet("selected_packages", emptySet()) ?: emptySet()

        val appList = mutableListOf<AppInfo>()
        val pm = packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        for (app in packages) {
            appList.add(AppInfo(
                name = app.loadLabel(pm).toString(),
                packageName = app.packageName,
                icon = app.loadIcon(pm),
                isChecked = selectedPackages.contains(app.packageName)
            ))
        }
        return appList.sortedBy { it.name }
    }
}

@Composable
fun AppItemRow(app: AppInfo, onCheckedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .toggleable(
                value = app.isChecked,
                onValueChange = onCheckedChange,
                role = Role.Checkbox
            )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = app.isChecked,
                onCheckedChange = null
            )
            Spacer(modifier = Modifier.width(16.dp))
            Image(bitmap = app.icon.toBitmap().asImageBitmap(), contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = app.name, style = MaterialTheme.typography.titleMedium)
                Text(text = app.packageName, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
