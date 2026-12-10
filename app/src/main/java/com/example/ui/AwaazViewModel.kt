package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.AuthValidator
import com.example.auth.GoogleAuthClient
import com.example.auth.GoogleSignInOutcome
import com.example.data.AwaazDatabase
import com.example.data.AwaazPostEntity
import com.example.data.AwaazRepository
import com.example.data.BlockedUserEntity
import com.example.data.CampusShop
import com.example.data.CampusShopCatalog
import com.example.data.DailyReminderEntity
import com.example.data.FeatureType
import com.example.data.HomeSupportFocus
import com.example.data.IssueCategory
import com.example.data.OrderFulfillmentType
import com.example.data.PostAudience
import com.example.data.PostCommentEntity
import com.example.data.ShopMenuItem
import com.example.data.ShopOrderEntity
import com.example.data.UrgentMessageEntity
import com.example.data.UserAccountEntity
import com.example.reminders.DailyReminderScheduler
import com.example.ui.theme.AwaazFontPreset
import com.example.ui.theme.AwaazThemePreset
import com.example.ui.theme.ThemeAppearanceMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class GooglePendingProfile(
  val suggestedName: String,
  val email: String,
)

enum class BreathingPhase(val title: String, val instruction: String) {
  IDLE("1-Minute Calm", "One guided session at a time · 4s in, 4s hold, 6s out"),
  INHALE("Inhale Gently", "Breathe in slowly through your nose…"),
  HOLD("Hold Softly", "Keep your shoulders relaxed…"),
  EXHALE("Exhale Slowly", "Release tension softly through your mouth…"),
  COMPLETED("Session Complete", "Well done. Take a calm sip of water."),
}

data class BreathingSessionState(
  val isRunning: Boolean = false,
  val remainingSeconds: Int = 60,
  val totalSeconds: Int = 60,
  val phase: BreathingPhase = BreathingPhase.IDLE,
  val sessionMessage: String? = null,
)

data class CartEntry(
  val item: ShopMenuItem,
  val quantity: Int,
)

data class AwaazUiState(
  val isSessionLoaded: Boolean = false,
  val activeAccount: UserAccountEntity? = null,
  val savedAccounts: List<UserAccountEntity> = emptyList(),
  val onlineUsers: List<UserAccountEntity> = emptyList(),
  val allVisiblePosts: List<AwaazPostEntity> = emptyList(),
  val adminStories: List<AwaazPostEntity> = emptyList(),
  val urgentMessages: List<UrgentMessageEntity> = emptyList(),
  val likedPostIds: Set<String> = emptySet(),
  val bookmarkedPostIds: Set<String> = emptySet(),
  val commentsByPost: Map<String, List<PostCommentEntity>> = emptyMap(),
  val blockedUsers: List<BlockedUserEntity> = emptyList(),
  val reminders: List<DailyReminderEntity> = emptyList(),
  val orders: List<ShopOrderEntity> = emptyList(),
  val shops: List<CampusShop> = CampusShopCatalog.shops,
  val selectedShopId: String = CampusShopCatalog.shops.first().id,
  val selectedShopRadiusMeters: Int = 1000,
  val selectedFulfillmentType: OrderFulfillmentType = OrderFulfillmentType.DELIVERY,
  val cartEntries: List<CartEntry> = emptyList(),
  val selectedSupportFocus: HomeSupportFocus? = HomeSupportFocus.ANXIETY,
  val breathingState: BreathingSessionState = BreathingSessionState(),
  val completedAnxietySteps: Set<Int> = emptySet(),
  val completedStressSteps: Set<Int> = emptySet(),
  val themePreset: AwaazThemePreset = AwaazThemePreset.MAROON_CLASSIC,
  val fontPreset: AwaazFontPreset = AwaazFontPreset.POPPINS_PRO,
  val appearanceMode: ThemeAppearanceMode = ThemeAppearanceMode.LIGHT,
  val googlePendingProfile: GooglePendingProfile? = null,
  val isGoogleBusy: Boolean = false,
  val authErrorMessage: String? = null,
  val snackbarMessage: String? = null,
  val hasPlayedWelcomeThisSession: Boolean = false,
) {
  val isAuthenticated: Boolean get() = activeAccount != null
  val pendingUrgentCount: Int get() = urgentMessages.count { it.status == "PENDING" }
  val cartTotalAmount: Double get() = cartEntries.sumOf { it.item.priceAmount * it.quantity }
  val cartTotalFormatted: String get() = String.format(Locale.US, "OMR %.3f", cartTotalAmount)
  val cartItemCount: Int get() = cartEntries.sumOf { it.quantity }
}

private data class SessionPreferencesState(
  val currentUid: String?,
  val themePreset: AwaazThemePreset,
  val fontPreset: AwaazFontPreset,
  val appearanceMode: ThemeAppearanceMode,
  val selectedShopId: String,
  val selectedShopRadiusMeters: Int,
  val selectedFulfillmentType: OrderFulfillmentType,
  val selectedSupportFocus: HomeSupportFocus?,
  val completedAnxietySteps: Set<Int>,
  val completedStressSteps: Set<Int>,
  val googlePendingProfile: GooglePendingProfile?,
  val isGoogleBusy: Boolean,
  val authErrorMessage: String?,
  val snackbarMessage: String?,
  val hasPlayedWelcomeThisSession: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AwaazViewModel(application: Application) : AndroidViewModel(application) {
  private val appContext = application.applicationContext
  private val prefs = appContext.getSharedPreferences("awaaz_session_prefs", Context.MODE_PRIVATE)
  private val db = AwaazDatabase.getInstance(appContext)
  private val repository = AwaazRepository(db.awaazDao())

  private val currentUidFlow = MutableStateFlow(prefs.getString(KEY_ACTIVE_UID, null))
  private val themePresetFlow = MutableStateFlow(
    runCatching {
      AwaazThemePreset.valueOf(prefs.getString(KEY_THEME_PRESET, AwaazThemePreset.MAROON_CLASSIC.name)!!)
    }.getOrDefault(AwaazThemePreset.MAROON_CLASSIC),
  )
  private val fontPresetFlow = MutableStateFlow(
    runCatching {
      AwaazFontPreset.valueOf(prefs.getString(KEY_FONT_PRESET, AwaazFontPreset.POPPINS_PRO.name)!!)
    }.getOrDefault(AwaazFontPreset.POPPINS_PRO),
  )
  private val appearanceModeFlow = MutableStateFlow(
    runCatching {
      ThemeAppearanceMode.valueOf(prefs.getString(KEY_APPEARANCE_MODE, ThemeAppearanceMode.LIGHT.name)!!)
    }.getOrDefault(ThemeAppearanceMode.LIGHT),
  )

  private val selectedShopIdFlow = MutableStateFlow(CampusShopCatalog.shops.first().id)
  private val selectedShopRadiusFlow = MutableStateFlow(1000)
  private val selectedFulfillmentFlow = MutableStateFlow(OrderFulfillmentType.DELIVERY)
  private val cartFlow = MutableStateFlow<Map<String, Int>>(emptyMap())
  private val breathingFlow = MutableStateFlow(BreathingSessionState())
  private val supportFocusFlow = MutableStateFlow<HomeSupportFocus?>(HomeSupportFocus.ANXIETY)
  private val anxietyStepsFlow = MutableStateFlow<Set<Int>>(emptySet())
  private val stressStepsFlow = MutableStateFlow<Set<Int>>(emptySet())
  private val googlePendingFlow = MutableStateFlow<GooglePendingProfile?>(null)
  private val isGoogleBusyFlow = MutableStateFlow(false)
  private val authErrorFlow = MutableStateFlow<String?>(null)
  private val snackbarFlow = MutableStateFlow<String?>(null)
  private val hasPlayedWelcomeFlow = MutableStateFlow(false)

  private var breathingJob: Job? = null

  private val activeAccountFlow: Flow<UserAccountEntity?> = currentUidFlow.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(null) else repository.observeAccount(uid)
  }

  private val likedPostIdsFlow: Flow<Set<String>> = currentUidFlow.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(emptySet()) else repository.observeLikedPostIds(uid).flatMapLatest { flowOf(it.toSet()) }
  }

  private val bookmarkedPostIdsFlow: Flow<Set<String>> = currentUidFlow.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(emptySet()) else repository.observeBookmarkedPostIds(uid).flatMapLatest { flowOf(it.toSet()) }
  }

  private val blockedUsersFlow: Flow<List<BlockedUserEntity>> = currentUidFlow.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeBlockedUsers(uid)
  }

  private val remindersFlow: Flow<List<DailyReminderEntity>> = currentUidFlow.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeReminders(uid)
  }

  private val ordersFlow: Flow<List<ShopOrderEntity>> = currentUidFlow.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeOrders(uid)
  }

  private val urgentMessagesFlow: Flow<List<UrgentMessageEntity>> = activeAccountFlow.flatMapLatest { acct ->
    when {
      acct == null -> flowOf(emptyList())
      acct.isAdmin -> repository.observeAllUrgentMessages()
      else -> repository.observeUrgentMessagesForSender(acct.uid)
    }
  }

  private val shopPrefsFlow = combine(
    selectedShopIdFlow,
    selectedShopRadiusFlow,
    selectedFulfillmentFlow,
  ) { shopId, radius, fulfillment -> Triple(shopId, radius, fulfillment) }

  private val guidancePrefsFlow = combine(
    supportFocusFlow,
    anxietyStepsFlow,
    stressStepsFlow,
  ) { focus, anxSteps, strSteps -> Triple(focus, anxSteps, strSteps) }

  private val prefsStateFlow: Flow<SessionPreferencesState> = combine(
    currentUidFlow,
    themePresetFlow,
    fontPresetFlow,
    appearanceModeFlow,
    shopPrefsFlow,
    guidancePrefsFlow,
    googlePendingFlow,
    isGoogleBusyFlow,
    authErrorFlow,
    snackbarFlow,
    hasPlayedWelcomeFlow,
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    val shopTriple = values[4] as Triple<String, Int, OrderFulfillmentType>
    @Suppress("UNCHECKED_CAST")
    val guidanceTriple = values[5] as Triple<HomeSupportFocus?, Set<Int>, Set<Int>>
    SessionPreferencesState(
      currentUid = values[0] as String?,
      themePreset = values[1] as AwaazThemePreset,
      fontPreset = values[2] as AwaazFontPreset,
      appearanceMode = values[3] as ThemeAppearanceMode,
      selectedShopId = shopTriple.first,
      selectedShopRadiusMeters = shopTriple.second,
      selectedFulfillmentType = shopTriple.third,
      selectedSupportFocus = guidanceTriple.first,
      completedAnxietySteps = guidanceTriple.second,
      completedStressSteps = guidanceTriple.third,
      googlePendingProfile = values[6] as GooglePendingProfile?,
      isGoogleBusy = values[7] as Boolean,
      authErrorMessage = values[8] as String?,
      snackbarMessage = values[9] as String?,
      hasPlayedWelcomeThisSession = values[10] as Boolean,
    )
  }

  private val dataBundleFlow = combine(
    activeAccountFlow,
    repository.observeAllAccounts(),
    repository.observeAllPosts(),
    repository.observeAllComments(),
    likedPostIdsFlow,
    bookmarkedPostIdsFlow,
    blockedUsersFlow,
    remindersFlow,
    ordersFlow,
    urgentMessagesFlow,
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    DataBundle(
      activeAccount = values[0] as UserAccountEntity?,
      savedAccounts = values[1] as List<UserAccountEntity>,
      allPosts = values[2] as List<AwaazPostEntity>,
      allComments = values[3] as List<PostCommentEntity>,
      likedIds = values[4] as Set<String>,
      bookmarkedIds = values[5] as Set<String>,
      blockedUsers = values[6] as List<BlockedUserEntity>,
      reminders = values[7] as List<DailyReminderEntity>,
      orders = values[8] as List<ShopOrderEntity>,
      urgentMessages = values[9] as List<UrgentMessageEntity>,
    )
  }

  val uiState: StateFlow<AwaazUiState> = combine(
    dataBundleFlow,
    prefsStateFlow,
    cartFlow,
    breathingFlow,
  ) { data, prefState, cartMap, breathing ->
    val blockedUids = data.blockedUsers.map { it.blockedUid }.toSet()
    val adminBlockedUids = data.savedAccounts.filter { it.isBlockedByAdmin }.map { it.uid }.toSet()
    val visiblePosts = repository.filterVisiblePosts(
      posts = data.allPosts,
      viewer = data.activeAccount,
      blockedUids = blockedUids,
      adminBlockedUids = adminBlockedUids,
    )
    val visibleComments = repository.filterVisibleComments(
      comments = data.allComments,
      blockedUids = blockedUids,
      adminBlockedUids = adminBlockedUids,
    ).groupBy { it.postId }

    val onlineUsers = repository.filterOnlineCommunityUsers(
      accounts = data.savedAccounts,
      viewerUid = data.activeAccount?.uid,
      blockedUids = blockedUids,
    )

    val adminStories = visiblePosts.filter {
      it.isAdminImpactStory || it.featureType == FeatureType.STORY.name
    }

    val allItemsById = CampusShopCatalog.shops.flatMap { it.items }.associateBy { it.id }
    val cartEntries = cartMap.mapNotNull { (itemId, qty) ->
      val item = allItemsById[itemId]
      if (item != null && qty > 0) CartEntry(item = item, quantity = qty) else null
    }

    AwaazUiState(
      isSessionLoaded = true,
      activeAccount = data.activeAccount,
      savedAccounts = data.savedAccounts,
      onlineUsers = onlineUsers,
      allVisiblePosts = visiblePosts,
      adminStories = adminStories,
      urgentMessages = data.urgentMessages,
      likedPostIds = data.likedIds,
      bookmarkedPostIds = data.bookmarkedIds,
      commentsByPost = visibleComments,
      blockedUsers = data.blockedUsers,
      reminders = data.reminders,
      orders = data.orders,
      shops = CampusShopCatalog.shops,
      selectedShopId = prefState.selectedShopId,
      selectedShopRadiusMeters = prefState.selectedShopRadiusMeters,
      selectedFulfillmentType = prefState.selectedFulfillmentType,
      cartEntries = cartEntries,
      selectedSupportFocus = prefState.selectedSupportFocus,
      breathingState = breathing,
      completedAnxietySteps = prefState.completedAnxietySteps,
      completedStressSteps = prefState.completedStressSteps,
      themePreset = prefState.themePreset,
      fontPreset = prefState.fontPreset,
      appearanceMode = prefState.appearanceMode,
      googlePendingProfile = prefState.googlePendingProfile,
      isGoogleBusy = prefState.isGoogleBusy,
      authErrorMessage = prefState.authErrorMessage,
      snackbarMessage = prefState.snackbarMessage,
      hasPlayedWelcomeThisSession = prefState.hasPlayedWelcomeThisSession,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000L),
    initialValue = AwaazUiState(),
  )

  private data class DataBundle(
    val activeAccount: UserAccountEntity?,
    val savedAccounts: List<UserAccountEntity>,
    val allPosts: List<AwaazPostEntity>,
    val allComments: List<PostCommentEntity>,
    val likedIds: Set<String>,
    val bookmarkedIds: Set<String>,
    val blockedUsers: List<BlockedUserEntity>,
    val reminders: List<DailyReminderEntity>,
    val orders: List<ShopOrderEntity>,
    val urgentMessages: List<UrgentMessageEntity>,
  )

  // --- Authentication & Multi-Account ---

  fun loginWithEmailAndName(
    name: String,
    email: String,
    ageInput: String = "",
    isAdminLogin: Boolean = false,
  ) {
    if (!AuthValidator.isValidDisplayName(name)) {
      authErrorFlow.value = "Please enter your full display name (at least 2 letters)."
      return
    }
    if (!AuthValidator.isValidEmail(email)) {
      authErrorFlow.value = "Please enter a valid email address."
      return
    }
    val parsedAge = AuthValidator.parseAgeOrNull(ageInput)
    if (ageInput.isNotBlank() && parsedAge == null) {
      authErrorFlow.value = "Please enter a valid age between 14 and 99, or leave it blank."
      return
    }

    authErrorFlow.value = null
    viewModelScope.launch {
      val prevUid = currentUidFlow.value
      if (!prevUid.isNullOrBlank()) repository.setAccountOnline(prevUid, false)
      val account = repository.registerOrLoginAccount(
        displayName = name,
        email = email,
        authProvider = "EMAIL",
        age = parsedAge,
        isAdmin = isAdminLogin,
      )
      if (account.isBlockedByAdmin) {
        authErrorFlow.value = "This account has been blocked by campus administration."
        return@launch
      }
      setActiveUser(account.uid, triggerWelcomeVoice = true)
    }
  }

  fun launchGoogleSignIn(activityContext: Context) {
    authErrorFlow.value = null
    isGoogleBusyFlow.value = true
    viewModelScope.launch {
      val outcome = GoogleAuthClient.signInWithGoogle(activityContext)
      isGoogleBusyFlow.value = false
      when (outcome) {
        is GoogleSignInOutcome.Success -> {
          googlePendingFlow.value = GooglePendingProfile(
            suggestedName = outcome.displayName,
            email = outcome.email,
          )
        }
        GoogleSignInOutcome.Cancelled -> authErrorFlow.value = "Google sign-in was cancelled."
        is GoogleSignInOutcome.MissingConfiguration -> authErrorFlow.value = outcome.message
        is GoogleSignInOutcome.Error -> authErrorFlow.value = outcome.message
      }
    }
  }

  fun confirmGoogleProfile(
    confirmedName: String,
    email: String,
    ageInput: String = "",
  ) {
    if (!AuthValidator.isValidDisplayName(confirmedName)) {
      authErrorFlow.value = "Please confirm a valid display name (at least 2 letters)."
      return
    }
    if (!AuthValidator.isValidEmail(email)) {
      authErrorFlow.value = "Google account email is missing or invalid."
      return
    }
    val parsedAge = AuthValidator.parseAgeOrNull(ageInput)
    authErrorFlow.value = null
    viewModelScope.launch {
      val prevUid = currentUidFlow.value
      if (!prevUid.isNullOrBlank()) repository.setAccountOnline(prevUid, false)
      val account = repository.registerOrLoginAccount(
        displayName = confirmedName,
        email = email,
        authProvider = "GOOGLE",
        age = parsedAge,
      )
      googlePendingFlow.value = null
      setActiveUser(account.uid, triggerWelcomeVoice = true)
    }
  }

  fun cancelGoogleConfirmation() {
    googlePendingFlow.value = null
  }

  fun switchAccount(accountUid: String) {
    viewModelScope.launch {
      val prevUid = currentUidFlow.value
      if (!prevUid.isNullOrBlank()) repository.setAccountOnline(prevUid, false)
      val target = repository.getAccountById(accountUid)
      if (target != null && !target.isBlockedByAdmin) {
        repository.setAccountOnline(target.uid, true)
        setActiveUser(target.uid, triggerWelcomeVoice = true)
      }
    }
  }

  fun logout() {
    viewModelScope.launch {
      val prevUid = currentUidFlow.value
      if (!prevUid.isNullOrBlank()) repository.setAccountOnline(prevUid, false)
      GoogleAuthClient.signOut(appContext)
      prefs.edit().remove(KEY_ACTIVE_UID).apply()
      currentUidFlow.value = null
      googlePendingFlow.value = null
      cartFlow.value = emptyMap()
      stopBreathingSession()
      hasPlayedWelcomeFlow.value = false
      authErrorFlow.value = null
    }
  }

  private fun setActiveUser(uid: String, triggerWelcomeVoice: Boolean) {
    prefs.edit().putString(KEY_ACTIVE_UID, uid).apply()
    currentUidFlow.value = uid
    cartFlow.value = emptyMap()
    if (triggerWelcomeVoice) hasPlayedWelcomeFlow.value = false
  }

  fun markWelcomeVoicePlayed() {
    hasPlayedWelcomeFlow.value = true
  }

  fun clearAuthError() {
    authErrorFlow.value = null
  }

  fun clearSnackbar() {
    snackbarFlow.value = null
  }

  fun showMessage(msg: String) {
    snackbarFlow.value = msg
  }

  // --- Profile & Privacy (Accessible Only to Current User) ---

  fun updateProfileSettings(
    displayName: String,
    department: String,
    ageInput: String,
    showAge: Boolean,
    isProfilePrivate: Boolean,
    hideIdentityOnHelp: Boolean,
    defaultAudience: PostAudience,
  ) {
    val current = uiState.value.activeAccount ?: return
    if (!AuthValidator.isValidDisplayName(displayName)) {
      snackbarFlow.value = "Display name must contain at least 2 letters."
      return
    }
    val parsedAge = AuthValidator.parseAgeOrNull(ageInput)
    if (ageInput.isNotBlank() && parsedAge == null) {
      snackbarFlow.value = "Age must be between 14 and 99."
      return
    }
    viewModelScope.launch {
      repository.updateAccount(
        current.copy(
          displayName = displayName.trim(),
          department = department.trim().ifBlank { "Campus Student" },
          age = parsedAge,
          showAge = showAge && parsedAge != null,
          isProfilePrivate = isProfilePrivate,
          hideIdentityOnHelp = hideIdentityOnHelp,
          defaultAudience = defaultAudience.name,
        ),
      )
      snackbarFlow.value = "Profile settings updated."
    }
  }

  fun toggleCurrentUserPrivateProfile() {
    val current = uiState.value.activeAccount ?: return
    viewModelScope.launch {
      val updated = !current.isProfilePrivate
      repository.updateAccount(current.copy(isProfilePrivate = updated))
      snackbarFlow.value = if (updated) {
        "Your profile is now Private and hidden from other users."
      } else {
        "Your profile visibility is now Public."
      }
    }
  }

  fun toggleCurrentUserHideIdOnHelp() {
    val current = uiState.value.activeAccount ?: return
    viewModelScope.launch {
      val updated = !current.hideIdentityOnHelp
      repository.updateAccount(current.copy(hideIdentityOnHelp = updated))
      snackbarFlow.value = if (updated) {
        "Hidden ID mode enabled when requesting help."
      } else {
        "Your name will appear on help requests."
      }
    }
  }

  fun toggleAvailableToHelp() {
    val current = uiState.value.activeAccount ?: return
    viewModelScope.launch {
      val updated = !current.isAvailableToHelp
      repository.setAvailableToHelp(current.uid, updated)
      snackbarFlow.value = if (updated) {
        "I Can Help is now LIVE — online peers can see you're free to help."
      } else {
        "I Can Help turned OFF."
      }
    }
  }

  fun toggleWelcomeVoiceMute() {
    val current = uiState.value.activeAccount ?: return
    viewModelScope.launch {
      repository.updateAccount(current.copy(welcomeVoiceMuted = !current.welcomeVoiceMuted))
    }
  }

  fun toggleClickSoundEnabled() {
    val current = uiState.value.activeAccount ?: return
    viewModelScope.launch {
      repository.updateAccount(current.copy(clickSoundEnabled = !current.clickSoundEnabled))
    }
  }

  fun setThemePreset(preset: AwaazThemePreset) {
    prefs.edit().putString(KEY_THEME_PRESET, preset.name).apply()
    themePresetFlow.value = preset
  }

  fun setFontPreset(preset: AwaazFontPreset) {
    prefs.edit().putString(KEY_FONT_PRESET, preset.name).apply()
    fontPresetFlow.value = preset
  }

  fun setAppearanceMode(mode: ThemeAppearanceMode) {
    prefs.edit().putString(KEY_APPEARANCE_MODE, mode.name).apply()
    appearanceModeFlow.value = mode
  }

  fun toggleLightDarkQuick() {
    val next = if (appearanceModeFlow.value == ThemeAppearanceMode.DARK) {
      ThemeAppearanceMode.LIGHT
    } else {
      ThemeAppearanceMode.DARK
    }
    setAppearanceMode(next)
  }

  // --- Home Support Focus (Separate Anxiety, Stress, Study, Family) ---

  fun selectSupportFocus(focus: HomeSupportFocus) {
    supportFocusFlow.value = if (supportFocusFlow.value == focus) null else focus
  }

  fun openAnxietySupportMode() {
    supportFocusFlow.value = HomeSupportFocus.ANXIETY
  }

  fun toggleAnxietyStep(index: Int) {
    val current = anxietyStepsFlow.value
    anxietyStepsFlow.value = if (index in current) current - index else current + index
  }

  fun toggleStressStep(index: Int) {
    val current = stressStepsFlow.value
    stressStepsFlow.value = if (index in current) current - index else current + index
  }

  // --- Community, Stories, Gratitude & Blocking ---

  fun createPost(
    featureType: FeatureType,
    issueCategory: IssueCategory,
    title: String,
    body: String,
    audience: PostAudience,
    hideIdentity: Boolean,
    imageUri: String?,
    allowComments: Boolean,
    locationLabel: String,
    contactInfo: String,
    targetAmount: String,
  ) {
    val current = uiState.value.activeAccount ?: return
    if (title.trim().isEmpty() || body.trim().isEmpty()) {
      snackbarFlow.value = "Please enter both a title and details before posting."
      return
    }
    val isStoryByAdmin = featureType == FeatureType.STORY && current.isAdmin
    if (featureType == FeatureType.STORY && !current.isAdmin) {
      snackbarFlow.value = "Only campus admins can publish official impact stories."
      return
    }
    viewModelScope.launch {
      repository.createPost(
        author = current,
        featureType = featureType,
        issueCategory = issueCategory,
        title = title,
        body = body,
        audience = audience,
        hideIdentity = hideIdentity,
        isAdminImpactStory = isStoryByAdmin,
        imageUri = imageUri,
        allowComments = allowComments,
        locationLabel = locationLabel,
        contactInfo = contactInfo,
        targetAmount = targetAmount,
      )
      snackbarFlow.value = if (isStoryByAdmin) {
        "Impact story published."
      } else {
        "Posted to ${featureType.label}."
      }
    }
  }

  fun postQuickThankYouAll(message: String, hideIdentity: Boolean) {
    val current = uiState.value.activeAccount ?: return
    val cleanMsg = message.trim()
    if (cleanMsg.isEmpty()) {
      snackbarFlow.value = "Please write a brief thank you note."
      return
    }
    viewModelScope.launch {
      repository.createPost(
        author = current,
        featureType = FeatureType.THANK_YOU,
        issueCategory = IssueCategory.NONE,
        title = "Thank You All!",
        body = cleanMsg,
        audience = PostAudience.PUBLIC,
        hideIdentity = hideIdentity,
      )
      snackbarFlow.value = "Your gratitude note has been shared with the community."
    }
  }

  fun updatePostAudience(postId: String, newAudience: PostAudience) {
    val uid = uiState.value.activeAccount?.uid ?: return
    viewModelScope.launch {
      repository.updatePostAudience(postId, uid, newAudience)
      snackbarFlow.value = "Post privacy updated."
    }
  }

  fun deletePost(postId: String) {
    val current = uiState.value.activeAccount ?: return
    viewModelScope.launch {
      repository.deletePost(postId, current)
      snackbarFlow.value = "Post removed."
    }
  }

  fun toggleLike(postId: String) {
    val uid = uiState.value.activeAccount?.uid ?: return
    viewModelScope.launch { repository.toggleLike(postId, uid) }
  }

  fun toggleBookmark(postId: String) {
    val uid = uiState.value.activeAccount?.uid ?: return
    viewModelScope.launch { repository.toggleBookmark(postId, uid) }
  }

  fun addComment(postId: String, text: String) {
    val current = uiState.value.activeAccount ?: return
    if (text.trim().isEmpty()) return
    viewModelScope.launch { repository.addComment(postId, current, text) }
  }

  fun blockUser(blockedUid: String, blockedName: String, reason: String = "Inappropriate behavior or harassment") {
    val current = uiState.value.activeAccount ?: return
    if (current.uid == blockedUid) {
      snackbarFlow.value = "You cannot block your own account."
      return
    }
    viewModelScope.launch {
      repository.blockUser(current, blockedUid, blockedName, reason)
      snackbarFlow.value = if (current.isAdmin) {
        "$blockedName has been blocked by Admin."
      } else {
        "$blockedName blocked and hidden."
      }
    }
  }

  fun unblockUser(blockedUid: String) {
    val current = uiState.value.activeAccount ?: return
    viewModelScope.launch {
      repository.unblockUser(current, blockedUid)
      snackbarFlow.value = "User unblocked."
    }
  }

  // --- Urgent Messaging System (Direct to Admin + Acknowledge) ---

  fun sendUrgentMessage(urgencyType: String, messageText: String, hideIdentity: Boolean) {
    val current = uiState.value.activeAccount ?: return
    if (messageText.trim().isEmpty()) {
      snackbarFlow.value = "Please describe what urgent help you need."
      return
    }
    viewModelScope.launch {
      repository.sendUrgentMessage(current, urgencyType, messageText, hideIdentity)
      snackbarFlow.value = "Urgent message sent directly to Admin."
    }
  }

  fun acknowledgeUrgentMessage(messageId: String, adminReply: String) {
    val current = uiState.value.activeAccount ?: return
    if (!current.isAdmin) return
    viewModelScope.launch {
      repository.acknowledgeUrgentMessage(messageId, current, adminReply)
      snackbarFlow.value = "Urgent request acknowledged and confirmed as being handled."
    }
  }

  // --- Daily Reminders ---

  fun saveReminder(
    existingId: String? = null,
    title: String,
    message: String,
    hour: Int,
    minute: Int,
    isEnabled: Boolean = true,
  ) {
    val uid = uiState.value.activeAccount?.uid ?: return
    val cleanTitle = title.trim().ifEmpty { "Daily Calm Check-In" }
    val cleanMessage = message.trim().ifEmpty { "Pause for a 1-minute breath and sip water." }
    viewModelScope.launch {
      val existing = existingId?.let { repository.getReminderById(it) }
      val reminder = DailyReminderEntity(
        id = existing?.id ?: "rem_${UUID.randomUUID().toString().take(10)}",
        userUid = uid,
        title = cleanTitle,
        message = cleanMessage,
        hour = hour.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59),
        isEnabled = isEnabled,
        lastCompletedDate = existing?.lastCompletedDate.orEmpty(),
      )
      repository.upsertReminder(reminder)
      DailyReminderScheduler.scheduleReminder(appContext, reminder)
      snackbarFlow.value = if (isEnabled) {
        String.format(Locale.US, "Reminder scheduled for %02d:%02d.", reminder.hour, reminder.minute)
      } else {
        "Reminder saved (paused)."
      }
    }
  }

  fun toggleReminderEnabled(reminder: DailyReminderEntity) {
    viewModelScope.launch {
      val updated = reminder.copy(isEnabled = !reminder.isEnabled)
      repository.upsertReminder(updated)
      DailyReminderScheduler.scheduleReminder(appContext, updated)
    }
  }

  fun markReminderCompletedToday(reminder: DailyReminderEntity) {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val updatedDate = if (reminder.lastCompletedDate == today) "" else today
    viewModelScope.launch {
      repository.upsertReminder(reminder.copy(lastCompletedDate = updatedDate))
      if (updatedDate.isNotEmpty()) {
        snackbarFlow.value = "Daily check-in marked complete."
      }
    }
  }

  fun deleteReminder(reminder: DailyReminderEntity) {
    val uid = uiState.value.activeAccount?.uid ?: return
    viewModelScope.launch {
      DailyReminderScheduler.cancelReminder(appContext, reminder)
      repository.deleteReminder(reminder.id, uid)
      snackbarFlow.value = "Reminder deleted."
    }
  }

  // --- 1-Minute Guided Breathing (Strictly One Session at a Time) ---

  fun startOneMinuteBreathing() {
    if (breathingFlow.value.isRunning) {
      breathingFlow.value = breathingFlow.value.copy(
        sessionMessage = "Only one guided breathing session can run at a time.",
      )
      return
    }
    breathingJob?.cancel()
    breathingJob = viewModelScope.launch {
      breathingFlow.value = BreathingSessionState(
        isRunning = true,
        remainingSeconds = 60,
        totalSeconds = 60,
        phase = BreathingPhase.INHALE,
      )
      for (sec in 60 downTo 1) {
        val elapsed = 60 - sec
        val cyclePos = elapsed % 14
        val phase = when {
          cyclePos < 4 -> BreathingPhase.INHALE
          cyclePos < 8 -> BreathingPhase.HOLD
          else -> BreathingPhase.EXHALE
        }
        breathingFlow.value = BreathingSessionState(
          isRunning = true,
          remainingSeconds = sec,
          totalSeconds = 60,
          phase = phase,
        )
        delay(1000L)
      }
      val uid = currentUidFlow.value
      if (!uid.isNullOrBlank()) repository.incrementBreathingCount(uid)
      breathingFlow.value = BreathingSessionState(
        isRunning = false,
        remainingSeconds = 0,
        totalSeconds = 60,
        phase = BreathingPhase.COMPLETED,
        sessionMessage = "1-minute calm session completed.",
      )
    }
  }

  fun stopBreathingSession() {
    breathingJob?.cancel()
    breathingJob = null
    breathingFlow.value = BreathingSessionState()
  }

  // --- Shop & Fulfillment (Shop Pickup vs Campus Delivery) ---

  fun selectShop(shopId: String) {
    selectedShopIdFlow.value = shopId
  }

  fun selectShopRadius(radiusMeters: Int) {
    selectedShopRadiusFlow.value = radiusMeters
  }

  fun selectFulfillmentType(type: OrderFulfillmentType) {
    selectedFulfillmentFlow.value = type
  }

  fun addToCart(item: ShopMenuItem) {
    val current = cartFlow.value.toMutableMap()
    val existingShopId = current.keys.firstOrNull()?.let { existingId ->
      CampusShopCatalog.shops.firstOrNull { shop -> shop.items.any { it.id == existingId } }?.id
    }
    if (existingShopId != null && existingShopId != item.shopId) {
      current.clear()
      snackbarFlow.value = "Switched cart to ${CampusShopCatalog.shops.first { it.id == item.shopId }.name}."
    }
    current[item.id] = (current[item.id] ?: 0) + 1
    cartFlow.value = current
    selectedShopIdFlow.value = item.shopId
  }

  fun decrementCartItem(itemId: String) {
    val current = cartFlow.value.toMutableMap()
    val qty = current[itemId] ?: 0
    if (qty <= 1) current.remove(itemId) else current[itemId] = qty - 1
    cartFlow.value = current
  }

  fun placeOrder(
    fulfillmentType: OrderFulfillmentType,
    deliveryLocation: String,
  ) {
    val uid = uiState.value.activeAccount?.uid ?: return
    val entries = uiState.value.cartEntries
    if (entries.isEmpty()) {
      snackbarFlow.value = "Your cart is empty."
      return
    }
    val shop = CampusShopCatalog.shops.firstOrNull { it.id == entries.first().item.shopId } ?: return
    val summary = entries.joinToString(", ") { "${it.quantity}× ${it.item.name}" }
    val total = uiState.value.cartTotalFormatted
    val cleanLocation = deliveryLocation.trim().ifEmpty { "Main Student Plaza" }

    viewModelScope.launch {
      val order = repository.placeShopOrder(
        userUid = uid,
        shop = shop,
        itemsSummary = summary,
        totalLabel = total,
        fulfillmentType = fulfillmentType,
        deliveryLocation = cleanLocation,
      )
      cartFlow.value = emptyMap()
      snackbarFlow.value = order.status
    }
  }

  companion object {
    private const val KEY_ACTIVE_UID = "active_uid"
    private const val KEY_THEME_PRESET = "theme_preset"
    private const val KEY_FONT_PRESET = "font_preset"
    private const val KEY_APPEARANCE_MODE = "appearance_mode"
  }
}
