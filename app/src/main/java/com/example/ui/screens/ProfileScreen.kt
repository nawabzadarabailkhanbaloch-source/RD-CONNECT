package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.FeedPost
import com.example.model.ReelItem
import com.example.model.UserProfile
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.VerifiedBlue
import kotlinx.coroutines.delay

private enum class ProfileTab(val label: String) {
    POSTS("Posts"),
    REELS("Reels"),
    SAVED("Saved")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    user: UserProfile,
    posts: List<FeedPost>,
    reels: List<ReelItem>,
    onOpenEditProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAuthModal: () -> Unit,
    onSignOut: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onOpenReelTab: () -> Unit,
    onLikePost: (String) -> Unit,
    onCommentPost: (String) -> Unit,
    onSharePost: (String) -> Unit,
    onSavePost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(ProfileTab.POSTS) }
    val userPosts = remember(posts, user.id) { posts.filter { it.authorId == user.id } }
    val savedPosts = remember(posts) { posts.filter { it.isSaved } }
    val userReels = remember(reels, user.handle) {
        reels.filter { it.creatorHandle.equals(user.handle, ignoreCase = true) || it.creatorName == user.name }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cover Photo + Avatar + Identity Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        Image(
                            painter = painterResource(id = user.coverDrawableRes),
                            contentDescription = "Profile cover photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                    )
                                )
                        )

                        // Public / Private badge
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onTogglePrivacy)
                                .testTag("privacy_indicator_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (user.isPublic) Icons.Filled.Public else Icons.Filled.Lock,
                                    contentDescription = "Account visibility",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (user.isPublic) "Public Profile" else "Private Profile",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                UserAvatar(
                                    initials = user.avatarInitials,
                                    colorHex = user.avatarColorHex,
                                    size = 76.dp,
                                    imageUri = user.avatarUri
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onOpenEditProfile,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("edit_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit")
                                }

                                OutlinedButton(
                                    onClick = { if (user.isSignedIn) onSignOut() else onOpenAuthModal() },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("auth_action_button")
                                ) {
                                    Icon(
                                        imageVector = if (user.isSignedIn) Icons.AutoMirrored.Filled.Logout else Icons.AutoMirrored.Filled.Login,
                                        contentDescription = if (user.isSignedIn) "Log out" else "Sign in",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (user.isSignedIn) "Switch" else "Sign In")
                                }

                                FilledTonalIconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier.testTag("profile_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = "Profile settings"
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (user.isVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Verified account",
                                    tint = VerifiedBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = user.handle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = user.bio,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (user.location.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = user.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Followers / Following / Friends counts
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStatItem(
                                count = formatCompactCount(user.followersCount),
                                label = "Followers"
                            )
                            ProfileStatItem(
                                count = formatCompactCount(user.followingCount),
                                label = "Following"
                            )
                            ProfileStatItem(
                                count = formatCompactCount(user.friendsCount),
                                label = "Friends"
                            )
                        }
                    }
                }
            }
        }

        // Posts / Reels / Saved Tabs
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        val icon = when (tab) {
                            ProfileTab.POSTS -> Icons.Filled.GridOn
                            ProfileTab.REELS -> Icons.Filled.VideoLibrary
                            ProfileTab.SAVED -> Icons.Filled.Bookmark
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTab = tab }
                                .testTag("profile_tab_${tab.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            ProfileTab.POSTS -> {
                if (userPosts.isEmpty()) {
                    item {
                        EmptyProfileState(
                            text = "No posts yet — share a moment from the Home feed!",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    items(userPosts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            isCurrentUserPost = true,
                            onLike = { onLikePost(post.id) },
                            onComment = { onCommentPost(post.id) },
                            onShare = { onSharePost(post.id) },
                            onSave = { onSavePost(post.id) },
                            onToggleFollow = {},
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            ProfileTab.REELS -> {
                val displayReels = if (userReels.isNotEmpty()) userReels else reels.take(2)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        displayReels.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { reel ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(210.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(onClick = onOpenReelTab)
                                    ) {
                                        Image(
                                            painter = painterResource(id = reel.backdropDrawableRes),
                                            contentDescription = reel.caption,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                                    )
                                                )
                                        )
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = formatCompactCount(reel.likesCount),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            ProfileTab.SAVED -> {
                if (savedPosts.isEmpty()) {
                    item {
                        EmptyProfileState(
                            text = "Bookmark posts on your feed to keep them handy here.",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    items(savedPosts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            isCurrentUserPost = post.authorId == user.id,
                            onLike = { onLikePost(post.id) },
                            onComment = { onCommentPost(post.id) },
                            onShare = { onSharePost(post.id) },
                            onSave = { onSavePost(post.id) },
                            onToggleFollow = {},
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyProfileState(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(24.dp)
        )
    }
}

@Composable
fun EditProfileDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, handle: String, bio: String, location: String, isPublic: Boolean, avatarUri: String?) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var handle by remember { mutableStateOf(user.handle) }
    var bio by remember { mutableStateOf(user.bio) }
    var location by remember { mutableStateOf(user.location) }
    var isPublic by remember { mutableStateOf(user.isPublic) }
    var avatarUri by remember { mutableStateOf(user.avatarUri) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            avatarUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatar(
                        initials = user.avatarInitials,
                        colorHex = user.avatarColorHex,
                        size = 54.dp,
                        imageUri = avatarUri
                    )
                    OutlinedButton(
                        onClick = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text("Change Avatar")
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_name_input")
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text("Handle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Public Account",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (isPublic) "Anyone can follow & view posts" else "Only approved friends see posts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it },
                        modifier = Modifier.testTag("edit_privacy_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, handle, bio, location, isPublic, avatarUri) },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private data class CountryCodeOption(
    val flag: String,
    val code: String,
    val country: String
)

private val countryCodeOptions = listOf(
    CountryCodeOption("🇵🇰", "+92", "Pakistan"),
    CountryCodeOption("🇺🇸", "+1", "United States"),
    CountryCodeOption("🇬🇧", "+44", "United Kingdom"),
    CountryCodeOption("🇦🇪", "+971", "UAE"),
    CountryCodeOption("🇸🇦", "+966", "Saudi Arabia"),
    CountryCodeOption("🇮🇳", "+91", "India"),
    CountryCodeOption("🇨🇦", "+1", "Canada")
)

private const val DEMO_OTP_CODE = "123456"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthModalDialog(
    initialCountryCode: String,
    initialPhoneNumber: String,
    onDismiss: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onSubmit: (
        fullName: String,
        username: String,
        countryCode: String,
        phoneNumber: String,
        isSignUp: Boolean
    ) -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var isOtpStep by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var selectedCountry by remember {
        mutableStateOf(
            countryCodeOptions.firstOrNull { it.code == initialCountryCode }
                ?: countryCodeOptions.first()
        )
    }
    var countryMenuExpanded by remember { mutableStateOf(false) }
    var phoneNumber by remember { mutableStateOf(initialPhoneNumber) }
    var otpCode by remember { mutableStateOf("") }

    var validationError by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var resendSecondsRemaining by remember { mutableIntStateOf(0) }

    LaunchedEffect(isOtpStep, resendSecondsRemaining) {
        if (isOtpStep && resendSecondsRemaining > 0) {
            delay(1000L)
            resendSecondsRemaining -= 1
        }
    }

    fun switchMode(signUp: Boolean) {
        isSignUp = signUp
        isOtpStep = false
        otpCode = ""
        validationError = null
        infoMessage = null
        resendSecondsRemaining = 0
    }

    fun sendOtp() {
        val cleanPhone = phoneNumber.filter { it.isDigit() }
        val cleanName = fullName.trim()
        val cleanUsername = username.trim().removePrefix("@")

        if (isSignUp) {
            if (cleanName.length < 2) {
                validationError = "Please enter your full name (at least 2 characters)."
                return
            }
            if (cleanUsername.length < 3 || !cleanUsername.all { it.isLetterOrDigit() || it == '_' || it == '.' }) {
                validationError = "Enter a valid username (3+ letters, numbers, . or _)."
                return
            }
        }

        if (cleanPhone.length !in 7..13) {
            validationError = "Enter a valid mobile number (7 to 13 digits, e.g. 3001234567)."
            return
        }

        phoneNumber = cleanPhone
        validationError = null
        otpCode = ""
        isOtpStep = true
        resendSecondsRemaining = 30
        infoMessage = "6-digit OTP sent to ${selectedCountry.code} $cleanPhone"
    }

    fun verifyOtpAndSubmit() {
        if (otpCode.length != 6) {
            validationError = "Please enter the complete 6-digit OTP code."
            return
        }
        if (otpCode != DEMO_OTP_CODE) {
            validationError = "Incorrect OTP code. Enter $DEMO_OTP_CODE to test immediately."
            return
        }
        validationError = null
        onSubmit(fullName.trim(), username.trim(), selectedCountry.code, phoneNumber, isSignUp)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isSignUp) "Create RD Social Account" else "Sign In with Mobile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isOtpStep) {
                        "Enter the 6-digit SMS code to verify your mobile number"
                    } else if (isSignUp) {
                        "Join with your mobile number — no email required"
                    } else {
                        "Verify your phone number to access your account"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Login / Sign Up segmented switcher
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (!isSignUp) MaterialTheme.colorScheme.surface else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { switchMode(false) }
                                .testTag("auth_login_tab")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Login",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!isSignUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSignUp) MaterialTheme.colorScheme.surface else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { switchMode(true) }
                                .testTag("auth_signup_tab")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Sign Up",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSignUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isOtpStep) {
                    if (isSignUp) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                validationError = null
                            },
                            label = { Text("Full Name") },
                            placeholder = { Text("e.g. Riya Deshmukh") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input")
                        )

                        OutlinedTextField(
                            value = username,
                            onValueChange = { input ->
                                username = input.replace(" ", "")
                                validationError = null
                            },
                            label = { Text("Username") },
                            placeholder = { Text("riyacreates") },
                            prefix = { Text("@") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_username_input")
                        )
                    }

                    // Country Code (+92 default) + Mobile Number Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { countryMenuExpanded = true }
                                    .testTag("country_code_selector")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${selectedCountry.flag} ${selectedCountry.code}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = "Select country code",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = countryMenuExpanded,
                                onDismissRequest = { countryMenuExpanded = false }
                            ) {
                                countryCodeOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${option.flag} ${option.country} (${option.code})")
                                        },
                                        onClick = {
                                            selectedCountry = option
                                            countryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { input ->
                                phoneNumber = input.filter { it.isDigit() }.take(13)
                                validationError = null
                            },
                            label = { Text("Mobile Number") },
                            placeholder = { Text("3001234567") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Phone,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_phone_input")
                        )
                    }

                    Text(
                        text = "We will send a 6-digit verification code via SMS.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    // Step 2: 6-digit OTP verification
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedCountry.flag} ${selectedCountry.code} $phoneNumber",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isSignUp) {
                                    Text(
                                        text = "${fullName.trim()} · @${username.trim().removePrefix("@")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                            TextButton(
                                onClick = {
                                    isOtpStep = false
                                    validationError = null
                                    infoMessage = null
                                },
                                modifier = Modifier.testTag("change_phone_button")
                            ) {
                                Text("Change")
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Test OTP Code: $DEMO_OTP_CODE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                        )
                    }

                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = { input ->
                            otpCode = input.filter { it.isDigit() }.take(6)
                            validationError = null
                        },
                        label = { Text("6-Digit OTP Code") },
                        placeholder = { Text("123456") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Sms,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_otp_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = infoMessage ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                resendSecondsRemaining = 30
                                otpCode = ""
                                validationError = null
                                infoMessage = "New OTP sent! Use $DEMO_OTP_CODE"
                            },
                            enabled = resendSecondsRemaining == 0,
                            modifier = Modifier.testTag("resend_otp_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (resendSecondsRemaining > 0) {
                                    "Resend in ${resendSecondsRemaining}s"
                                } else {
                                    "Resend OTP"
                                }
                            )
                        }
                    }
                }

                if (validationError != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_validation_error")
                    ) {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Legal links on Login / Sign Up
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "By continuing, you agree to our ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Terms of Service",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(onClick = onOpenTermsOfService)
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("auth_terms_link")
                    )
                    Text(
                        text = " & ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Privacy Policy",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(onClick = onOpenPrivacyPolicy)
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("auth_privacy_link")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!isOtpStep) sendOtp() else verifyOtpAndSubmit()
                },
                modifier = Modifier.testTag("auth_submit_button")
            ) {
                Text(
                    when {
                        !isOtpStep -> "Send OTP"
                        isSignUp -> "Verify & Create Account"
                        else -> "Verify & Sign In"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Continue as Guest")
            }
        }
    )
}
