package com.example.retailbank.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.retailbank.R
import com.example.retailbank.domain.model.AccountType
import com.example.retailbank.domain.model.DomainError
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.loading)
    Box(
        modifier = modifier.fillMaxSize().semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { CircularProgressIndicator() }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}

@Composable
fun DomainError.toMessage(): String = when (this) {
    DomainError.NoConnection -> stringResource(R.string.error_no_connection)
    is DomainError.Server -> stringResource(R.string.error_server, code)
    DomainError.NoData -> stringResource(R.string.error_no_data)
    DomainError.Unknown -> stringResource(R.string.error_unknown)
}

@Composable
fun AccountType.label(): String = when (this) {
    AccountType.CURRENT -> stringResource(R.string.account_current)
    AccountType.SAVINGS -> stringResource(R.string.account_savings)
    AccountType.CREDIT_CARD -> stringResource(R.string.account_credit_card)
}

fun BigDecimal.toGbp(): String = NumberFormat.getCurrencyInstance(Locale.UK).format(this)
