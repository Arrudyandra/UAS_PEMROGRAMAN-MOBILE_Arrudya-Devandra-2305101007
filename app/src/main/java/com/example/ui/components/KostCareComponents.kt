package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Shower
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ExpenseCategory
import com.example.model.StockCategory
import com.example.model.StockStatus
import com.example.ui.theme.CatBathBg
import com.example.ui.theme.CatBathText
import com.example.ui.theme.CatCleanBg
import com.example.ui.theme.CatCleanText
import com.example.ui.theme.CatFoodBg
import com.example.ui.theme.CatFoodText
import com.example.ui.theme.CatFunBg
import com.example.ui.theme.CatFunText
import com.example.ui.theme.CatKostBg
import com.example.ui.theme.CatKostText
import com.example.ui.theme.CatOtherBg
import com.example.ui.theme.CatOtherText
import com.example.ui.theme.CatTransportBg
import com.example.ui.theme.CatTransportText
import com.example.ui.theme.StatusEmptyBg
import com.example.ui.theme.StatusEmptyText
import com.example.ui.theme.StatusLowBg
import com.example.ui.theme.StatusLowText
import com.example.ui.theme.StatusSafeBg
import com.example.ui.theme.StatusSafeText

data class CategoryVisual(
  val icon: ImageVector,
  val background: Color,
  val content: Color,
)

fun StockCategory.visual(): CategoryVisual =
  when (this) {
    StockCategory.MAKAN -> CategoryVisual(Icons.Outlined.Restaurant, CatFoodBg, CatFoodText)
    StockCategory.MANDI -> CategoryVisual(Icons.Outlined.Shower, CatBathBg, CatBathText)
    StockCategory.KEBERSIHAN -> CategoryVisual(Icons.Outlined.CleaningServices, CatCleanBg, CatCleanText)
    StockCategory.LAINNYA -> CategoryVisual(Icons.Outlined.Category, CatOtherBg, CatOtherText)
  }

fun ExpenseCategory.visual(): CategoryVisual =
  when (this) {
    ExpenseCategory.MAKAN -> CategoryVisual(Icons.Outlined.Restaurant, CatFoodBg, CatFoodText)
    ExpenseCategory.TRANSPORTASI -> CategoryVisual(Icons.Outlined.DirectionsBus, CatTransportBg, CatTransportText)
    ExpenseCategory.KEBUTUHAN_KOST -> CategoryVisual(Icons.Outlined.HomeWork, CatKostBg, CatKostText)
    ExpenseCategory.HIBURAN -> CategoryVisual(Icons.Outlined.ConfirmationNumber, CatFunBg, CatFunText)
    ExpenseCategory.LAINNYA -> CategoryVisual(Icons.Outlined.Category, CatOtherBg, CatOtherText)
  }

fun StockStatus.colors(): Pair<Color, Color> =
  when (this) {
    StockStatus.AMAN -> StatusSafeBg to StatusSafeText
    StockStatus.MENIPIS -> StatusLowBg to StatusLowText
    StockStatus.HABIS -> StatusEmptyBg to StatusEmptyText
  }

@Composable
fun FlatCard(
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = modifier,
      shape = RoundedCornerShape(18.dp),
      color = containerColor,
      border = BorderStroke(1.dp, borderColor),
      tonalElevation = 0.dp,
    ) {
      Column(modifier = Modifier.padding(contentPadding), content = content)
    }
  } else {
    Surface(
      modifier = modifier,
      shape = RoundedCornerShape(18.dp),
      color = containerColor,
      border = BorderStroke(1.dp, borderColor),
      tonalElevation = 0.dp,
    ) {
      Column(modifier = Modifier.padding(contentPadding), content = content)
    }
  }
}

@Composable
fun CategoryIconBadge(
  visual: CategoryVisual,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(42.dp)
      .clip(RoundedCornerShape(13.dp))
      .background(visual.background),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = visual.icon,
      contentDescription = null,
      tint = visual.content,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
fun StatusPillButton(
  status: StockStatus,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val (targetBg, targetText) = status.colors()
  val bg by animateColorAsState(targetBg, animationSpec = tween(180), label = "status_bg")
  val textColor by animateColorAsState(targetText, animationSpec = tween(180), label = "status_text")

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(50))
      .clickable(onClick = onClick)
      .padding(horizontal = 2.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .clip(RoundedCornerShape(50))
        .background(bg)
        .padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(textColor)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = status.label,
        style = MaterialTheme.typography.labelMedium,
        color = textColor,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun BudgetProgressBar(
  progress: Float,
  modifier: Modifier = Modifier,
  trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
  val clampedTarget = progress.coerceIn(0f, 1f)
  val animatedProgress by animateFloatAsState(
    targetValue = clampedTarget,
    animationSpec = tween(durationMillis = 350),
    label = "budget_progress",
  )
  val targetColor =
    when {
      progress > 1f -> StatusEmptyText
      progress >= 0.8f -> StatusLowText
      else -> MaterialTheme.colorScheme.primary
    }
  val barColor by animateColorAsState(targetColor, animationSpec = tween(250), label = "budget_bar_color")

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(10.dp)
      .clip(RoundedCornerShape(50))
      .background(trackColor),
  ) {
    if (animatedProgress > 0f) {
      Box(
        modifier = Modifier
          .fillMaxWidth(animatedProgress)
          .fillMaxHeight()
          .clip(RoundedCornerShape(50))
          .background(barColor),
      )
    }
  }
}

@Composable
fun ScreenHeader(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    if (trailing != null) {
      Spacer(modifier = Modifier.width(12.dp))
      trailing()
    }
  }
}

@Composable
fun EmptyStateView(
  @DrawableRes illustrationRes: Int,
  contentDescription: String,
  title: String,
  description: String,
  actionLabel: String? = null,
  actionTestTag: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Image(
      painter = painterResource(id = illustrationRes),
      contentDescription = contentDescription,
      modifier = Modifier
        .size(168.dp)
        .clip(RoundedCornerShape(24.dp)),
      contentScale = ContentScale.Crop,
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = description,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(modifier = Modifier.height(20.dp))
      Button(
        onClick = onAction,
        modifier = Modifier
          .height(48.dp)
          .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Add,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
