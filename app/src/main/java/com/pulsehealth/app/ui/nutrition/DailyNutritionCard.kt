package com.pulsehealth.app.ui.nutrition

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.nutrition.DailyNutritionSummary
import com.pulsehealth.app.data.nutrition.MealLog
import com.pulsehealth.app.data.nutrition.MealType
import com.pulsehealth.app.ui.components.HealthCard
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.Muted

private val ProteinColor = Color(0xFF2563EB)
private val CarbsColor = Color(0xFFD97706)
private val FatColor = Color(0xFF059669)
private val MealRowShape = RoundedCornerShape(12.dp)

@Composable
fun DailyNutritionCard(
    summary: DailyNutritionSummary,
    onAddMealClick: (MealType) -> Unit,
    onDeleteMealClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = LocalLocale.current.platformLocale
    val totalCal = summary.totalCalories
    val goalCal = summary.calorieGoal
    val totalCalText = remember(totalCal, locale) { String.format(locale, "%,d", totalCal) }
    val goalCalText = remember(goalCal, locale) { String.format(locale, "%,d", goalCal) }

    HealthCard(
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription =
                    "Nutrition: $totalCal of $goalCal kcal. " +
                        "P ${summary.totalProteinGrams.toInt()}g, C ${summary.totalCarbsGrams.toInt()}g, F ${summary.totalFatGrams.toInt()}g"
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEF2FF))
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = ProteinColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Nutrition",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DeepCharcoal,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = totalCalText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepCharcoal,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = " / $goalCalText kcal",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Muted,
                    modifier = Modifier.padding(bottom = 2.dp),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SlimMacroBar(
                label = "P",
                grams = summary.totalProteinGrams,
                color = ProteinColor,
                progress = summary.proteinProgress,
                modifier = Modifier.weight(1f)
            )
            SlimMacroBar(
                label = "C",
                grams = summary.totalCarbsGrams,
                color = CarbsColor,
                progress = summary.carbsProgress,
                modifier = Modifier.weight(1f)
            )
            SlimMacroBar(
                label = "F",
                grams = summary.totalFatGrams,
                color = FatColor,
                progress = summary.fatProgress,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MealType.entries.forEach { type ->
                val loggedMeals = summary.mealsByType[type].orEmpty()
                MealSlotRow(
                    mealType = type,
                    loggedMeals = loggedMeals,
                    onAddClick = { onAddMealClick(type) },
                    onDeleteClick = onDeleteMealClick
                )
            }
        }
    }
}

@Composable
private fun SlimMacroBar(
    label: String,
    grams: Double,
    color: Color,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val trackColor = color.copy(alpha = 0.14f)
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "${grams.toInt()}g",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepCharcoal,
                maxLines = 1,
                softWrap = false
            )
        }
        Spacer(Modifier.height(4.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = trackColor,
                size = size,
                cornerRadius = radius
            )
            val fillWidth = size.width * progress.coerceIn(0f, 1f)
            if (fillWidth > 0f) {
                drawRoundRect(
                    color = color,
                    size = Size(fillWidth, size.height),
                    cornerRadius = radius
                )
            }
        }
    }
}

@Composable
private fun MealSlotRow(
    mealType: MealType,
    loggedMeals: List<MealLog>,
    onAddClick: () -> Unit,
    onDeleteClick: (String) -> Unit
) {
    val locale = LocalLocale.current.platformLocale
    val totalMealCal = loggedMeals.sumOf { it.calories }
    val totalMealCalText = remember(totalMealCal, locale) { String.format(locale, "%,d kcal", totalMealCal) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MealRowShape)
            .background(if (loggedMeals.isNotEmpty()) Color.White else Color(0xFFF8FAFC))
            .border(
                width = 1.dp,
                color = if (loggedMeals.isNotEmpty()) Color(0xFFE5E7EB) else Color(0xFFEEF1F4),
                shape = MealRowShape
            )
            .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = mealType.icon,
                contentDescription = null,
                tint = DeepCharcoal,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = mealType.label,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = DeepCharcoal,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (loggedMeals.isNotEmpty()) {
                Text(
                    text = totalMealCalText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Muted,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.width(2.dp))
            }
            IconButton(
                onClick = onAddClick,
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = "Add ${mealType.label}" }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEF2F6))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = DeepCharcoal,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        if (loggedMeals.isNotEmpty()) {
            loggedMeals.forEach { meal ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                ) {
                    Text(
                        text = meal.name,
                        fontSize = 12.sp,
                        color = Muted,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${meal.calories} kcal",
                        fontSize = 11.sp,
                        color = Muted,
                        maxLines = 1,
                        softWrap = false
                    )
                    IconButton(
                        onClick = { onDeleteClick(meal.id) },
                        modifier = Modifier
                            .size(44.dp)
                            .semantics { contentDescription = "Delete ${meal.name}" }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color(0xFFEF4444).copy(alpha = 0.7f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
