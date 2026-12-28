package com.hanif.pemutarmusik

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlassSolidSwitch(
    isGlass: Boolean,
    accentColor: Color,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackShape = RoundedCornerShape(999.dp)
    val pillShape = RoundedCornerShape(999.dp)
    val pillHeight = 34.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(
                color = if (isGlass) Color(0xFF0B0D14).copy(alpha = 0.72f) else Color(0xFF14141A),
                shape = trackShape
            )
            .themedCard(isGlass = isGlass, cornerRadius = 999.dp, accentColor = accentColor)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            val halfWidth = maxWidth / 2
            val indicatorOffset by animateDpAsState(
                targetValue = if (isGlass) 0.dp else halfWidth,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "glassSolidOffset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(halfWidth)
                    .height(pillHeight)
                    .clip(pillShape)
                    .background(
                        color = accentColor.copy(alpha = if (isGlass) 0.28f else 0.22f),
                        shape = pillShape
                    )
                    .border(
                        width = 1.dp,
                        color = accentColor.copy(alpha = if (isGlass) 0.58f else 0.42f),
                        shape = pillShape
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pillHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val glassTextColor by animateColorAsState(
                    targetValue = if (isGlass) accentColor else Color(0xFFA1A1AA),
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "glassLabelColor"
                )
                val solidTextColor by animateColorAsState(
                    targetValue = if (!isGlass) accentColor else Color(0xFFA1A1AA),
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "solidLabelColor"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(pillHeight)
                        .clip(pillShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onToggle(true) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Glass",
                        color = glassTextColor,
                        fontSize = 13.sp,
                        fontWeight = if (isGlass) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(pillHeight)
                        .clip(pillShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onToggle(false) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Solid",
                        color = solidTextColor,
                        fontSize = 13.sp,
                        fontWeight = if (!isGlass) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingCapsuleNavBar(
    selectedTab: MainTab,
    isGlass: Boolean,
    accentColor: Color,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = MainTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val capsuleShape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .clip(capsuleShape)
            .background(
                color = if (isGlass) Color(0xFF0A0C12).copy(alpha = 0.78f) else Color(0xFF0E0E13),
                shape = capsuleShape
            )
            .themedCard(isGlass = isGlass, cornerRadius = 32.dp, accentColor = accentColor)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
        ) {
            if (tabs.isEmpty()) return@BoxWithConstraints
            val tabWidth = maxWidth / tabs.size
            val pillHeight = 56.dp
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "navIndicatorOffset"
            )
            val indicatorShape = RoundedCornerShape(26.dp)

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .height(pillHeight)
                    .clip(indicatorShape)
                    .background(
                        brush = if (isGlass) {
                            Brush.verticalGradient(
                                listOf(
                                    accentColor.copy(alpha = 0.30f),
                                    accentColor.copy(alpha = 0.12f)
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(
                                    accentColor.copy(alpha = 0.20f),
                                    accentColor.copy(alpha = 0.14f)
                                )
                            )
                        },
                        shape = indicatorShape
                    )
                    .border(
                        width = 1.dp,
                        color = accentColor.copy(alpha = if (isGlass) 0.55f else 0.35f),
                        shape = indicatorShape
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pillHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    val itemColor by animateColorAsState(
                        targetValue = if (selected) accentColor else Color(0xFF8A8A95),
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "navItemColor"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 0.96f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "navIconScale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(pillHeight)
                            .clip(indicatorShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = itemColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = itemColor,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
