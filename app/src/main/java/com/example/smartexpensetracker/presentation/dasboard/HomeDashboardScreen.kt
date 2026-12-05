package com.example.smartexpensetracker.presentation.dasboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Data model for the donut chart
data class SpendingCategory(
    val name: String,
    val percentage: Float,
    val color: Color
)

@Composable
fun HomeDashboardScreen() {
    var selectedMonth by remember { mutableStateOf("May 2025") }
    var selectedNavIndex by remember { mutableIntStateOf(0) }

    val categories = listOf(
        SpendingCategory("Food & Drinks", 28f, Color(0xFF0A58CA)),
        SpendingCategory("Transport", 10f, Color(0xFF28A745)),
        SpendingCategory("Shopping", 19f, Color(0xFFF38B2B)),
        SpendingCategory("Bills", 13f, Color(0xFF9B51E0)),
        SpendingCategory("Others", 30f, Color(0xFF5D9CEC))
    )

    Scaffold(
        containerColor = Color(0xFFF8F9FC),
        bottomBar = {
            CustomBottomNavigationBar(
                selectedIndex = selectedNavIndex,
                onSelect = { selectedNavIndex = it },
                onAddClick = { /* Handle Add Transaction */ }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Top Header
            HeaderSection(userName = "Sopheap")

            // 2. Month Selector Pill
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                MonthDropdownPill(
                    selectedMonth = selectedMonth,
                    onMonthSelected = { selectedMonth = it }
                )
            }

            // 3. Summary Cards (Income, Expenses, Balance)
            SummaryCardsRow()

            // 4. Spending by Category (Donut Chart + Legend)
            SpendingByCategorySection(
                totalExpenses = "$820",
                categories = categories
            )

            // 5. Smart Insight Banner
            SmartInsightCard(
                message = "You spent $230 on Food & Drinks this month. Consider setting a budget."
            )
        }
    }
}

@Composable
fun HeaderSection(userName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hi, $userName 👋",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Here's your finance overview",
                fontSize = 13.sp,
                color = Color(0xFF6C727F)
            )
        }

        IconButton(onClick = { /* Open Notifications */ }) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = Color(0xFF1A1C1E),
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
fun MonthDropdownPill(
    selectedMonth: String,
    onMonthSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val months = listOf("April 2025", "May 2025", "June 2025")

    Box {
        Surface(
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shadowElevation = 2.dp,
            modifier = Modifier.clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = selectedMonth,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1C1E)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select Month",
                    tint = Color(0xFF1A1C1E),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color.White
        ) {
            months.forEach { month ->
                DropdownMenuItem(
                    text = { Text(month) },
                    onClick = {
                        onMonthSelected(month)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun SummaryCardsRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryStatCard(
            modifier = Modifier.weight(1f),
            title = "Income",
            amount = "$1,200",
            containerColor = Color(0xFFE3F5E8),
            accentColor = Color(0xFF1E8E3E),
            icon = Icons.Default.ArrowDownward
        )
        SummaryStatCard(
            modifier = Modifier.weight(1f),
            title = "Expenses",
            amount = "$820",
            containerColor = Color(0xFFFCE8E6),
            accentColor = Color(0xFFD93025),
            icon = Icons.Default.ArrowUpward
        )
        SummaryStatCard(
            modifier = Modifier.weight(1f),
            title = "Balance",
            amount = "$10000",
            containerColor = Color(0xFFE3EEFC),
            accentColor = Color(0xFF1A73E8),
            icon = Icons.Outlined.AccountBalanceWallet
        )
    }
}

@Composable
fun SummaryStatCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    containerColor: Color,
    accentColor: Color,
    icon: ImageVector
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor
            )

            Text(
                text = amount,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )
        }
    }
}

@Composable
fun SpendingByCategorySection(
    totalExpenses: String,
    categories: List<SpendingCategory>
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Spending by Category",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1C1E)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Donut Chart
            Box(
                modifier = Modifier.size(145.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 24.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    var startAngle = -90f

                    categories.forEach { category ->
                        val sweepAngle = (category.percentage / 100f) * 360f
                        drawArc(
                            color = category.color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        startAngle += sweepAngle
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = totalExpenses,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1E)
                    )
                    Text(
                        text = "Total Expenses",
                        fontSize = 10.sp,
                        color = Color(0xFF6C727F)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Category Legend
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                categories.forEach { category ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(category.color)
                            )
                            Text(
                                text = category.name,
                                fontSize = 12.sp,
                                color = Color(0xFF33363F)
                            )
                        }
                        Text(
                            text = "${category.percentage.toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1A1C1E)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmartInsightCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF1FA))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF8E1)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = "Insight",
                    tint = Color(0xFFFBC02D),
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Smart Insight",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C1E)
                )
                Text(
                    text = message,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = Color(0xFF4A5568)
                )
            }
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "Home",
                icon = if (selectedIndex == 0) Icons.Filled.Home else Icons.Outlined.Home,
                isSelected = selectedIndex == 0,
                onClick = { onSelect(0) }
            )
            BottomNavItem(
                label = "Transactions",
                icon = Icons.Default.FormatListBulleted,
                isSelected = selectedIndex == 1,
                onClick = { onSelect(1) }
            )

            // Center Floating Add Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0A58CA))
                    .clickable { onAddClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Transaction",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            BottomNavItem(
                label = "Budget",
                icon = Icons.Outlined.AccountBalanceWallet,
                isSelected = selectedIndex == 3,
                onClick = { onSelect(3) }
            )
            BottomNavItem(
                label = "Profile",
                icon = if (selectedIndex == 4) Icons.Filled.Person else Icons.Outlined.Person,
                isSelected = selectedIndex == 4,
                onClick = { onSelect(4) }
            )
        }
    }
}

@Composable
fun BottomNavItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val contentColor = if (isSelected) Color(0xFF0A58CA) else Color(0xFF6C727F)
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeDashboardPreview() {
    MaterialTheme {
        HomeDashboardScreen()
    }
}