package com.example.ui

import android.app.Activity
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ThemeUnlockRepository
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * State representing an active prompt to unlock a premium theme.
 */
data class ThemeUnlockPrompt(
  val themeId: String,
  val themeName: String
)

/**
 * ThemeViewModel
 *
 * Coordinates AdMob Rewarded Video ad loading, state observation, and 24-hour DataStore persistence
 * for premium themes in Lucid Wake.
 *
 * AdMob Official Test Rewarded Ad Unit ID: ca-app-pub-3940256099942544/5224354917
 */
class ThemeViewModel(application: Application) : AndroidViewModel(application) {

  companion object {
    private const val TAG = "ThemeViewModel"

    // Official Google AdMob Rewarded Video Test Ad Unit ID
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
  }

  private val repository = ThemeUnlockRepository(application.applicationContext)

  // Evaluates whether the global 24-hour premium unlock window is currently active
  val isPremiumUnlocked: StateFlow<Boolean> = repository.isGlobalPremiumUnlocked
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = false
    )

  // AdMob Rewarded Ad instance reference
  private var rewardedAd: RewardedAd? = null

  // Observes if an ad is cached and ready to show
  private val _isAdLoaded = MutableStateFlow(false)
  val isAdLoaded: StateFlow<Boolean> = _isAdLoaded.asStateFlow()

  // Observes background ad loading progress
  private val _isAdLoading = MutableStateFlow(false)
  val isAdLoading: StateFlow<Boolean> = _isAdLoading.asStateFlow()

  // Controls the display of the PremiumUnlockDialog
  private val _unlockPrompt = MutableStateFlow<ThemeUnlockPrompt?>(null)
  val unlockPrompt: StateFlow<ThemeUnlockPrompt?> = _unlockPrompt.asStateFlow()

  // Optional toast / message event for UI
  private val _userMessage = MutableStateFlow<String?>(null)
  val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

  init {
    // Preload the first rewarded ad in the background when the ViewModel initializes
    preloadRewardedAd()
  }

  /**
   * Preloads an AdMob rewarded ad without blocking the main UI thread.
   */
  fun preloadRewardedAd() {
    if (_isAdLoaded.value || _isAdLoading.value) {
      Log.d(TAG, "Ad already loaded or loading in progress.")
      return
    }

    _isAdLoading.value = true

    viewModelScope.launch(Dispatchers.Main) {
      try {
        val adRequest = withContext(Dispatchers.IO) {
          AdRequest.Builder().build()
        }

        RewardedAd.load(
          getApplication(),
          REWARDED_AD_UNIT_ID,
          adRequest,
          object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
              Log.d(TAG, "AdMob RewardedAd successfully loaded.")
              rewardedAd = ad
              _isAdLoaded.value = true
              _isAdLoading.value = false
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
              Log.e(TAG, "Failed to load AdMob RewardedAd: ${loadAdError.message} (code ${loadAdError.code})")
              rewardedAd = null
              _isAdLoaded.value = false
              _isAdLoading.value = false
            }
          }
        )
      } catch (e: Exception) {
        Log.e(TAG, "Error initiating AdMob RewardedAd load: ${e.message}", e)
        _isAdLoading.value = false
        _isAdLoaded.value = false
      }
    }
  }

  /**
   * Request to unlock a specific theme. If already unlocked or free, executes immediately.
   * Otherwise, opens the PremiumUnlockDialog.
   */
  fun requestThemeSelection(
    themeId: String,
    themeName: String,
    isPremium: Boolean,
    onAllowed: () -> Unit
  ) {
    if (!isPremium || isPremiumUnlocked.value) {
      onAllowed()
    } else {
      _unlockPrompt.value = ThemeUnlockPrompt(themeId = themeId, themeName = themeName)
      if (!_isAdLoaded.value) {
        preloadRewardedAd()
      }
    }
  }

  /**
   * Closes the active PremiumUnlockDialog.
   */
  fun dismissUnlockPrompt() {
    _unlockPrompt.value = null
  }

  /**
   * Displays the loaded Rewarded Video ad to the user using the given Activity.
   *
   * @param activity Required by AdMob SDK for full-screen display.
   * @param onUnlockSuccess Invoked when user successfully completes the video and earns the reward.
   */
  fun showRewardedAd(
    activity: Activity,
    onUnlockSuccess: () -> Unit
  ) {
    val ad = rewardedAd
    if (ad == null) {
      Log.w(TAG, "Attempted to show ad when rewardedAd is null.")
      _userMessage.value = "Video ad is still loading, please wait a moment."
      preloadRewardedAd()
      return
    }

    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
      override fun onAdShowedFullScreenContent() {
        Log.d(TAG, "AdMob RewardedAd showed full screen content.")
        rewardedAd = null
        _isAdLoaded.value = false
      }

      override fun onAdFailedToShowFullScreenContent(adError: AdError) {
        Log.e(TAG, "Failed to show AdMob RewardedAd: ${adError.message}")
        rewardedAd = null
        _isAdLoaded.value = false
        _userMessage.value = "Failed to play ad: ${adError.message}"
        preloadRewardedAd()
      }

      override fun onAdDismissedFullScreenContent() {
        Log.d(TAG, "AdMob RewardedAd dismissed by user.")
        rewardedAd = null
        _isAdLoaded.value = false
        // Preload next ad immediately for future theme swaps
        preloadRewardedAd()
      }
    }

    // Show the ad and handle reward grant
    ad.show(activity) { rewardItem ->
      Log.d(TAG, "User earned reward: ${rewardItem.amount} ${rewardItem.type}")
      viewModelScope.launch {
        val currentPrompt = _unlockPrompt.value
        val themeId = currentPrompt?.themeId ?: ""

        // Persist the 24-hour unlock in DataStore
        repository.saveUnlockTimestamp(
          themeId = themeId,
          timestamp = System.currentTimeMillis()
        )

        // Dismiss dialog and notify UI
        _unlockPrompt.value = null
        _userMessage.value = "Premium themes unlocked for the next 24 hours!"

        withContext(Dispatchers.Main) {
          onUnlockSuccess()
        }
      }
    }
  }

  fun clearUserMessage() {
    _userMessage.value = null
  }

  override fun onCleared() {
    super.onCleared()
    rewardedAd = null
  }
}
