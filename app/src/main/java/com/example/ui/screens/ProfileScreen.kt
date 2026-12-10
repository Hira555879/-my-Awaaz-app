package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AwaazPostEntity
import com.example.data.PostAudience
import com.example.ui.AwaazUiState
import com.example.ui.components.NotebookLedgerBox
import com.example.ui.components.formatRelativeTime
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette
import com.example.ui.theme.ThemeAppearanceMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  uiState: AwaazUiState,
  onSaveProfile: (
    displayName: String,
    department: String,
    ageInput: String,
    showAge: Boolean,
    isProfilePrivate: Boolean,
    hideIdentityOnHelp: Boolean,
    defaultAudience: PostAudience,
  ) -> Unit,
  onTogglePrivateProfileNow: () -> Unit,
  onToggleHideIdOnHelpNow: () -> Unit,
  onAcknowledgeUrgentMessage: (messageId: String, reply: String) -> Unit,
  onOpenUrgentMessageSheet: () -> Unit,
  onOpenAdminStoryComposer: () -> Unit,
  onReplayWelcomeVoice: () -> Unit,
  onToggleWelcomeMute: () -> Unit,
  onToggleClickSound: () -> Unit,
  onSetAppearanceMode: (ThemeAppearanceMode) -> Unit,
  onSwitchAccount: (String) -> Unit,
  onLogout: () -> Unit,
  onUnblockUser: (String) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onDeletePost: (String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val account = uiState.activeAccount ?: return

  var nameInput by remember(account.uid, account.displayName) { mutableStateOf(account.displayName) }
  var deptInput by remember(account.uid, account.department) { mutableStateOf(account.department) }
  var ageInput by remember(account.uid, account.age) { mutableStateOf(account.age?.toString().orEmpty()) }
  var showAge by remember(account.uid, account.showAge) { mutableStateOf(account.showAge) }
  var isProfilePrivate by remember(account.uid, account.isProfilePrivate) { mutableStateOf(account.isProfilePrivate) }
  var hideIdentityOnHelp by remember(account.uid, account.hideIdentityOnHelp) { mutableStateOf(account.hideIdentityOnHelp) }
  var defaultAudience by remember(account.uid, account.defaultAudience) {
    mutableStateOf(runCatching { PostAudience.valueOf(account.defaultAudience) }.getOrDefault(PostAudience.PUBLIC))
  }

  var activityTab by remember { mutableIntStateOf(0) } // 0=My Posts, 1=Private, 2=Saved, 3=Orders

  val myPosts = remember(uiState.allVisiblePosts, account.uid) {
    uiState.allVisiblePosts.filter { it.authorUid == account.uid }
  }
  val privateVaultPosts = remember(myPosts) {
    myPosts.filter { it.audience == PostAudience.PRIVATE.name }
  }
  val savedPosts = remember(uiState.allVisiblePosts, uiState.bookmarkedPostIds) {
    uiState.allVisiblePosts.filter { it.id in uiState.bookmarkedPostIds }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Profile Ledger Box (Line-By-Line Inside One Structured Table Box, No Gender)
    item {
      NotebookLedgerBox(
        title = account.displayName,
        subtitle = account.email,
        modifier = Modifier.testTag("profile_lines_summary"),
        trailing = {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(palette.primary),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = account.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
        },
      ) {
        ProfileLineItem(label = "Role", value = if (account.isAdmin) "Campus Admin" else "Campus Student")
        HorizontalDivider(color = palette.border)
        ProfileLineItem(label = "Department", value = account.department)
        HorizontalDivider(color = palette.border)
        ProfileLineItem(
          label = "Age",
          value = if (account.age != null) "${account.age} (${if (account.showAge) "Visible" else "Hidden"})" else "Not set",
        )
        HorizontalDivider(color = palette.border)
        ProfileLineItem(
          label = "Profile Privacy",
          value = if (account.isProfilePrivate) "Private (Hidden from others)" else "Public (Online status visible)",
        )
        HorizontalDivider(color = palette.border)
        ProfileLineItem(
          label = "Help Identity",
          value = if (account.hideIdentityOnHelp) "Hidden when requesting help" else "Shows display name",
        )
        HorizontalDivider(color = palette.border)
        ProfileLineItem(
          label = "Summary",
          value = "${myPosts.size} Posts · ${account.breathingSessionsDone} Calm Sessions · ${uiState.orders.size} Orders",
        )
      }
    }

    // 2. Active-User-Only Privacy Controls Table Box
    item {
      NotebookLedgerBox(
        title = "Your Privacy Controls",
        subtitle = "Accessible only to the currently signed-in account (${account.displayName}).",
        modifier = Modifier.testTag("profile_privacy_section"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
            Column {
              Text("Keep My Profile Private", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
              Text("Hides your profile from online lists and other students", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            }
          }
          Switch(
            checked = account.isProfilePrivate,
            onCheckedChange = {
              isProfilePrivate = !account.isProfilePrivate
              onTogglePrivateProfileNow()
            },
            modifier = Modifier.testTag("profile_private_switch"),
          )
        }
        HorizontalDivider(color = palette.border)

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Hide My ID When Asking for Help", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
            Text("Posts your help or urgent request as Campus Member (ID Hidden)", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
          }
          Switch(
            checked = account.hideIdentityOnHelp,
            onCheckedChange = {
              hideIdentityOnHelp = !account.hideIdentityOnHelp
              onToggleHideIdOnHelpNow()
            },
            modifier = Modifier.testTag("profile_hide_id_switch"),
          )
        }
      }
    }

    // 3. Edit Profile Details Table Box (No Gender)
    item {
      NotebookLedgerBox(
        title = "Edit Profile Details",
        subtitle = "Update your display name, department, optional age, and default post privacy",
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("Display Name") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.primary, unfocusedBorderColor = palette.border),
          )
          OutlinedTextField(
            value = deptInput,
            onValueChange = { deptInput = it },
            label = { Text("Department or Campus Role") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.primary, unfocusedBorderColor = palette.border),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = ageInput,
              onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) ageInput = it },
              label = { Text("Age") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f),
              colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = palette.primary, unfocusedBorderColor = palette.border),
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1.4f),
            ) {
              Text("Show Age on Posts", style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
              Switch(checked = showAge, onCheckedChange = { showAge = it })
            }
          }

          Text("Default Posting Audience", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PostAudience.entries.forEach { audience ->
              val selected = defaultAudience == audience
              AwaazGlowSurface(
                onClick = { defaultAudience = audience },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) palette.softTint else palette.pill,
                border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
              ) {
                Text(
                  text = audience.shortLabel,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = if (selected) palette.primary else palette.textPrimary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
              }
            }
          }

          AwaazGlowButton(
            onClick = {
              onSaveProfile(nameInput, deptInput, ageInput, showAge, isProfilePrivate, hideIdentityOnHelp, defaultAudience)
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("profile_save_button"),
          ) {
            Icon(Icons.Filled.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Profile", color = Color.White, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }

    // 4. Urgent Messages Desk & Admin Stories
    item {
      NotebookLedgerBox(
        title = if (account.isAdmin) "Admin Urgent Inbox (${uiState.urgentMessages.size})" else "My Urgent Requests (${uiState.urgentMessages.size})",
        subtitle = if (account.isAdmin) "Acknowledge incoming urgent messages to confirm help is handled" else "Direct urgent requests sent to campus admins",
        modifier = Modifier.testTag("profile_urgent_section"),
        trailing = {
          AwaazGlowSurface(
            onClick = if (account.isAdmin) onOpenAdminStoryComposer else onOpenUrgentMessageSheet,
            shape = RoundedCornerShape(10.dp),
            color = palette.primary,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (account.isAdmin) Icons.Filled.AutoAwesome else Icons.Filled.SupportAgent,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = if (account.isAdmin) "Add Story" else "New Urgent",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
            }
          }
        },
      ) {
        if (uiState.urgentMessages.isEmpty()) {
          Text(
            text = "No urgent messages yet.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          )
        } else {
          uiState.urgentMessages.forEachIndexed { idx, msg ->
            val isAck = msg.status == "ACKNOWLEDGED"
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("${msg.senderName} · ${msg.urgencyType}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(if (isAck) "ACKNOWLEDGED" else "PENDING", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isAck) palette.primary else palette.liveRed)
              }
              Text(text = msg.messageText, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              if (isAck) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                  Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = palette.primary, modifier = Modifier.size(14.dp))
                  Text("Handled by ${msg.acknowledgedBy}: ${msg.adminReply}", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                }
              } else if (account.isAdmin) {
                AwaazGlowButton(
                  onClick = {
                    onAcknowledgeUrgentMessage(msg.id, "Your request is acknowledged and our campus support team is handling it now.")
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                  modifier = Modifier
                    .height(40.dp)
                    .testTag("ack_urgent_${msg.id}"),
                ) {
                  Text("Acknowledge & Handle", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
              }
            }
            if (idx < uiState.urgentMessages.lastIndex) {
              HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    // 5. Female Welcome Voice, Sounds & Light/Dark Mode ONLY
    item {
      NotebookLedgerBox(
        title = "Voice, Sound & Theme (Light / Dark)",
        subtitle = "Personalized female voice greeting, tap sounds, and display mode",
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
            Text("Female Welcome Voice", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
          }
          Switch(checked = !account.welcomeVoiceMuted, onCheckedChange = { onToggleWelcomeMute() })
        }
        HorizontalDivider(color = palette.border)

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
          AwaazGlowSurface(
            onClick = onReplayWelcomeVoice,
            shape = RoundedCornerShape(12.dp),
            color = palette.softTint,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("profile_replay_voice_button"),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Play Female Welcome Voice", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.primary)
            }
          }
        }
        HorizontalDivider(color = palette.border)

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Button Click Sound Effects", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
          Switch(checked = account.clickSoundEnabled, onCheckedChange = { onToggleClickSound() })
        }
        HorizontalDivider(color = palette.border)

        // STRICTLY Light and Dark ONLY inside Profile
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          listOf(ThemeAppearanceMode.LIGHT, ThemeAppearanceMode.DARK).forEach { mode ->
            val selected = uiState.appearanceMode == mode
            AwaazGlowSurface(
              onClick = { onSetAppearanceMode(mode) },
              shape = RoundedCornerShape(12.dp),
              color = if (selected) palette.primary else palette.pill,
              border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
              modifier = Modifier
                .weight(1f)
                .testTag("profile_theme_${mode.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = if (mode == ThemeAppearanceMode.LIGHT) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                  contentDescription = null,
                  tint = if (selected) Color.White else palette.primary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(mode.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = if (selected) Color.White else palette.textPrimary)
              }
            }
          }
        }
      }
    }

    // 6. Blocked Users Ledger Box
    item {
      NotebookLedgerBox(
        title = "Blocked Users (${uiState.blockedUsers.size})",
        subtitle = "Moderation & harassment protection",
        modifier = Modifier.testTag("profile_blocked_section"),
      ) {
        if (uiState.blockedUsers.isEmpty()) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
            Text("No blocked users. Admins & members can block harassing accounts via post options.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
          }
        } else {
          uiState.blockedUsers.forEachIndexed { idx, blocked ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Block, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(18.dp))
                Column {
                  Text(blocked.blockedName, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                  Text(blocked.reason, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
              }
              AwaazGlowSurface(
                onClick = { onUnblockUser(blocked.blockedUid) },
                shape = RoundedCornerShape(10.dp),
                color = palette.pill,
                border = BorderStroke(1.dp, palette.primary),
              ) {
                Text("Unblock", style = MaterialTheme.typography.labelMedium, color = palette.primary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
              }
            }
            if (idx < uiState.blockedUsers.lastIndex) {
              HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    // 7. Account Switching & Log Out Table Box
    item {
      NotebookLedgerBox(
        title = "Account & Session",
        subtitle = "Switch saved accounts or sign out",
      ) {
        val otherAccounts = uiState.savedAccounts.filter { it.uid != account.uid }
        if (otherAccounts.isNotEmpty()) {
          FlowRow(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            otherAccounts.forEach { other ->
              AwaazGlowSurface(
                onClick = { onSwitchAccount(other.uid) },
                shape = RoundedCornerShape(10.dp),
                color = palette.pill,
                border = BorderStroke(1.dp, palette.border),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                  Text("Switch to ${other.displayName}", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                }
              }
            }
          }
          HorizontalDivider(color = palette.border)
        }

        Box(modifier = Modifier.padding(14.dp)) {
          AwaazGlowSurface(
            onClick = onLogout,
            shape = RoundedCornerShape(12.dp),
            color = palette.liveRed.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, palette.liveRed.copy(alpha = 0.4f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("profile_logout_button"),
          ) {
            Row(
              modifier = Modifier.padding(13.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Log Out / Switch Account", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.liveRed)
            }
          }
        }
      }
    }

    // 8. My Activity Ledger Table Box
    item {
      NotebookLedgerBox(
        title = "My Activity Ledger",
        subtitle = "Posts, private vault, bookmarks, and shop orders",
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          val labels = listOf("Posts (${myPosts.size})", "Private (${privateVaultPosts.size})", "Saved (${savedPosts.size})", "Orders (${uiState.orders.size})")
          labels.forEachIndexed { idx, label ->
            val selected = activityTab == idx
            AwaazGlowSurface(
              onClick = { activityTab = idx },
              shape = RoundedCornerShape(10.dp),
              color = if (selected) palette.primary else palette.pill,
              border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
              modifier = Modifier.weight(1f),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 3.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = if (selected) Color.White else palette.textPrimary, maxLines = 1)
              }
            }
          }
        }
        HorizontalDivider(color = palette.chipOutline)

        if (activityTab == 3) {
          if (uiState.orders.isEmpty()) {
            Text("No orders placed yet.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, modifier = Modifier.padding(14.dp))
          } else {
            uiState.orders.forEachIndexed { idx, order ->
              Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("${order.shopName} · ${order.totalLabel}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                Text("${order.status} · ${formatRelativeTime(order.createdAtMillis)}", style = MaterialTheme.typography.labelSmall, color = palette.primary)
              }
              if (idx < uiState.orders.lastIndex) HorizontalDivider(color = palette.border)
            }
          }
        } else {
          val posts = when (activityTab) {
            0 -> myPosts
            1 -> privateVaultPosts
            else -> savedPosts
          }
          if (posts.isEmpty()) {
            Text("Nothing in this tab yet.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, modifier = Modifier.padding(14.dp))
          } else {
            posts.forEachIndexed { idx, post ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(post.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                  Text("${post.audience} · ${post.likesCount} likes", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  AwaazGlowSurface(onClick = { onOpenPostDetail(post) }, shape = RoundedCornerShape(10.dp), color = palette.pill) {
                    Text("Open", style = MaterialTheme.typography.labelSmall, color = palette.primary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                  }
                  if (post.authorUid == account.uid || account.isAdmin) {
                    AwaazGlowSurface(onClick = { onDeletePost(post.id) }, shape = RoundedCornerShape(10.dp), color = palette.pill) {
                      Text("Delete", style = MaterialTheme.typography.labelSmall, color = palette.liveRed, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                  }
                }
              }
              if (idx < posts.lastIndex) HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(88.dp)) }
  }
}

@Composable
private fun ProfileLineItem(
  label: String,
  value: String,
) {
  val palette = LocalAwaazPalette.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
      color = palette.textSecondary,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
      color = palette.textPrimary,
    )
  }
}
