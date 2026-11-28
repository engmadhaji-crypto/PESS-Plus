
package com.pessplus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PessDatabase.getDatabase(applicationContext)
        setContent {
            PessApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PessApp() {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text("PESS Plus") }
                    )
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            "نظام إدارة العقود والدفعات",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text("العملة المعتمدة")
                                Text(
                                    "الريال اليمني (YER)",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text("يعمل التطبيق محلياً دون الإنترنت.")
                            }
                        }
                    }

                    item {
                        ModuleCard("العملاء", "إدارة بيانات العملاء")
                    }
                    item {
                        ModuleCard("العقود", "إنشاء العقود وربطها بالعملاء")
                    }
                    item {
                        ModuleCard("الدفعات", "تسجيل الدفعات ومراجعتها")
                    }
                    item {
                        ModuleCard("الزيادات", "سجلات مستقلة مرتبطة بالعقود")
                    }
                    item {
                        ModuleCard("التقارير", "تقارير مالية وأرباح")
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge
            )
            Text(description)
        }
    }
}
