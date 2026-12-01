package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.services.TitanFloatingBubbleService
import com.example.ui.components.orb.OrbCategory
import com.example.ui.components.orb.OrbEmotionState
import com.example.ui.components.orb.TitanDynamicOrbRenderer
import com.example.ui.components.orb.TitanOrbCatalog
import com.example.voice.TitanAssistantConfig

/**
 * Titan3DOrbsScreen — Dedicated Standalone 3D Orbs Page (Obsidian Dark IDE).
 * Contains ONLY 3D Orbs preview, emotion tester, categories, and orb selector — zero clutter or mixed settings.
 */
@Composable
fun Titan3DOrbsScreen(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedOrbId by remember { mutableStateOf(TitanAssistantConfig.getSelectedOrbId(context)) }
    var selectedCategory by remember { mutableStateOf(OrbCategory.ALL) }
    var testEmotionState by remember { mutableStateOf(OrbEmotionState.IDLE) }

    val activeSkin = remember(selectedOrbId) { TitanOrbCatalog.getOrbById(selectedOrbId) }
    val filteredOrbs = remember(selectedCategory) { TitanOrbCatalog.getOrbsByCategory(selectedCategory) }

    val obsidianBg = Color(0xFF070B12)
    val cardBg = Color(0xFF0E1522)
    val cardBorder = Color(0xFF1C2A3E)
    val cyanAccent = Color(0xFF06B6D4)
    val textPrimary = Color(0xFFF1F5F9)
    val textSecondary = Color(0xFF94A3B8)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = obsidianBg,
            contentColor = textPrimary
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Clean Standalone Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cyanAccent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SmartToy,
                                    contentDescription = null,
                                    tint = cyanAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "3D ORBS",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = textPrimary
                                )
                                Text(
                                    text = "Active: ${activeSkin.name}",
                                    fontSize = 11.5.sp,
                                    color = cyanAccent
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = textSecondary
                            )
                        }
                    }
                }

                // Live Interactive 3D Orb Preview Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TitanDynamicOrbRenderer(
                                skinId = selectedOrbId,
                                emotionState = testEmotionState,
                                size = 132.dp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = activeSkin.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = cyanAccent
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = activeSkin.description,
                                fontSize = 12.sp,
                                color = textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val emotions = listOf(
                                    "Idle" to OrbEmotionState.IDLE,
                                    "Look" to OrbEmotionState.LOOKING_AROUND,
                                    "Listen" to OrbEmotionState.LISTENING,
                                    "Think" to OrbEmotionState.THINKING,
                                    "Speak" to OrbEmotionState.SPEAKING,
                                    "Work" to OrbEmotionState.WORKING,
                                    "Sleep" to OrbEmotionState.SLEEPING
                                )
                                items(emotions) { (label, state) ->
                                    val isCurrent = testEmotionState == state
                                    Surface(
                                        onClick = { testEmotionState = state },
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (isCurrent) cyanAccent else obsidianBg,
                                        border = BorderStroke(1.dp, if (isCurrent) cyanAccent else cardBorder)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isCurrent) Color(0xFF041018) else textPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Category Filter Chips
                item {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(OrbCategory.values()) { category ->
                            val isSelected = selectedCategory == category
                            Surface(
                                onClick = { selectedCategory = category },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) cyanAccent.copy(alpha = 0.18f) else cardBg,
                                border = BorderStroke(1.dp, if (isSelected) cyanAccent else cardBorder)
                            ) {
                                Text(
                                    text = category.label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) cyanAccent else textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // 2-Column 3D Orbs Grid
                items(filteredOrbs.chunked(2)) { rowOrbs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowOrbs.forEach { skin ->
                            val isSelected = selectedOrbId == skin.id
                            Surface(
                                onClick = {
                                    selectedOrbId = skin.id
                                    TitanAssistantConfig.setSelectedOrbId(context, skin.id)
                                    TitanFloatingBubbleService.activeService?.updateOrbSkin()
                                    Toast.makeText(context, "${skin.name} selected", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = cardBg,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) cyanAccent else cardBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    TitanDynamicOrbRenderer(
                                        skinId = skin.id,
                                        emotionState = if (isSelected) testEmotionState else OrbEmotionState.IDLE,
                                        size = 68.dp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = skin.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) cyanAccent else textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = if (isSelected) cyanAccent else obsidianBg,
                                        border = BorderStroke(1.dp, if (isSelected) cyanAccent else cardBorder)
                                    ) {
                                        Text(
                                            text = if (isSelected) "Active" else "Select",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color(0xFF041018) else textSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (rowOrbs.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
