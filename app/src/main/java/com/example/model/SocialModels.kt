package com.example.model

import androidx.annotation.DrawableRes

enum class AppDestination(val label: String) {
    FEED("Home"),
    REELS("Reels"),
    EXPLORE("Explore"),
    MESSAGES("Messages"),
    PROFILE("Profile")
}

enum class FeedFilter(val label: String) {
    FOR_YOU("For You"),
    FOLLOWING("Following")
}

enum class MediaType {
    NONE,
    IMAGE,
    VIDEO
}

enum class NotificationType {
    LIKE,
    COMMENT,
    FOLLOW,
    MENTION,
    GROUP
}

data class UserProfile(
    val id: String,
    val name: String,
    val handle: String,
    val bio: String,
    val location: String,
    val avatarInitials: String,
    val avatarColorHex: Long,
    @DrawableRes val coverDrawableRes: Int,
    val avatarUri: String? = null,
    val followersCount: Int,
    val followingCount: Int,
    val friendsCount: Int,
    val isPublic: Boolean = true,
    val isVerified: Boolean = true,
    val isSignedIn: Boolean = true,
    val countryCode: String = "+92",
    val phoneNumber: String = "3001234567"
)

data class StoryItem(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val authorColorHex: Long,
    @DrawableRes val previewDrawableRes: Int? = null,
    val previewUri: String? = null,
    val caption: String,
    val timeAgo: String,
    val viewerCount: Int,
    val isViewed: Boolean = false,
    val isOwnStory: Boolean = false,
    val accentStartHex: Long = 0xFF635BFF,
    val accentEndHex: Long = 0xFFFF3E55
)

data class CommentReply(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val authorColorHex: Long,
    val text: String,
    val timeAgo: String,
    val likesCount: Int,
    val isLiked: Boolean = false
)

data class PostComment(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val authorColorHex: Long,
    val text: String,
    val timeAgo: String,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val replies: List<CommentReply> = emptyList()
)

data class FeedPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val authorColorHex: Long,
    val isVerified: Boolean = false,
    val timeAgo: String,
    val caption: String,
    val tags: List<String> = emptyList(),
    val mediaType: MediaType = MediaType.NONE,
    @DrawableRes val mediaDrawableRes: Int? = null,
    val mediaUri: String? = null,
    val videoDurationLabel: String? = null,
    val isFollowingAuthor: Boolean = false,
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val comments: List<PostComment> = emptyList(),
    val sharesCount: Int = 0,
    val isSaved: Boolean = false,
    val groupName: String? = null
)

data class ReelItem(
    val id: String,
    val creatorName: String,
    val creatorHandle: String,
    val creatorInitials: String,
    val creatorColorHex: Long,
    val isVerified: Boolean = false,
    val caption: String,
    val audioTrack: String,
    val tags: List<String> = emptyList(),
    @DrawableRes val backdropDrawableRes: Int,
    val accentColorHex: Long,
    val secondaryColorHex: Long,
    val durationSeconds: Int = 18,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val comments: List<PostComment> = emptyList(),
    val sharesCount: Int,
    val savesCount: Int,
    val isSaved: Boolean = false,
    val isFollowingCreator: Boolean = false
)

data class CommunityGroup(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val memberCount: Int,
    val isJoined: Boolean = false,
    val accentColorHex: Long,
    @DrawableRes val bannerDrawableRes: Int,
    val recentActivityLabel: String,
    val tags: List<String>
)

data class HashtagTrend(
    val tag: String,
    val postCountLabel: String,
    val growthLabel: String
)

data class ChatMessage(
    val id: String,
    val senderIsMe: Boolean,
    val text: String,
    val imageUri: String? = null,
    @DrawableRes val imageDrawableRes: Int? = null,
    val timeLabel: String,
    val reaction: String? = null
)

data class ChatThread(
    val id: String,
    val peerName: String,
    val peerHandle: String,
    val peerInitials: String,
    val peerColorHex: Long,
    val isOnline: Boolean,
    val unreadCount: Int,
    val lastTimeLabel: String,
    val messages: List<ChatMessage>
)

data class SocialNotification(
    val id: String,
    val type: NotificationType,
    val actorName: String,
    val actorInitials: String,
    val actorColorHex: Long,
    val message: String,
    val timeAgo: String,
    val isRead: Boolean = false,
    val targetLabel: String? = null
)
