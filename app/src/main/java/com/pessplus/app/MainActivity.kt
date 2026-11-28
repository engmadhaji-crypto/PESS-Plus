
package com.pessplus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PessDatabase.getDatabase(applicationContext)
        setContent { PessApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PessApp() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val context = LocalContext.current
        val dao = remember {
            PessDatabase.getDatabase(context).pessDao()
        }
        val customers by dao.observeCustomers()
            .collectAsState(initial = emptyList())
        val scope = rememberCoroutineScope()

        var section by remember { mutableStateOf("العملاء") }
        var showAdd by remember { mutableStateOf(false) }

        MaterialTheme {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text("PESS Plus") }
                    )
                }
            ) { padding ->
                Column(
                    Modifier.fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "نظام إدارة العقود والدفعات",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("العملة المعتمدة")
                            Text(
                                "الريال اليمني (YER)",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text("حفظ محلي للبيانات دون إنترنت.")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("العملاء", "العقود", "الدفعات").forEach {
                            Button(
                                onClick = { section = it },
                                modifier = Modifier.weight(1f)
                            ) { Text(it) }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("الزيادات", "التقارير").forEach {
                            OutlinedButton(
                                onClick = { section = it },
                                modifier = Modifier.weight(1f)
                            ) { Text(it) }
                        }
                    }

                    when (section) {
                        "العملاء" -> {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "قائمة العملاء",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Button(onClick = { showAdd = true }) {
                                    Text("إضافة عميل")
                                }
                            }

                            if (customers.isEmpty()) {
                                Text("لا يوجد عملاء. أضف أول عميل للبدء.")
                            } else {
                                LazyColumn(
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    items(customers, key = { it.id }) { customer ->
                                        Card(Modifier.fillMaxWidth()) {
                                            Column(Modifier.padding(14.dp)) {
                                                Text(
                                                    customer.name,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                if (customer.phone.isNotBlank())
                                                    Text("الهاتف: ${customer.phone}")
                                                if (customer.address.isNotBlank())
                                                    Text("العنوان: ${customer.address}")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Text(
                                section,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text("هذا القسم قيد التطوير.")
                        }
                    }
                }
            }
        }

        if (showAdd) {
            var name by remember { mutableStateOf("") }
            var phone by remember { mutableStateOf("") }
            var address by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("إضافة عميل جديد") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            name, { name = it },
                            label = { Text("اسم العميل *") }
                        )
                        OutlinedTextField(
                            phone, { phone = it },
                            label = { Text("رقم الهاتف") }
                        )
                        OutlinedTextField(
                            address, { address = it },
                            label = { Text("العنوان") }
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = name.isNotBlank(),
                        onClick = {
                            scope.launch {
                                dao.addCustomer(
                                    CustomerEntity(
                                        name = name.trim(),
                                        phone = phone.trim(),
                                        address = address.trim()
                                    )
                                )
                                showAdd = false
                            }
                        }
                    ) { Text("حفظ العميل") }
                },
                dismissButton = {
                    TextButton(onClick = { showAdd = false }) {
                        Text("إلغاء")
                    }
                }
            )
        }
    }
}
