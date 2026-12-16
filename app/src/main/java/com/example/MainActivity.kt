package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppDestination
import com.example.model.MediaType
import com.example.ui.components.AddStoryDialog
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.DeleteAccountConfirmDialog
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.ProfileSettingsSheet
import com.example.ui.components.RDSocialTopBar
import com.example.ui.components.StoryViewerOverlay
import com.example.ui.components.TermsOfServiceDialog
import com.example.ui.screens.AuthModalDialog
import com.example.ui.screens.EditProfileDialog
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.theme.RDSocialTheme
import com.example.viewmodel.SocialViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RDSocialApp()
        }
    }
}

@Composable
fun RDSocialApp(viewModel: SocialViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBannerMessage) {
        val message = state.statusBannerMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusBanner()
        }
    }

    // Return to Home feed when pressing system Back from secondary tabs
    if (state.currentDestination != AppDestination.FEED &&
        state.activeStoryIndex == null &&
        state.activeGroupId == null &&
        state.activeChatThreadId == null
    ) {
        BackHandler {
            viewModel.navigateTo(AppDestination.FEED)
        }
    }

    RDSocialTheme(darkTheme = state.isDarkMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 720.dp
            val isReelsFullBleed = state.currentDestination == AppDestination.REELS

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    if (!isReelsFullBleed) {
                        RDSocialTopBar(
                            isDarkMode = state.isDarkMode,
                            isSearchActive = state.isQuickSearchActive,
                            searchQuery = state.quickSearchQuery,
                            unreadNotifications = state.unreadNotificationsCount,
                            onToggleTheme = { viewModel.toggleTheme() },
                            onToggleSearch = { viewModel.toggleQuickSearch(it) },
                            onSearchQueryChange = { viewModel.updateQuickSearchQuery(it) },
                            onOpenNotifications = { viewModel.setShowNotificationsSheet(true) }
                        )
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        RDSocialBottomBar(
                            currentDestination = state.currentDestination,
                            unreadMessages = state.unreadMessagesCount,
                            onNavigate = { viewModel.navigateTo(it) }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        RDSocialNavRail(
                            currentDestination = state.currentDestination,
                            unreadMessages = state.unreadMessagesCount,
                            onNavigate = { viewModel.navigateTo(it) }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val constrainedModifier = if (state.currentDestination == AppDestination.MESSAGES ||
                            state.currentDestination == AppDestination.REELS
                        ) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp)
                        }

                        when (state.currentDestination) {
                            AppDestination.FEED -> HomeFeedScreen(
                                currentUser = state.currentUser,
                                stories = state.stories,
                                posts = state.visibleFeedPosts,
                                feedFilter = state.feedFilter,
                                onSelectFilter = { viewModel.setFeedFilter(it) },
                                onOpenStory = { viewModel.openStory(it) },
                                onOpenAddStory = { viewModel.setShowAddStoryDialog(true) },
                                onCreatePost = { caption, mediaType, uri ->
                                    viewModel.createPost(caption, mediaType, uri)
                                },
                                onLikePost = { viewModel.togglePostLike(it) },
                                onCommentPost = { viewModel.openPostComments(it) },
                                onSharePost = { viewModel.sharePost(it) },
                                onSavePost = { viewModel.togglePostSave(it) },
                                onToggleFollowAuthor = { viewModel.toggleFollowPostAuthor(it) },
                                modifier = constrainedModifier
                            )

                            AppDestination.REELS -> ReelsScreen(
                                reels = state.reels,
                                onToggleLike = { viewModel.toggleReelLike(it) },
                                onOpenComments = { viewModel.openReelComments(it) },
                                onToggleSave = { viewModel.toggleReelSave(it) },
                                onShare = { viewModel.shareReel(it) },
                                onToggleFollow = { viewModel.toggleFollowReelCreator(it) },
                                modifier = constrainedModifier
                            )

                            AppDestination.EXPLORE -> ExploreScreen(
                                currentUser = state.currentUser,
                                trends = state.trends,
                                reels = state.reels,
                                posts = state.posts,
                                groups = state.groups,
                                activeGroupId = state.activeGroupId,
                                onOpenGroup = { viewModel.openGroupDetail(it) },
                                onToggleJoinGroup = { viewModel.toggleJoinGroup(it) },
                                onCreateGroupPost = { caption, groupName ->
                                    viewModel.createPost(
                                        caption = caption,
                                        mediaType = MediaType.NONE,
                                        mediaUri = null,
                                        groupName = groupName
                                    )
                                },
                                onOpenReelTab = { viewModel.navigateTo(AppDestination.REELS) },
                                onLikePost = { viewModel.togglePostLike(it) },
                                onCommentPost = { viewModel.openPostComments(it) },
                                onSharePost = { viewModel.sharePost(it) },
                                onSavePost = { viewModel.togglePostSave(it) },
                                onToggleFollowAuthor = { viewModel.toggleFollowPostAuthor(it) },
                                modifier = constrainedModifier
                            )

                            AppDestination.MESSAGES -> MessagesScreen(
                                threads = state.threads,
                                activeThreadId = state.activeChatThreadId,
                                onOpenThread = { viewModel.openChatThread(it) },
                                onSendMessage = { threadId, text, uri ->
                                    viewModel.sendChatMessage(threadId, text, uri)
                                },
                                modifier = constrainedModifier
                            )

                            AppDestination.PROFILE -> ProfileScreen(
                                user = state.currentUser,
                                posts = state.posts,
                                reels = state.reels,
                                onOpenEditProfile = { viewModel.setShowEditProfileDialog(true) },
                                onOpenSettings = { viewModel.setShowProfileSettingsSheet(true) },
                                onOpenAuthModal = { viewModel.setShowAuthDialog(true) },
                                onSignOut = { viewModel.signOut() },
                                onTogglePrivacy = { viewModel.togglePrivacy() },
                                onOpenReelTab = { viewModel.navigateTo(AppDestination.REELS) },
                                onLikePost = { viewModel.togglePostLike(it) },
                                onCommentPost = { viewModel.openPostComments(it) },
                                onSharePost = { viewModel.sharePost(it) },
                                onSavePost = { viewModel.togglePostSave(it) },
                                modifier = constrainedModifier
                            )
                        }
                    }
                }
            }

            // Full-Screen Story Viewer Overlay
            val storyIndex = state.activeStoryIndex
            if (storyIndex != null) {
                StoryViewerOverlay(
                    stories = state.stories,
                    currentIndex = storyIndex,
                    onStepStory = { viewModel.stepStory(it) },
                    onClose = { viewModel.closeStoryViewer() },
                    onQuickReaction = { emoji ->
                        viewModel.closeStoryViewer()
                        viewModel.sendChatMessage(
                            threadId = state.threads.first().id,
                            text = "Reacted $emoji to your story!"
                        )
                    }
                )
            }

            // Add Story Dialog
            if (state.showAddStoryDialog) {
                AddStoryDialog(
                    onDismiss = { viewModel.setShowAddStoryDialog(false) },
                    onPublishStory = { caption, uri -> viewModel.addNewStory(caption, uri) }
                )
            }

            // Comments Drawer (Post or Reel)
            val activePost = state.posts.firstOrNull { it.id == state.activeCommentPostId }
            val activeReel = state.reels.firstOrNull { it.id == state.activeCommentReelId }
            if (activePost != null) {
                CommentsBottomSheet(
                    title = "Post Comments",
                    comments = activePost.comments,
                    onDismiss = { viewModel.openPostComments(null) },
                    onAddComment = { text, replyTo -> viewModel.addComment(text, replyTo) },
                    onToggleCommentLike = { viewModel.toggleCommentLike(it) }
                )
            } else if (activeReel != null) {
                CommentsBottomSheet(
                    title = "Reel Comments",
                    comments = activeReel.comments,
                    onDismiss = { viewModel.openReelComments(null) },
                    onAddComment = { text, replyTo -> viewModel.addComment(text, replyTo) },
                    onToggleCommentLike = { viewModel.toggleCommentLike(it) }
                )
            }

            // Notifications Sheet
            if (state.showNotificationsSheet) {
                NotificationsSheet(
                    notifications = state.notifications,
                    onDismiss = { viewModel.setShowNotificationsSheet(false) },
                    onMarkAllRead = { viewModel.markAllNotificationsRead() },
                    onMarkRead = { viewModel.markNotificationRead(it) }
                )
            }

            // Edit Profile Modal
            if (state.showEditProfileDialog) {
                EditProfileDialog(
                    user = state.currentUser,
                    onDismiss = { viewModel.setShowEditProfileDialog(false) },
                    onSave = { name, handle, bio, location, isPublic, avatarUri ->
                        viewModel.updateProfile(name, handle, bio, location, isPublic, avatarUri)
                    }
                )
            }

            // Login / Signup Modal (Mobile Phone + OTP)
            if (state.showAuthDialog) {
                AuthModalDialog(
                    initialCountryCode = state.currentUser.countryCode,
                    initialPhoneNumber = state.currentUser.phoneNumber,
                    onDismiss = { viewModel.setShowAuthDialog(false) },
                    onOpenPrivacyPolicy = { viewModel.setShowPrivacyPolicyDialog(true) },
                    onOpenTermsOfService = { viewModel.setShowTermsDialog(true) },
                    onSubmit = { fullName, username, countryCode, phoneNumber, isSignUp ->
                        viewModel.signInWithPhone(fullName, username, countryCode, phoneNumber, isSignUp)
                    }
                )
            }

            // Profile Settings Sheet (Privacy Policy, Terms, Theme, Privacy, Delete Account)
            if (state.showProfileSettingsSheet) {
                ProfileSettingsSheet(
                    user = state.currentUser,
                    isDarkMode = state.isDarkMode,
                    onDismiss = { viewModel.setShowProfileSettingsSheet(false) },
                    onToggleTheme = { viewModel.toggleTheme() },
                    onTogglePrivacy = { viewModel.togglePrivacy() },
                    onOpenPrivacyPolicy = { viewModel.setShowPrivacyPolicyDialog(true) },
                    onOpenTermsOfService = { viewModel.setShowTermsDialog(true) },
                    onOpenDeleteAccount = { viewModel.setShowDeleteAccountConfirmDialog(true) }
                )
            }

            // Privacy Policy Modal (rendered after Auth/Settings so it stacks cleanly above)
            if (state.showPrivacyPolicyDialog) {
                PrivacyPolicyDialog(
                    onDismiss = { viewModel.setShowPrivacyPolicyDialog(false) },
                    onOpenDeleteAccount = if (state.currentUser.isSignedIn) {
                        { viewModel.setShowDeleteAccountConfirmDialog(true) }
                    } else null
                )
            }

            // Terms of Service Modal
            if (state.showTermsDialog) {
                TermsOfServiceDialog(
                    onDismiss = { viewModel.setShowTermsDialog(false) }
                )
            }

            // Delete Account Confirmation Dialog
            if (state.showDeleteAccountConfirmDialog) {
                DeleteAccountConfirmDialog(
                    userHandle = state.currentUser.handle,
                    onDismiss = { viewModel.setShowDeleteAccountConfirmDialog(false) },
                    onConfirmDelete = { viewModel.deleteAccount() }
                )
            }
        }
    }
}

@Composable
private fun RDSocialBottomBar(
    currentDestination: AppDestination,
    unreadMessages: Int,
    onNavigate: (AppDestination) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        AppDestination.entries.forEach { destination ->
            val selected = destination == currentDestination
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                icon = {
                    DestinationIcon(
                        destination = destination,
                        selected = selected,
                        unreadMessages = unreadMessages
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                modifier = Modifier.testTag("nav_${destination.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun RDSocialNavRail(
    currentDestination: AppDestination,
    unreadMessages: Int,
    onNavigate: (AppDestination) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(modifier = Modifier.weight(0.1f))
            AppDestination.entries.forEach { destination ->
                val selected = destination == currentDestination
                NavigationRailItem(
                    selected = selected,
                    onClick = { onNavigate(destination) },
                    icon = {
                        DestinationIcon(
                            destination = destination,
                            selected = selected,
                            unreadMessages = unreadMessages
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    modifier = Modifier.testTag("rail_${destination.name.lowercase()}")
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DestinationIcon(
    destination: AppDestination,
    selected: Boolean,
    unreadMessages: Int
) {
    val icon = when (destination) {
        AppDestination.FEED -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        AppDestination.REELS -> if (selected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
        AppDestination.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
        AppDestination.MESSAGES -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
        AppDestination.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    }

    if (destination == AppDestination.MESSAGES && unreadMessages > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = MaterialTheme.colorScheme.primary) {
                    Text(
                        text = unreadMessages.toString(),
                        color = Color.White
                    )
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = destination.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = destination.label)
    }
}
