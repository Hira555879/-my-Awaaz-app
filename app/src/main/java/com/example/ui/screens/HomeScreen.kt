package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AwaazPostEntity
import com.example.data.DailyReminderEntity
import com.example.data.FeatureType
import com.example.data.HomeGuidanceCatalog
import com.example.data.HomeSupportFocus
import com.example.ui.AwaazUiState
import com.example.ui.components.NotebookLedgerBox
import com.example.ui.components.formatRelativeTime
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
  uiState: AwaazUiState,
  onOpenShop: () -> Unit,
  onOpenCommunity: (FeatureType?) -> Unit,
  onOpenThankYouWall: () -> Unit,
  onOpenCreatePost: (FeatureType) -> Unit,
  onOpenUrgentMessageSheet: () -> Unit,
  onOpenStory: (AwaazPostEntity) -> Unit,
  onStartBreathing: () -> Unit,
  onStopBreathing: () -> Unit,
  onOpenReminderSheet: (DailyReminderEntity?) -> Unit,
  onToggleReminder: (DailyReminderEntity) -> Unit,
  onCompleteReminderToday: (DailyReminderEntity) -> Unit,
  onDeleteReminder: (DailyReminderEntity) -> Unit,
  onSelectSupportFocus: (HomeSupportFocus) -> Unit,
  onToggleAnxietyStep: (Int) -> Unit,
  onToggleStressStep: (Int) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val context = LocalContext.current

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) {
    onOpenReminderSheet(null)
  }

  fun requestNotificationAndOpenReminder() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        return
      }
    }
    onOpenReminderSheet(null)
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Original Hero Safe-Space Banner ("You are not alone" / "Urgent Help")
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.primaryDark,
        shadowElevation = 2.dp,
        modifier = Modifier
          .fillMaxWidth()
          .height(198.dp),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Image(
            painter = painterResource(id = R.drawable.img_hero_student),
            contentDescription = "Friendly student support",
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  0.0f to palette.primaryDark,
                  0.45f to palette.primary.copy(alpha = 0.94f),
                  0.68f to palette.primary.copy(alpha = 0.44f),
                  0.90f to Color.Transparent,
                  1.0f to Color.Transparent,
                ),
              ),
          )
          Column(
            modifier = Modifier
              .fillMaxHeight()
              .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "You are not alone",
                style = MaterialTheme.typography.headlineSmall.copy(
                  fontWeight = FontWeight.Black,
                  fontSize = 24.sp,
                ),
                color = Color.White,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "You're safe here.\nReach an admin directly anytime.",
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontWeight = FontWeight.Medium,
                  lineHeight = 20.sp,
                ),
                color = Color.White.copy(alpha = 0.92f),
              )
            }

            AwaazGlowSurface(
              onClick = onOpenUrgentMessageSheet,
              shape = RoundedCornerShape(50),
              color = Color.White,
              shadowElevation = 2.dp,
              modifier = Modifier
                .height(44.dp)
                .testTag("hero_talk_now_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Headphones,
                  contentDescription = null,
                  tint = palette.primaryDark,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Urgent Help",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = palette.primaryDark,
                )
              }
            }
          }
        }
      }
    }

    // 2. Structured Support Table: Separate Anxiety, Stress, Study, and Family Options
    item {
      NotebookLedgerBox(
        title = "Support & Wellness Directory",
        subtitle = "Select Anxiety, Stress, Study, or Family — each line has structured guidance.",
        modifier = Modifier.testTag("home_support_focus_card"),
      ) {
        // Row of 4 distinct tabs: Anxiety | Stress | Study | Family
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          HomeSupportFocus.entries.forEach { focus ->
            val selected = uiState.selectedSupportFocus == focus
            val icon = when (focus) {
              HomeSupportFocus.ANXIETY -> Icons.Filled.Spa
              HomeSupportFocus.STRESS -> Icons.Filled.Psychology
              HomeSupportFocus.STUDY -> Icons.Filled.MenuBook
              HomeSupportFocus.FAMILY -> Icons.Filled.Home
            }
            AwaazGlowSurface(
              onClick = { onSelectSupportFocus(focus) },
              shape = RoundedCornerShape(12.dp),
              color = if (selected) palette.primary else palette.pill,
              border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
              modifier = Modifier
                .weight(1f)
                .testTag("support_focus_${focus.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = focus.title,
                  tint = if (selected) Color.White else palette.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = focus.title,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (selected) Color.White else palette.textPrimary,
                  maxLines = 1,
                )
              }
            }
          }
        }

        AnimatedVisibility(visible = uiState.selectedSupportFocus != null) {
          val activeFocus = uiState.selectedSupportFocus
          Column(modifier = Modifier.fillMaxWidth().testTag("support_guidance_panel")) {
            HorizontalDivider(thickness = 1.dp, color = palette.chipOutline)
            when (activeFocus) {
              HomeSupportFocus.ANXIETY -> {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.pill.copy(alpha = 0.6f))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.SelfImprovement, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                  Text(
                    text = "Steps to Alleviate Anxiety",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                  )
                }
                HorizontalDivider(color = palette.border)
                HomeGuidanceCatalog.anxietySteps.forEachIndexed { idx, step ->
                  val checked = idx in uiState.completedAnxietySteps
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable { onToggleAnxietyStep(idx) }
                      .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Checkbox(checked = checked, onCheckedChange = { onToggleAnxietyStep(idx) })
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(step.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                      Text(step.detail, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                  }
                  HorizontalDivider(color = palette.border)
                }
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  AwaazGlowButton(
                    onClick = onStartBreathing,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                    modifier = Modifier.weight(1f),
                  ) {
                    Text("1-Min Breathing", color = Color.White, style = MaterialTheme.typography.labelMedium)
                  }
                  AwaazGlowSurface(
                    onClick = onOpenUrgentMessageSheet,
                    shape = RoundedCornerShape(14.dp),
                    color = palette.pill,
                    border = BorderStroke(1.dp, palette.primary),
                    modifier = Modifier
                      .weight(1f)
                      .height(42.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                      Text("Message Admin", color = palette.primary, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                  }
                }
              }

              HomeSupportFocus.STRESS -> {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.pill.copy(alpha = 0.6f))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.Psychology, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                  Text(
                    text = "Steps to Relieve Daily Stress",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                  )
                }
                HorizontalDivider(color = palette.border)
                HomeGuidanceCatalog.stressSteps.forEachIndexed { idx, step ->
                  val checked = idx in uiState.completedStressSteps
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable { onToggleStressStep(idx) }
                      .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Checkbox(checked = checked, onCheckedChange = { onToggleStressStep(idx) })
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(step.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                      Text(step.detail, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                  }
                  HorizontalDivider(color = palette.border)
                }
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  AwaazGlowButton(
                    onClick = onStartBreathing,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                    modifier = Modifier.weight(1f),
                  ) {
                    Text("Take 1-Min Pause", color = Color.White, style = MaterialTheme.typography.labelMedium)
                  }
                  AwaazGlowSurface(
                    onClick = { onOpenCreatePost(FeatureType.HELP) },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.pill,
                    border = BorderStroke(1.dp, palette.primary),
                    modifier = Modifier
                      .weight(1f)
                      .height(42.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                      Text("Ask Community", color = palette.primary, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                  }
                }
              }

              HomeSupportFocus.STUDY -> {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.pill.copy(alpha = 0.6f))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.MenuBook, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                  Text(
                    text = "Effective Study Techniques",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                  )
                }
                HorizontalDivider(color = palette.border)
                HomeGuidanceCatalog.studyTechniques.forEach { technique ->
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Text(technique.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Text(technique.detail, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                  }
                  HorizontalDivider(color = palette.border)
                }
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                  AwaazGlowButton(
                    onClick = { onOpenCommunity(FeatureType.NOTES) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text("Open Study Notes in Community", color = Color.White, style = MaterialTheme.typography.labelMedium)
                  }
                }
              }

              HomeSupportFocus.FAMILY -> {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.pill.copy(alpha = 0.6f))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.Home, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                  Text(
                    text = "Family Balance & Communication",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                  )
                }
                HorizontalDivider(color = palette.border)
                HomeGuidanceCatalog.familyGuidance.forEach { tip ->
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Text(tip.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    Text(tip.detail, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                  }
                  HorizontalDivider(color = palette.border)
                }
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                  AwaazGlowButton(
                    onClick = onOpenUrgentMessageSheet,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text("Request Confidential Admin Support", color = Color.White, style = MaterialTheme.typography.labelMedium)
                  }
                }
              }

              null -> Unit
            }
          }
        }
      }
    }

    // 3. Structured 2-Column Table Row: Shop & Map + 1-Min Guided Breathing
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          onClick = onOpenShop,
          shape = RoundedCornerShape(16.dp),
          color = palette.card,
          border = BorderStroke(1.2.dp, palette.chipOutline),
          modifier = Modifier
            .weight(1f)
            .testTag("home_shop_card"),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(palette.softTint.copy(alpha = 0.72f))
                .padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Filled.Storefront, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
              Text("Shop & Map", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
            HorizontalDivider(color = palette.chipOutline)
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text("All ${uiState.shops.size} surrounding campus shops", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = palette.primary)
              Text("Choose Shop Pickup or Delivery right to you.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
          }
        }

        val breathing = uiState.breathingState
        val progress = if (breathing.isRunning) (60 - breathing.remainingSeconds) / 60f else 0.60f
        val animatedProgress by animateFloatAsState(targetValue = progress, label = "breathing_arc")

        Surface(
          onClick = { if (breathing.isRunning) onStopBreathing() else onStartBreathing() },
          shape = RoundedCornerShape(16.dp),
          color = palette.card,
          border = BorderStroke(1.2.dp, if (breathing.isRunning) palette.primary else palette.chipOutline),
          modifier = Modifier
            .weight(1f)
            .testTag("home_breathing_card"),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(palette.softTint.copy(alpha = 0.72f))
                .padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Filled.Air, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
              Text("1-Min Calm", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
            HorizontalDivider(color = palette.chipOutline)
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                  val stroke = 5.dp.toPx()
                  val diameter = size.minDimension - stroke
                  val topLeft = Offset(stroke / 2f, stroke / 2f)
                  drawArc(
                    color = palette.border,
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                  )
                  drawArc(
                    color = palette.primary,
                    startAngle = 140f,
                    sweepAngle = 260f * animatedProgress.coerceIn(0.05f, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                  )
                }
                Text(
                  text = if (breathing.isRunning) "${breathing.remainingSeconds}s" else "Start",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = palette.textPrimary,
                )
              }
              Text(
                text = breathing.phase.title,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    // 4. Stories of Help (Admin Impact Stories) in a Notebook Table Box
    item {
      NotebookLedgerBox(
        title = "Stories of Help",
        subtitle = "Admin stories showing how students are supported through AWAAZ",
        modifier = Modifier.testTag("home_stories_section"),
        trailing = if (uiState.activeAccount?.isAdmin == true) {
          {
            AwaazGlowSurface(
              onClick = { onOpenCreatePost(FeatureType.STORY) },
              shape = RoundedCornerShape(10.dp),
              color = palette.primary,
              modifier = Modifier.testTag("home_add_story_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Post Story", style = MaterialTheme.typography.labelSmall, color = Color.White)
              }
            }
          }
        } else {
          null
        },
      ) {
        if (uiState.adminStories.isEmpty()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
            Text(
              text = if (uiState.activeAccount?.isAdmin == true) {
                "Tap 'Post Story' above to share a real student impact story."
              } else {
                "Official admin impact stories showing real help outcomes will appear here."
              },
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        } else {
          uiState.adminStories.forEachIndexed { index, story ->
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenStory(story) }
                .padding(horizontal = 14.dp, vertical = 11.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = story.title,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = palette.textPrimary,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = formatRelativeTime(story.createdAtMillis),
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.textSecondary,
                )
              }
              Text(
                text = story.body,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (index < uiState.adminStories.lastIndex) {
              HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    // 5. Urgent Admin Help Desk Table Box
    item {
      NotebookLedgerBox(
        title = "Urgent Admin Help Desk",
        subtitle = "Send an urgent help message directly to campus admins (ID optional)",
        modifier = Modifier.testTag("home_urgent_help_card"),
        trailing = {
          AwaazGlowButton(
            onClick = onOpenUrgentMessageSheet,
            colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
            modifier = Modifier.height(38.dp),
          ) {
            Text("Send Urgent", color = Color.White, style = MaterialTheme.typography.labelSmall)
          }
        },
      ) {
        val recentUrgent = uiState.urgentMessages.firstOrNull()
        if (recentUrgent == null) {
          Text(
            text = "No active urgent messages. Tap 'Send Urgent' anytime if you need immediate admin assistance.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          )
        } else {
          val isAck = recentUrgent.status == "ACKNOWLEDGED"
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = if (isAck) Icons.Filled.CheckCircle else Icons.Filled.SupportAgent,
              contentDescription = null,
              tint = palette.primary,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = if (isAck) "Acknowledged by Admin · Being Handled" else "Sent to Admin · Pending Acknowledgement",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.primary,
              )
              Text(
                text = if (isAck && recentUrgent.adminReply.isNotBlank()) recentUrgent.adminReply else recentUrgent.messageText,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textPrimary,
              )
            }
          }
        }
      }
    }

    // 6. Daily Reminder Ledger Table Box
    item {
      val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
      NotebookLedgerBox(
        title = "Daily Reminder Ledger",
        subtitle = "Local daily alarms for check-ins, study breaks, and hydration",
        modifier = Modifier.testTag("home_daily_reminder_card"),
        trailing = {
          AwaazGlowButton(
            onClick = { requestNotificationAndOpenReminder() },
            colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
            modifier = Modifier
              .height(38.dp)
              .testTag("home_add_reminder_button"),
          ) {
            Icon(Icons.Filled.Alarm, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Set", color = Color.White, style = MaterialTheme.typography.labelSmall)
          }
        },
      ) {
        if (uiState.reminders.isEmpty()) {
          Text(
            text = "No daily reminders set yet. Tap Set to schedule a daily calm check-in.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          )
        } else {
          uiState.reminders.forEachIndexed { index, reminder ->
            val isDoneToday = reminder.lastCompletedDate == todayKey
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              IconButton(
                onClick = { onCompleteReminderToday(reminder) },
                modifier = Modifier.size(38.dp),
              ) {
                Icon(
                  imageVector = if (isDoneToday) Icons.Filled.CheckCircle else Icons.Filled.Check,
                  contentDescription = "Mark reminder done today",
                  tint = if (isDoneToday) palette.primary else palette.textSecondary,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = String.format(Locale.US, "%02d:%02d · %s", reminder.hour, reminder.minute, reminder.title),
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = palette.textPrimary,
                )
                Text(
                  text = if (isDoneToday) "Completed today · ${reminder.message}" else reminder.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = if (isDoneToday) palette.primary else palette.textSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Switch(checked = reminder.isEnabled, onCheckedChange = { onToggleReminder(reminder) })
              IconButton(onClick = { onDeleteReminder(reminder) }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete reminder", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
              }
            }
            if (index < uiState.reminders.lastIndex) {
              HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    // 7. Explore AWAAZ Directory in a Clean Notebook Table Box (Lines Between Every Option)
    item {
      val exploreItems = listOf(
        Triple("Lost & Found", "Report missing IDs, books, or items recovered on campus.", Icons.Filled.Backpack) to { onOpenCommunity(FeatureType.LOST_FOUND) },
        Triple("Shop & Map", "Browse all nearby shops on our custom map with pickup or delivery.", Icons.Filled.Storefront) to onOpenShop,
        Triple("Study Notes", "Share and request lecture notes and exam study guides.", Icons.AutoMirrored.Rounded.MenuBook) to { onOpenCommunity(FeatureType.NOTES) },
        Triple("Foundation", "Student tuition support, book grants, and verified aid.", Icons.Filled.VolunteerActivism) to { onOpenCommunity(FeatureType.FUNDRAISING) },
        Triple("Any Other Help", "Ask peers or admins for help (optional hidden ID).", Icons.Filled.SupportAgent) to { onOpenCommunity(FeatureType.HELP) },
        Triple("Thank You Wall", "Read and post gratitude notes after receiving help.", Icons.Filled.Favorite) to onOpenThankYouWall,
      )

      NotebookLedgerBox(
        title = "Explore AWAAZ",
        subtitle = "Structured campus services & community directory",
        modifier = Modifier.testTag("home_explore_options_card"),
      ) {
        exploreItems.forEachIndexed { index, (meta, action) ->
          val (title, subtitle, icon) = meta
          HomeLedgerRow(
            title = title,
            subtitle = subtitle,
            icon = icon,
            onClick = action,
          )
          if (index < exploreItems.lastIndex) {
            HorizontalDivider(color = palette.border)
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(88.dp)) }
  }
}

@Composable
private fun HomeLedgerRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp)
      .testTag("home_option_${title.lowercase().replace(" ", "_")}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(palette.softTint),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = title, tint = palette.primary, modifier = Modifier.size(18.dp))
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary,
      )
    }
    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = palette.textSecondary)
  }
}
