package com.example.smartexpensetracker.presentation.transaction

import android.annotation.SuppressLint
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.round

// ---- theme colors ----
private val EmeraldPrimary = Color(0xFF058C59)
private val EmeraldLightBg = Color(0xFFE7F6EF)
private val EmeraldBorder = Color(0xFF8ED8B5)
private val RedExpense = Color(0xFFE11D48)
private val RedSoftBg = Color(0xFFFFF1F2)
private val RedSoftBorder = Color(0xFFFECDD3)
private val ScreenBg = Color(0xFFF8FAFC)
private val SurfaceBg = Color(0xFFFFFFFF)
private val PillContainerBg = Color(0xFFF1F5F9)
private val BorderGray = Color(0xFFE2E8F0)
private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)


enum class EntryType(val label: String,val icon: ImageVector){
    EXPENSE(label = "Expense", icon = Icons.Default.ArrowUpward),
    INCOME("Income", icon = Icons.Default.ArrowDownward),
    TRANSFER("Transfer", Icons.Default.SwapHoriz)
}

enum class CurrencyType(val code: String,val symbol: String,){
    KHR("KHR","៛" ),
    USD("USD","$")
}

data class CategoryItem(
        val name: String,
        val group: String,
        val emoji: String
        )
data class AccountItem(
    val shortName: String,
    val fullName: String,
)

// ============================================================================
// 3. MAIN SCREEN COMPOSABLE
// ============================================================================

/**
 * Main screen for adding a financial transaction.
 * Uses a [Scaffold] with a pinned TopBar, a scrollable middle form, and a docked numeric keypad.
 *
 * @param onClose Triggered when the top-left 'X' button is clicked.
 * @param onSave Triggered when the bottom CTA button is clicked, passing parsed state values.
 */
@SuppressLint("RememberReturnType")
@Composable
fun AddTransaction(
    onClose: () -> Unit = {},
    onSave: (amount: Double, currency: CurrencyType, note: String) -> Unit = { _, _, _ -> },

) {
    //-- UI State --
    var selectType by remember { mutableStateOf(EntryType.EXPENSE) }
    var selectCurrency by remember { mutableStateOf(CurrencyType.USD) }
    var amountInput by remember { mutableStateOf("890.00$") }
    var noteText by remember { mutableStateOf("Buy IPhone second hand ") }

    val categories = remember {
       listOf(
            CategoryItem("Coffee", "Coffee & Bites", "☕"),
            CategoryItem("Food", "Food & Dining", "🍔"),
            CategoryItem("Groceries", "Supermarket", "🛒"),
            CategoryItem("Transport", "Commute", "🚗")
        )
    }

    var selectCategory by remember { mutableStateOf(categories.first()) }

    // Mock Payment Account
    val accounts = remember {
        listOf(
            AccountItem("ABA", "ABA Bank\n(PayWay)"),
            AccountItem("Wing", "Wing Bank\n(Account)"),
            AccountItem("Cash", "Cash Wallet\n(Physical)")
        )
    }
    var selectAccount by remember { mutableStateOf(accounts[1]) }

    // Currency Conversation Calculation
    val exchangeRate = 4100.0
    val numericAccount = amountInput.toDoubleOrNull() ?:0.0

    // Recalculates formatted conversion string whenever the typed amount or currency changes
    val convertText = remember(numericAccount,selectCurrency) {
        val formatter = NumberFormat.getNumberInstance(Locale.US)

        if (selectCurrency == CurrencyType.USD){
            val khr = (numericAccount * exchangeRate).toLong()
            "≈ ៛ ${formatter.format(khr)} KHR  •  $1 = 4,100៛"
        }else{
            val usd = numericAccount / exchangeRate
            "≈ $ ${String.format(Locale.US, "%.2f", usd)} USD  •  $1 = 4,100៛"
        }
    }


    // --- Root Layout ---
    Scaffold(
        containerColor = ScreenBg,
        topBar = {
            AddEntryTopBar(onClose = onClose)

        },
        bottomBar = {
            KeypadBottomSheet()
        }

    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: Expense / Income / Transfer segmented tabs
            EntryTypeSelector(
                selectedType = selectType,
                onSelect = {selectType = it}
            )
            AmountCard(
                selectCurrency = selectCurrency,
                amountType = amountInput,
                conversationInfo = convertText,
                onCurrencyChange = {selectCurrency = it},
                onSwapCurrency = {
                    if (selectCurrency == CurrencyType.USD) {
                        CurrencyType.KHR
                    }else{
                        CurrencyType.USD
                    }
                },
                onQuickAdd = {
                    addValue ->
                    val current = amountInput.toDoubleOrNull()?: 0.0
                    val updated = current + addValue
                    // Strip trailing ".00" if the result is a whole number
                    amountInput = if (updated % 1.0 == 0.0) {
                        updated.toInt().toString()
                    }else{
                        String.format(Locale.US,"%.2f",updated)
                    }
                }
            )


        }

    }


}

@Composable
private fun AmountCard(
    selectCurrency : CurrencyType,
    amountType: String,
    conversationInfo: String,
    onCurrencyChange:(CurrencyType) -> Unit,
    onSwapCurrency:() -> Unit,
    onQuickAdd:(Int) -> Unit
) {
    //Subtitle
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceBg,
        border = BorderStroke(1.dp,BorderGray)
        , shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.radialGradient(
                        colors = listOf(EmeraldLightBg.copy(alpha = 0.55f), Color.Transparent),
                        radius = 500f
                    )
                )
                .padding(16.dp)
        ){
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PillContainerBg)
                            .padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically

                    ) {
                        CurrencyType.entries.forEach { currency->
                            val isSelected = currency == selectCurrency
                            Box(
                                modifier = Modifier.clip(CircleShape)
                                    .background(
                                        if (isSelected) EmeraldPrimary else Color.Transparent,
                                    )
                                    .clickable{onCurrencyChange(currency)}
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ){
                                Text(
                                    text = " ${currency.code} (${currency.symbol})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isSelected) Color.White else TextSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(PillContainerBg,
                                shape = RoundedCornerShape(16.dp))
                            .clickable{onSwapCurrency()},
                        contentAlignment = Alignment.Center,



                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ){
                    Text(
                        text = "$",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.width(5.dp))

                    Text(
                        text = "25.5",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        letterSpacing = (-1.sp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .background(EmeraldPrimary)
                            .width(2.dp)
                            .height(36.dp)
                    )
                }



            }

        }


    }
}

@Composable
fun KeypadBottomSheet() {

}

@Composable
private fun AddEntryTopBar(onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceBg)
            .statusBarsPadding()// Prevent overlap with Android status bar
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = TextPrimary
            )
        }
            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Add Entry",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)

            )

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary)
                    .clickable {/* TODO: Navigate to profile */ },
                contentAlignment = Alignment.Center,
            ){
                Icon(
                    imageVector = Icons.Outlined.AccountBox,
                    contentDescription = "Profile",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            
        }

}

@Composable
private fun EntryTypeSelector(
    selectedType: EntryType,
    onSelect :(EntryType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PillContainerBg)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        EntryType.entries.forEach { type ->
            val isSelected = type == selectedType
            // Color-Code  active tab : Red for Expense , Green when select income ,Dark state for transfer
            val activeColor = when(type){
                EntryType.EXPENSE -> RedExpense
                EntryType.INCOME ->  EmeraldPrimary
                EntryType.TRANSFER -> TextPrimary
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable{onSelect(type)},
                color = if (isSelected) SurfaceBg else Color.Transparent,
                shadowElevation = if (isSelected) 1.dp else 0.dp,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = type.icon,
                        contentDescription = null,
                        tint = if (isSelected) activeColor else TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = type.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) activeColor else TextSecondary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 880)
@Composable
private fun AddEntryScreenPreview() {
    MaterialTheme {
        AddTransaction()
    }
}