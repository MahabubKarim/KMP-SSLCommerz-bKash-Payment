package com.mmk.paymentintegration.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.getScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.domain.settings.Language
import com.mmk.paymentintegration.ui.viewmodel.SettingsViewModel
import org.jetbrains.compose.resources.stringResource
import paymentintegration.app.shared.generated.resources.Res
import paymentintegration.app.shared.generated.resources.*
import org.koin.compose.koinInject
import kotlin.time.Clock

class PaymentScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val settingsViewModel = koinInject<SettingsViewModel>()
        val language by settingsViewModel.language.collectAsState()

        var amount by remember { mutableStateOf("100") }
        var customerName by remember { mutableStateOf("smhossain") }
        var email by remember { mutableStateOf("hoit@ufplc.com") }
        var phone by remember { mutableStateOf("+8801730725698") }
        var paymentMethod by remember { mutableStateOf("SSLCommerz") }
        var productName by remember { mutableStateOf("UMA") }
        var category by remember { mutableStateOf("Finance") }
        var address by remember { mutableStateOf("Camellia House, 22 Kazi Nazrul Islam Avenue, Dhaka-1000.") }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(Res.string.payment_details), fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { settingsViewModel.toggleLanguage() }) {
                            Text(if (language == Language.ENGLISH) "BN" else "EN", 
                                color = MaterialTheme.colorScheme.onSecondary, 
                                fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { settingsViewModel.toggleTheme() }) {
                            Icon(Icons.Default.Brightness4, contentDescription = "Toggle Theme")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onSecondary,
                        actionIconContentColor = MaterialTheme.colorScheme.onSecondary
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    stringResource(Res.string.transaction_info),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                PaymentOutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = stringResource(Res.string.amount),
                    leadingIcon = { Text("৳", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge) }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    stringResource(Res.string.customer_info),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                PaymentOutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = stringResource(Res.string.customer_name),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) }
                )

                PaymentOutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = stringResource(Res.string.email_address),
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) }
                )

                PaymentOutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = stringResource(Res.string.phone_number),
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) }
                )

                Text(
                    stringResource(Res.string.payment_method),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PaymentMethodCard(
                        name = "SSLCommerz",
                        isSelected = paymentMethod == "SSLCommerz",
                        onClick = { paymentMethod = "SSLCommerz" },
                        modifier = Modifier.weight(1f)
                    )
                    PaymentMethodCard(
                        name = "bKash",
                        isSelected = paymentMethod == "Bkash",
                        onClick = { paymentMethod = "Bkash" },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    stringResource(Res.string.product_info),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                PaymentOutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = stringResource(Res.string.product_name),
                    leadingIcon = { Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) }
                )

                PaymentOutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = stringResource(Res.string.category),
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) }
                )

                PaymentOutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = stringResource(Res.string.address),
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val request = PaymentRequest(
                            orderId = "ORD-${Clock.System.now().toEpochMilliseconds()}",
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            customerName = customerName,
                            customerEmail = email,
                            customerPhone = phone,
                            paymentMethod = paymentMethod,
                            productName = productName,
                            productCategory = category,
                            customerAddress = address
                        )
                        navigator.push(ConfirmationScreen(request))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text(stringResource(Res.string.next), 
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary)
                }
            }
        }
    }

    @Composable
    private fun PaymentOutlinedTextField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        leadingIcon: @Composable (() -> Unit)? = null
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = leadingIcon,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }

    @Composable
    private fun PaymentMethodCard(
        name: String,
        isSelected: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        Card(
            modifier = modifier
                .clickable { onClick() },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            ),
            border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(name, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}
