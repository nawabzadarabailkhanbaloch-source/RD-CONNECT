package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.SocialSeedData
import com.example.model.AppDestination
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.CommentReply
import com.example.model.CommunityGroup
import com.example.model.FeedFilter
import com.example.model.FeedPost
import com.example.model.HashtagTrend
import com.example.model.MediaType
import com.example.model.NotificationType
import com.example.model.PostComment
import com.example.model.ReelItem
import com.example.model.SocialNotification
import com.example.model.StoryItem
import com.example.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class SocialUiState(
    val isDarkMode: Boolean = false,
    val currentDestination: AppDestination = AppDestination.FEED,
    val feedFilter: FeedFilter = FeedFilter.FOR_YOU,
    val quickSearchQuery: String = "",
    val isQuickSearchActive: Boolean = false,
    val currentUser: UserProfile = SocialSeedData.initialUser,
    val stories: List<StoryItem> = SocialSeedData.initialStories,
    val posts: List<FeedPost> = SocialSeedData.initialPosts,
    val reels: List<ReelItem> = SocialSeedData.initialReels,
    val trends: List<HashtagTrend> = SocialSeedData.initialTrends,
    val groups: List<CommunityGroup> = SocialSeedData.initialGroups,
    val threads: List<ChatThread> = SocialSeedData.initialThreads,
    val notifications: List<SocialNotification> = SocialSeedData.initialNotifications,
    val activeStoryIndex: Int? = null,
    val activeCommentPostId: String? = null,
    val activeCommentReelId: String? = null,
    val activeChatThreadId: String? = null,
    val activeGroupId: String? = null,
    val showNotificationsSheet: Boolean = false,
    val showAddStoryDialog: Boolean = false,
    val showEditProfileDialog: Boolean = false,
    val showAuthDialog: Boolean = false,
    val showProfileSettingsSheet: Boolean = false,
    val showPrivacyPolicyDialog: Boolean = false,
    val showTermsDialog: Boolean = false,
    val showDeleteAccountConfirmDialog: Boolean = false,
    val statusBannerMessage: String? = null
) {
    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }

    val unreadMessagesCount: Int
        get() = threads.sumOf { it.unreadCount }

    val visibleFeedPosts: List<FeedPost>
        get() {
            val query = quickSearchQuery.trim().lowercase()
            val base = when (feedFilter) {
                FeedFilter.FOR_YOU -> posts
                FeedFilter.FOLLOWING -> posts.filter { it.isFollowingAuthor || it.authorId == currentUser.id }
            }
            if (query.isBlank()) return base
            return base.filter { post ->
                post.caption.lowercase().contains(query) ||
                    post.authorName.lowercase().contains(query) ||
                    post.authorHandle.lowercase().contains(query) ||
                    post.tags.any { it.lowercase().contains(query) } ||
                    (post.groupName?.lowercase()?.contains(query) == true)
            }
        }
}

class SocialViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SocialUiState())
    val uiState: StateFlow<SocialUiState> = _uiState.asStateFlow()

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update {
            it.copy(
                currentDestination = destination,
                activeGroupId = if (destination == AppDestination.EXPLORE) it.activeGroupId else null
            )
        }
    }

    fun setFeedFilter(filter: FeedFilter) {
        _uiState.update { it.copy(feedFilter = filter) }
    }

    fun toggleQuickSearch(active: Boolean) {
        _uiState.update {
            it.copy(
                isQuickSearchActive = active,
                quickSearchQuery = if (!active) "" else it.quickSearchQuery
            )
        }
    }

    fun updateQuickSearchQuery(query: String) {
        _uiState.update { it.copy(quickSearchQuery = query) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    // --- Stories ---
    fun openStory(index: Int) {
        _uiState.update { state ->
            val updatedStories = state.stories.mapIndexed { idx, story ->
                if (idx == index) story.copy(isViewed = true) else story
            }
            state.copy(activeStoryIndex = index, stories = updatedStories)
        }
    }

    fun closeStoryViewer() {
        _uiState.update { it.copy(activeStoryIndex = null) }
    }

    fun stepStory(delta: Int) {
        _uiState.update { state ->
            val current = state.activeStoryIndex ?: return@update state
            val next = current + delta
            if (next !in state.stories.indices) {
                state.copy(activeStoryIndex = null)
            } else {
                val updated = state.stories.mapIndexed { idx, story ->
                    if (idx == next) story.copy(isViewed = true) else story
                }
                state.copy(activeStoryIndex = next, stories = updated)
            }
        }
    }

    fun setShowAddStoryDialog(show: Boolean) {
        _uiState.update { it.copy(showAddStoryDialog = show) }
    }

    fun addNewStory(caption: String, imageUri: String?) {
        val trimmed = caption.trim()
        if (trimmed.isEmpty() && imageUri == null) return
        _uiState.update { state ->
            val user = state.currentUser
            val newStory = StoryItem(
                id = "story_${UUID.randomUUID()}",
                authorName = "Your Story",
                authorHandle = user.handle,
                authorInitials = user.avatarInitials,
                authorColorHex = user.avatarColorHex,
                previewDrawableRes = if (imageUri == null) user.coverDrawableRes else null,
                previewUri = imageUri,
                caption = trimmed.ifEmpty { "Sharing a new 24h moment on RD Social" },
                timeAgo = "Just now",
                viewerCount = 1,
                isViewed = false,
                isOwnStory = true
            )
            val others = state.stories.filterNot { it.isOwnStory }
            state.copy(
                stories = listOf(newStory) + others,
                showAddStoryDialog = false,
                statusBannerMessage = "Your 24h story is live!"
            )
        }
    }

    // --- Feed Posts ---
    fun createPost(
        caption: String,
        mediaType: MediaType,
        mediaUri: String?,
        groupName: String? = null
    ) {
        val trimmed = caption.trim()
        if (trimmed.isEmpty() && mediaUri == null) return
        val extractedTags = trimmed.split(" ", "\n")
            .filter { it.startsWith("#") && it.length > 1 }
            .distinct()

        _uiState.update { state ->
            val user = state.currentUser
            val newPost = FeedPost(
                id = "post_${UUID.randomUUID()}",
                authorId = user.id,
                authorName = user.name,
                authorHandle = user.handle,
                authorInitials = user.avatarInitials,
                authorColorHex = user.avatarColorHex,
                isVerified = user.isVerified,
                timeAgo = "Just now",
                caption = trimmed.ifEmpty { "Shared new media on RD Social" },
                tags = extractedTags,
                mediaType = mediaType,
                mediaDrawableRes = null,
                mediaUri = mediaUri,
                videoDurationLabel = if (mediaType == MediaType.VIDEO) "0:15" else null,
                isFollowingAuthor = true,
                likesCount = 0,
                isLiked = false,
                comments = emptyList(),
                sharesCount = 0,
                isSaved = false,
                groupName = groupName
            )
            state.copy(
                posts = listOf(newPost) + state.posts,
                statusBannerMessage = if (groupName != null) "Posted to $groupName" else "Published to your feed!"
            )
        }
    }

    fun togglePostLike(postId: String) {
        _uiState.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == postId) {
                        val nextLiked = !post.isLiked
                        post.copy(
                            isLiked = nextLiked,
                            likesCount = (post.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
                        )
                    } else post
                }
            )
        }
    }

    fun togglePostSave(postId: String) {
        _uiState.update { state ->
            var savedNow = false
            val updated = state.posts.map { post ->
                if (post.id == postId) {
                    savedNow = !post.isSaved
                    post.copy(isSaved = savedNow)
                } else post
            }
            state.copy(
                posts = updated,
                statusBannerMessage = if (savedNow) "Saved to bookmarks" else "Removed from bookmarks"
            )
        }
    }

    fun sharePost(postId: String) {
        _uiState.update { state ->
            state.copy(
                posts = state.posts.map { post ->
                    if (post.id == postId) post.copy(sharesCount = post.sharesCount + 1) else post
                },
                statusBannerMessage = "Post link copied & share count updated"
            )
        }
    }

    fun toggleFollowPostAuthor(authorId: String) {
        _uiState.update { state ->
            val currentlyFollowing = state.posts.firstOrNull { it.authorId == authorId }?.isFollowingAuthor ?: false
            val nextFollowing = !currentlyFollowing
            state.copy(
                posts = state.posts.map { post ->
                    if (post.authorId == authorId) post.copy(isFollowingAuthor = nextFollowing) else post
                },
                currentUser = state.currentUser.copy(
                    followingCount = (state.currentUser.followingCount + if (nextFollowing) 1 else -1).coerceAtLeast(0)
                ),
                statusBannerMessage = if (nextFollowing) "Following creator" else "Unfollowed creator"
            )
        }
    }

    // --- Comments & Nested Replies (Posts + Reels) ---
    fun openPostComments(postId: String?) {
        _uiState.update { it.copy(activeCommentPostId = postId, activeCommentReelId = null) }
    }

    fun openReelComments(reelId: String?) {
        _uiState.update { it.copy(activeCommentReelId = reelId, activeCommentPostId = null) }
    }

    fun addComment(text: String, replyToCommentId: String? = null) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        _uiState.update { state ->
            val user = state.currentUser
            val targetPostId = state.activeCommentPostId
            val targetReelId = state.activeCommentReelId

            fun List<PostComment>.appendCommentOrReply(): List<PostComment> {
                return if (replyToCommentId == null) {
                    this + PostComment(
                        id = "cmt_${UUID.randomUUID()}",
                        authorName = user.name,
                        authorHandle = user.handle,
                        authorInitials = user.avatarInitials,
                        authorColorHex = user.avatarColorHex,
                        text = trimmed,
                        timeAgo = "Just now",
                        likesCount = 0
                    )
                } else {
                    map { comment ->
                        if (comment.id == replyToCommentId) {
                            comment.copy(
                                replies = comment.replies + CommentReply(
                                    id = "rpl_${UUID.randomUUID()}",
                                    authorName = user.name,
                                    authorHandle = user.handle,
                                    authorInitials = user.avatarInitials,
                                    authorColorHex = user.avatarColorHex,
                                    text = trimmed,
                                    timeAgo = "Just now",
                                    likesCount = 0
                                )
                            )
                        } else comment
                    }
                }
            }

            when {
                targetPostId != null -> state.copy(
                    posts = state.posts.map { post ->
                        if (post.id == targetPostId) {
                            post.copy(comments = post.comments.appendCommentOrReply())
                        } else post
                    }
                )
                targetReelId != null -> state.copy(
                    reels = state.reels.map { reel ->
                        if (reel.id == targetReelId) {
                            reel.copy(comments = reel.comments.appendCommentOrReply())
                        } else reel
                    }
                )
                else -> state
            }
        }
    }

    fun toggleCommentLike(commentId: String) {
        _uiState.update { state ->
            val targetPostId = state.activeCommentPostId
            val targetReelId = state.activeCommentReelId

            fun List<PostComment>.toggleLike(): List<PostComment> = map { c ->
                if (c.id == commentId) {
                    val next = !c.isLiked
                    c.copy(isLiked = next, likesCount = (c.likesCount + if (next) 1 else -1).coerceAtLeast(0))
                } else c
            }

            when {
                targetPostId != null -> state.copy(
                    posts = state.posts.map { if (it.id == targetPostId) it.copy(comments = it.comments.toggleLike()) else it }
                )
                targetReelId != null -> state.copy(
                    reels = state.reels.map { if (it.id == targetReelId) it.copy(comments = it.comments.toggleLike()) else it }
                )
                else -> state
            }
        }
    }

    // --- Reels ---
    fun toggleReelLike(reelId: String) {
        _uiState.update { state ->
            state.copy(
                reels = state.reels.map { reel ->
                    if (reel.id == reelId) {
                        val next = !reel.isLiked
                        reel.copy(
                            isLiked = next,
                            likesCount = (reel.likesCount + if (next) 1 else -1).coerceAtLeast(0)
                        )
                    } else reel
                }
            )
        }
    }

    fun toggleReelSave(reelId: String) {
        _uiState.update { state ->
            var savedNow = false
            val updated = state.reels.map { reel ->
                if (reel.id == reelId) {
                    savedNow = !reel.isSaved
                    reel.copy(
                        isSaved = savedNow,
                        savesCount = (reel.savesCount + if (savedNow) 1 else -1).coerceAtLeast(0)
                    )
                } else reel
            }
            state.copy(
                reels = updated,
                statusBannerMessage = if (savedNow) "Reel saved to favorites" else "Removed from favorites"
            )
        }
    }

    fun shareReel(reelId: String) {
        _uiState.update { state ->
            state.copy(
                reels = state.reels.map { reel ->
                    if (reel.id == reelId) reel.copy(sharesCount = reel.sharesCount + 1) else reel
                },
                statusBannerMessage = "Reel link ready to share!"
            )
        }
    }

    fun toggleFollowReelCreator(reelId: String) {
        _uiState.update { state ->
            val targetCreator = state.reels.firstOrNull { it.id == reelId }?.creatorHandle ?: return@update state
            val currentlyFollowing = state.reels.firstOrNull { it.id == reelId }?.isFollowingCreator ?: false
            val next = !currentlyFollowing
            state.copy(
                reels = state.reels.map { reel ->
                    if (reel.creatorHandle == targetCreator) reel.copy(isFollowingCreator = next) else reel
                },
                currentUser = state.currentUser.copy(
                    followingCount = (state.currentUser.followingCount + if (next) 1 else -1).coerceAtLeast(0)
                )
            )
        }
    }

    // --- Explore & Communities ---
    fun toggleJoinGroup(groupId: String) {
        _uiState.update { state ->
            var joinedName: String? = null
            var nowJoined = false
            val updated = state.groups.map { group ->
                if (group.id == groupId) {
                    nowJoined = !group.isJoined
                    joinedName = group.name
                    group.copy(
                        isJoined = nowJoined,
                        memberCount = (group.memberCount + if (nowJoined) 1 else -1).coerceAtLeast(0)
                    )
                } else group
            }
            state.copy(
                groups = updated,
                statusBannerMessage = joinedName?.let {
                    if (nowJoined) "Joined $it" else "Left $it"
                }
            )
        }
    }

    fun openGroupDetail(groupId: String?) {
        _uiState.update { it.copy(activeGroupId = groupId) }
    }

    // --- Messages ---
    fun openChatThread(threadId: String?) {
        _uiState.update { state ->
            val updatedThreads = if (threadId != null) {
                state.threads.map { thread ->
                    if (thread.id == threadId) thread.copy(unreadCount = 0) else thread
                }
            } else state.threads
            state.copy(activeChatThreadId = threadId, threads = updatedThreads)
        }
    }

    fun sendChatMessage(threadId: String, text: String, imageUri: String? = null) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() && imageUri == null) return
        _uiState.update { state ->
            val newMsg = ChatMessage(
                id = "msg_${UUID.randomUUID()}",
                senderIsMe = true,
                text = trimmed,
                imageUri = imageUri,
                timeLabel = "Now"
            )
            state.copy(
                threads = state.threads.map { thread ->
                    if (thread.id == threadId) {
                        thread.copy(
                            lastTimeLabel = "Now",
                            messages = thread.messages + newMsg
                        )
                    } else thread
                }
            )
        }
    }

    // --- Notifications ---
    fun setShowNotificationsSheet(show: Boolean) {
        _uiState.update { it.copy(showNotificationsSheet = show) }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isRead = true) },
                statusBannerMessage = "All notifications marked as read"
            )
        }
    }

    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == id) it.copy(isRead = true) else it
                }
            )
        }
    }

    // --- Profile & Auth ---
    fun setShowEditProfileDialog(show: Boolean) {
        _uiState.update { it.copy(showEditProfileDialog = show) }
    }

    fun setShowAuthDialog(show: Boolean) {
        _uiState.update { it.copy(showAuthDialog = show) }
    }

    fun setShowProfileSettingsSheet(show: Boolean) {
        _uiState.update { it.copy(showProfileSettingsSheet = show) }
    }

    fun setShowPrivacyPolicyDialog(show: Boolean) {
        _uiState.update { it.copy(showPrivacyPolicyDialog = show) }
    }

    fun setShowTermsDialog(show: Boolean) {
        _uiState.update { it.copy(showTermsDialog = show) }
    }

    fun setShowDeleteAccountConfirmDialog(show: Boolean) {
        _uiState.update { it.copy(showDeleteAccountConfirmDialog = show) }
    }

    fun deleteAccount() {
        _uiState.update { state ->
            val currentId = state.currentUser.id
            state.copy(
                currentUser = state.currentUser.copy(
                    name = "Guest User",
                    handle = "@guest",
                    bio = "Sign in with your mobile number to customize your RD Social profile.",
                    location = "",
                    avatarInitials = "GU",
                    avatarUri = null,
                    followersCount = 0,
                    followingCount = 0,
                    friendsCount = 0,
                    isVerified = false,
                    isSignedIn = false,
                    countryCode = "+92",
                    phoneNumber = ""
                ),
                posts = state.posts.filterNot { it.authorId == currentId },
                stories = state.stories.filterNot { it.isOwnStory },
                showDeleteAccountConfirmDialog = false,
                showProfileSettingsSheet = false,
                showAuthDialog = true,
                statusBannerMessage = "Your account and personal data have been deleted."
            )
        }
    }

    fun updateProfile(
        name: String,
        handle: String,
        bio: String,
        location: String,
        isPublic: Boolean,
        avatarUri: String?
    ) {
        val cleanName = name.trim().ifEmpty { _uiState.value.currentUser.name }
        val cleanHandle = handle.trim().let {
            if (it.isEmpty()) _uiState.value.currentUser.handle
            else if (it.startsWith("@")) it else "@$it"
        }
        val cleanInitials = cleanName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "RD" }

        _uiState.update { state ->
            val updatedUser = state.currentUser.copy(
                name = cleanName,
                handle = cleanHandle,
                bio = bio.trim(),
                location = location.trim(),
                isPublic = isPublic,
                avatarInitials = cleanInitials,
                avatarUri = avatarUri ?: state.currentUser.avatarUri
            )
            state.copy(
                currentUser = updatedUser,
                showEditProfileDialog = false,
                statusBannerMessage = "Profile updated"
            )
        }
    }

    fun togglePrivacy() {
        _uiState.update { state ->
            val nextPublic = !state.currentUser.isPublic
            state.copy(
                currentUser = state.currentUser.copy(isPublic = nextPublic),
                statusBannerMessage = if (nextPublic) "Account set to Public" else "Account set to Private"
            )
        }
    }

    fun signOut() {
        _uiState.update { state ->
            state.copy(
                currentUser = state.currentUser.copy(isSignedIn = false),
                showAuthDialog = true,
                statusBannerMessage = "Signed out of RD Social"
            )
        }
    }

    fun signInWithPhone(
        fullName: String,
        username: String,
        countryCode: String,
        phoneNumber: String,
        isSignUp: Boolean
    ) {
        val cleanCode = countryCode.trim().ifEmpty { "+92" }
        val cleanPhone = phoneNumber.filter { it.isDigit() }.ifEmpty { "3001234567" }
        val cleanName = if (isSignUp && fullName.isNotBlank()) {
            fullName.trim()
        } else {
            _uiState.value.currentUser.name
        }
        val cleanInitials = cleanName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "RD" }
        val rawUsername = username.trim().removePrefix("@").lowercase().replace(Regex("[^a-z0-9._]"), "")
        val cleanHandle = if (isSignUp && rawUsername.isNotEmpty()) {
            "@$rawUsername"
        } else if (isSignUp) {
            "@" + cleanName.lowercase().replace(Regex("[^a-z0-9]"), "").ifEmpty { "rdsocial" }
        } else {
            _uiState.value.currentUser.handle
        }

        _uiState.update { state ->
            state.copy(
                currentUser = state.currentUser.copy(
                    name = cleanName,
                    handle = cleanHandle,
                    avatarInitials = if (isSignUp) cleanInitials else state.currentUser.avatarInitials,
                    countryCode = cleanCode,
                    phoneNumber = cleanPhone,
                    isSignedIn = true
                ),
                showAuthDialog = false,
                statusBannerMessage = if (isSignUp) {
                    "Account created! Welcome to RD Social, $cleanName"
                } else {
                    "Signed in with $cleanCode $cleanPhone"
                }
            )
        }
    }
}
