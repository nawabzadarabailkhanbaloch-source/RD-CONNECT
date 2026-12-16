package com.example.data

import com.example.R
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.CommentReply
import com.example.model.CommunityGroup
import com.example.model.FeedPost
import com.example.model.HashtagTrend
import com.example.model.MediaType
import com.example.model.NotificationType
import com.example.model.PostComment
import com.example.model.ReelItem
import com.example.model.SocialNotification
import com.example.model.StoryItem
import com.example.model.UserProfile

object SocialSeedData {

    val initialUser = UserProfile(
        id = "me",
        name = "Riya Deshmukh",
        handle = "@riyacreates",
        bio = "Visual storyteller, coffee snob & motion designer. Building vibrant moments across frames.",
        location = "San Francisco, CA",
        avatarInitials = "RD",
        avatarColorHex = 0xFFFF3E55,
        coverDrawableRes = R.drawable.img_cover_cityscape,
        followersCount = 14820,
        followingCount = 412,
        friendsCount = 186,
        isPublic = true,
        isVerified = true,
        isSignedIn = true,
        countryCode = "+92",
        phoneNumber = "3001234567"
    )

    val initialStories = listOf(
        StoryItem(
            id = "story_me",
            authorName = "Your Story",
            authorHandle = "@riyacreates",
            authorInitials = "RD",
            authorColorHex = 0xFFFF3E55,
            previewDrawableRes = R.drawable.img_cover_cityscape,
            caption = "Golden hour rooftop scouting before tonight's creator meetup.",
            timeAgo = "2h ago",
            viewerCount = 342,
            isViewed = false,
            isOwnStory = true,
            accentStartHex = 0xFFFF3E55,
            accentEndHex = 0xFF635BFF
        ),
        StoryItem(
            id = "story_1",
            authorName = "Kai Mercer",
            authorHandle = "@kaimercer",
            authorInitials = "KM",
            authorColorHex = 0xFF635BFF,
            previewDrawableRes = R.drawable.img_reel_skate_sunset,
            caption = "Boardwalk sunset session hitting 60fps buttery smooth.",
            timeAgo = "25m ago",
            viewerCount = 1284,
            isViewed = false,
            accentStartHex = 0xFFFF7A00,
            accentEndHex = 0xFFFF3E55
        ),
        StoryItem(
            id = "story_2",
            authorName = "Sora Takahashi",
            authorHandle = "@sorashoots",
            authorInitials = "ST",
            authorColorHex = 0xFF009EC2,
            previewDrawableRes = R.drawable.img_post_neon_street,
            caption = "Rainy alley reflections on a 35mm f/1.4 prime lens.",
            timeAgo = "1h ago",
            viewerCount = 890,
            isViewed = false,
            accentStartHex = 0xFF00D4FF,
            accentEndHex = 0xFF635BFF
        ),
        StoryItem(
            id = "story_3",
            authorName = "Elena Vance",
            authorHandle = "@elenastudio",
            authorInitials = "EV",
            authorColorHex = 0xFFE11D48,
            previewDrawableRes = R.drawable.img_post_coffee_studio,
            caption = "Morning espresso + storyboard sketches for Episode 14.",
            timeAgo = "3h ago",
            viewerCount = 615,
            isViewed = false,
            accentStartHex = 0xFFEC4899,
            accentEndHex = 0xFFF59E0B
        ),
        StoryItem(
            id = "story_4",
            authorName = "Marcus Cole",
            authorHandle = "@marcusbeats",
            authorInitials = "MC",
            authorColorHex = 0xFF10B981,
            previewDrawableRes = null,
            caption = "Dropping a new synthwave reel audio pack at midnight! Stay tuned.",
            timeAgo = "5h ago",
            viewerCount = 1940,
            isViewed = true,
            accentStartHex = 0xFF10B981,
            accentEndHex = 0xFF3B82F6
        ),
        StoryItem(
            id = "story_5",
            authorName = "Zoe Lin",
            authorHandle = "@zoetravels",
            authorInitials = "ZL",
            authorColorHex = 0xFFF59E0B,
            previewDrawableRes = R.drawable.img_cover_cityscape,
            caption = "Bay skyline never misses when the twilight haze rolls in.",
            timeAgo = "8h ago",
            viewerCount = 472,
            isViewed = true,
            accentStartHex = 0xFF8B5CF6,
            accentEndHex = 0xFF06B6D4
        )
    )

    val initialPosts = listOf(
        FeedPost(
            id = "post_1",
            authorId = "elena",
            authorName = "Elena Vance",
            authorHandle = "@elenastudio",
            authorInitials = "EV",
            authorColorHex = 0xFFE11D48,
            isVerified = true,
            timeAgo = "18m ago",
            caption = "Slow mornings at the studio before a full day of color grading. Iced oat latte, silver X-T4, and fresh botanical sketches to spark ideas.",
            tags = listOf("#CreatorDesk", "#FilmPhotography", "#MorningRitual"),
            mediaType = MediaType.IMAGE,
            mediaDrawableRes = R.drawable.img_post_coffee_studio,
            isFollowingAuthor = true,
            likesCount = 1428,
            isLiked = false,
            comments = listOf(
                PostComment(
                    id = "c1",
                    authorName = "Kai Mercer",
                    authorHandle = "@kaimercer",
                    authorInitials = "KM",
                    authorColorHex = 0xFF635BFF,
                    text = "That lighting through the monstera leaf is unreal!",
                    timeAgo = "12m ago",
                    likesCount = 24,
                    replies = listOf(
                        CommentReply(
                            id = "r1",
                            authorName = "Elena Vance",
                            authorHandle = "@elenastudio",
                            authorInitials = "EV",
                            authorColorHex = 0xFFE11D48,
                            text = "Thanks Kai! 9 AM window light hits the desk just right.",
                            timeAgo = "8m ago",
                            likesCount = 9
                        )
                    )
                ),
                PostComment(
                    id = "c2",
                    authorName = "Riya Deshmukh",
                    authorHandle = "@riyacreates",
                    authorInitials = "RD",
                    authorColorHex = 0xFFFF3E55,
                    text = "Need to know what film sim recipe you used here.",
                    timeAgo = "5m ago",
                    likesCount = 11
                )
            ),
            sharesCount = 64,
            isSaved = true
        ),
        FeedPost(
            id = "post_2",
            authorId = "sora",
            authorName = "Sora Takahashi",
            authorHandle = "@sorashoots",
            authorInitials = "ST",
            authorColorHex = 0xFF009EC2,
            isVerified = true,
            timeAgo = "1h ago",
            caption = "Walked three miles in the rain just for these neon puddles. Nothing beats cyan and coral bouncing off wet asphalt after dusk.",
            tags = listOf("#StreetPhotography", "#NightWalk", "#NeonVibes"),
            mediaType = MediaType.IMAGE,
            mediaDrawableRes = R.drawable.img_post_neon_street,
            isFollowingAuthor = true,
            likesCount = 3892,
            isLiked = true,
            comments = listOf(
                PostComment(
                    id = "c3",
                    authorName = "Zoe Lin",
                    authorHandle = "@zoetravels",
                    authorInitials = "ZL",
                    authorColorHex = 0xFFF59E0B,
                    text = "The contrast on the umbrellas and signs feels straight out of a cinema still.",
                    timeAgo = "42m ago",
                    likesCount = 41,
                    replies = listOf(
                        CommentReply(
                            id = "r2",
                            authorName = "Sora Takahashi",
                            authorHandle = "@sorashoots",
                            authorInitials = "ST",
                            authorColorHex = 0xFF009EC2,
                            text = "Shot wide open at f/1.4 and pushed highlights slightly cool!",
                            timeAgo = "30m ago",
                            likesCount = 15
                        )
                    )
                )
            ),
            sharesCount = 219,
            isSaved = false,
            groupName = "Urban Lens Collective"
        ),
        FeedPost(
            id = "post_3",
            authorId = "kai",
            authorName = "Kai Mercer",
            authorHandle = "@kaimercer",
            authorInitials = "KM",
            authorColorHex = 0xFF635BFF,
            isVerified = true,
            timeAgo = "3h ago",
            caption = "Caught the cleanest golden-hour carve along the ocean boardwalk. Full vertical cut is live on Reels too — turn the audio up!",
            tags = listOf("#SkateLife", "#GoldenHour", "#CoastalVibes"),
            mediaType = MediaType.VIDEO,
            mediaDrawableRes = R.drawable.img_reel_skate_sunset,
            videoDurationLabel = "0:24",
            isFollowingAuthor = false,
            likesCount = 5210,
            isLiked = false,
            comments = listOf(
                PostComment(
                    id = "c4",
                    authorName = "Marcus Cole",
                    authorHandle = "@marcusbeats",
                    authorInitials = "MC",
                    authorColorHex = 0xFF10B981,
                    text = "This clip pairs so cleanly with analog synth drums.",
                    timeAgo = "2h ago",
                    likesCount = 52
                )
            ),
            sharesCount = 418,
            isSaved = false
        ),
        FeedPost(
            id = "post_4",
            authorId = "marcus",
            authorName = "Marcus Cole",
            authorHandle = "@marcusbeats",
            authorInitials = "MC",
            authorColorHex = 0xFF10B981,
            isVerified = false,
            timeAgo = "5h ago",
            caption = "Quick poll for fellow creators: are you editing vertical short-form videos directly on mobile now or still bouncing back to desktop timelines? Drop your favorite workflow below!",
            tags = listOf("#CreatorWorkflow", "#ShortForm", "#EditingTips"),
            mediaType = MediaType.NONE,
            isFollowingAuthor = true,
            likesCount = 674,
            isLiked = false,
            comments = listOf(
                PostComment(
                    id = "c5",
                    authorName = "Elena Vance",
                    authorHandle = "@elenastudio",
                    authorInitials = "EV",
                    authorColorHex = 0xFFE11D48,
                    text = "Rough cuts on phone while commuting, final color & sound mix on desktop.",
                    timeAgo = "4h ago",
                    likesCount = 31,
                    replies = listOf(
                        CommentReply(
                            id = "r3",
                            authorName = "Marcus Cole",
                            authorHandle = "@marcusbeats",
                            authorInitials = "MC",
                            authorColorHex = 0xFF10B981,
                            text = "Hybrid workflow really is the sweet spot.",
                            timeAgo = "3h ago",
                            likesCount = 7
                        )
                    )
                )
            ),
            sharesCount = 28,
            isSaved = false,
            groupName = "Indie Creators Guild"
        ),
        FeedPost(
            id = "post_5",
            authorId = "me",
            authorName = "Riya Deshmukh",
            authorHandle = "@riyacreates",
            authorInitials = "RD",
            authorColorHex = 0xFFFF3E55,
            isVerified = true,
            timeAgo = "1d ago",
            caption = "Hosted our first RD Social rooftop twilight mixer overlooking the bay! Grateful for everyone who brought cameras, beats, and good energy.",
            tags = listOf("#RDSocial", "#CommunityMeetup", "#Skyline"),
            mediaType = MediaType.IMAGE,
            mediaDrawableRes = R.drawable.img_cover_cityscape,
            isFollowingAuthor = true,
            likesCount = 2190,
            isLiked = true,
            comments = listOf(
                PostComment(
                    id = "c6",
                    authorName = "Sora Takahashi",
                    authorHandle = "@sorashoots",
                    authorInitials = "ST",
                    authorColorHex = 0xFF009EC2,
                    text = "Best meetup of the year. Already excited for the next one!",
                    timeAgo = "20h ago",
                    likesCount = 39
                )
            ),
            sharesCount = 112,
            isSaved = true
        )
    )

    val initialReels = listOf(
        ReelItem(
            id = "reel_1",
            creatorName = "Kai Mercer",
            creatorHandle = "@kaimercer",
            creatorInitials = "KM",
            creatorColorHex = 0xFF635BFF,
            isVerified = true,
            caption = "Chasing the Pacific sunset down the wooden boardwalk. Wait for the power-slide at the bend!",
            audioTrack = "Midnight Drift — Marcus Cole & The Waves",
            tags = listOf("#SkateReels", "#SunsetCarve", "#GoldenHour"),
            backdropDrawableRes = R.drawable.img_reel_skate_sunset,
            accentColorHex = 0xFFFF6B35,
            secondaryColorHex = 0xFFFF3E55,
            durationSeconds = 18,
            likesCount = 24800,
            isLiked = false,
            comments = listOf(
                PostComment(
                    id = "rc1",
                    authorName = "Zoe Lin",
                    authorHandle = "@zoetravels",
                    authorInitials = "ZL",
                    authorColorHex = 0xFFF59E0B,
                    text = "The sky colors look painted! Which boardwalk is this?",
                    timeAgo = "1h ago",
                    likesCount = 87,
                    replies = listOf(
                        CommentReply(
                            id = "rr1",
                            authorName = "Kai Mercer",
                            authorHandle = "@kaimercer",
                            authorInitials = "KM",
                            authorColorHex = 0xFF635BFF,
                            text = "Just north of Santa Cruz! Best at 6:45 PM.",
                            timeAgo = "45m ago",
                            likesCount = 29
                        )
                    )
                )
            ),
            sharesCount = 1840,
            savesCount = 3420,
            isSaved = false,
            isFollowingCreator = false
        ),
        ReelItem(
            id = "reel_2",
            creatorName = "Sora Takahashi",
            creatorHandle = "@sorashoots",
            creatorInitials = "ST",
            creatorColorHex = 0xFF009EC2,
            isVerified = true,
            caption = "3 tricks to make rainy night street clips pop without blowing out neon signs.",
            audioTrack = "Cyber Rain (Lo-Fi Edit) — Neon District",
            tags = listOf("#PhotoTips", "#NightReels", "#Cyberpunk"),
            backdropDrawableRes = R.drawable.img_post_neon_street,
            accentColorHex = 0xFF00D4FF,
            secondaryColorHex = 0xFF635BFF,
            durationSeconds = 22,
            likesCount = 41200,
            isLiked = true,
            comments = listOf(
                PostComment(
                    id = "rc2",
                    authorName = "Riya Deshmukh",
                    authorHandle = "@riyacreates",
                    authorInitials = "RD",
                    authorColorHex = 0xFFFF3E55,
                    text = "Underexposing by -0.7 EV in the rain is a game changer.",
                    timeAgo = "3h ago",
                    likesCount = 114
                )
            ),
            sharesCount = 4120,
            savesCount = 8900,
            isSaved = true,
            isFollowingCreator = true
        ),
        ReelItem(
            id = "reel_3",
            creatorName = "Elena Vance",
            creatorHandle = "@elenastudio",
            creatorInitials = "EV",
            creatorColorHex = 0xFFE11D48,
            isVerified = true,
            caption = "POV: Designing a brand identity in 60 seconds with espresso & analog film inspiration.",
            audioTrack = "Sunlit Morning — Acoustic Studio Sessions",
            tags = listOf("#DesignProcess", "#AestheticDesk", "#StudioVlog"),
            backdropDrawableRes = R.drawable.img_post_coffee_studio,
            accentColorHex = 0xFFF59E0B,
            secondaryColorHex = 0xFFE11D48,
            durationSeconds = 15,
            likesCount = 18650,
            isLiked = false,
            comments = listOf(
                PostComment(
                    id = "rc3",
                    authorName = "Marcus Cole",
                    authorHandle = "@marcusbeats",
                    authorInitials = "MC",
                    authorColorHex = 0xFF10B981,
                    text = "Cleanest desk setup on the entire app!",
                    timeAgo = "5h ago",
                    likesCount = 45
                )
            ),
            sharesCount = 920,
            savesCount = 2780,
            isSaved = false,
            isFollowingCreator = true
        ),
        ReelItem(
            id = "reel_4",
            creatorName = "Riya Deshmukh",
            creatorHandle = "@riyacreates",
            creatorInitials = "RD",
            creatorColorHex = 0xFFFF3E55,
            isVerified = true,
            caption = "Blue hour rooftop timelapse from 32 floors up. Swipe through for the full behind-the-scenes!",
            audioTrack = "Skyline Echoes — RD Original Audio",
            tags = listOf("#Timelapse", "#CityLights", "#Rooftop"),
            backdropDrawableRes = R.drawable.img_cover_cityscape,
            accentColorHex = 0xFF8B5CF6,
            secondaryColorHex = 0xFF00D4FF,
            durationSeconds = 16,
            likesCount = 15900,
            isLiked = false,
            comments = emptyList(),
            sharesCount = 610,
            savesCount = 1490,
            isSaved = false,
            isFollowingCreator = true
        )
    )

    val initialTrends = listOf(
        HashtagTrend("#GoldenHourReels", "128K posts", "+42%"),
        HashtagTrend("#CreatorDesk", "64.2K posts", "+28%"),
        HashtagTrend("#NeonStreetWalk", "93.5K posts", "+61%"),
        HashtagTrend("#IndieCreators", "47.1K posts", "+19%"),
        HashtagTrend("#AnalogFilm35mm", "81.9K posts", "+35%"),
        HashtagTrend("#RDSocialMeetup", "22.4K posts", "+88%")
    )

    val initialGroups = listOf(
        CommunityGroup(
            id = "grp_1",
            name = "Urban Lens Collective",
            category = "Photography",
            description = "Street, architecture, and night photographers sharing lens recipes, location pins, and weekly photo walks.",
            memberCount = 42800,
            isJoined = true,
            accentColorHex = 0xFF009EC2,
            bannerDrawableRes = R.drawable.img_post_neon_street,
            recentActivityLabel = "142 new posts today",
            tags = listOf("#StreetPhoto", "#NightWalk", "#35mm")
        ),
        CommunityGroup(
            id = "grp_2",
            name = "Indie Creators Guild",
            category = "Video & Design",
            description = "Short-form editors, colorists, and motion artists trading transitions, LUTs, and storytelling breakdowns.",
            memberCount = 29450,
            isJoined = true,
            accentColorHex = 0xFF635BFF,
            bannerDrawableRes = R.drawable.img_post_coffee_studio,
            recentActivityLabel = "89 new posts today",
            tags = listOf("#ReelsEditing", "#MotionDesign", "#Workflow")
        ),
        CommunityGroup(
            id = "grp_3",
            name = "Sunset Riders & Skate",
            category = "Action & Lifestyle",
            description = "Coastal cruisers, longboarders, and action videographers documenting golden-hour lines around the world.",
            memberCount = 18900,
            isJoined = false,
            accentColorHex = 0xFFFF3E55,
            bannerDrawableRes = R.drawable.img_reel_skate_sunset,
            recentActivityLabel = "64 new posts today",
            tags = listOf("#SkateLife", "#Boardwalk", "#ActionCam")
        ),
        CommunityGroup(
            id = "grp_4",
            name = "Rooftop Sound & Mixers",
            category = "Music & Events",
            description = "DJs, synth producers, and live visual artists hosting local twilight pop-up sessions and creator hangouts.",
            memberCount = 15320,
            isJoined = false,
            accentColorHex = 0xFFF59E0B,
            bannerDrawableRes = R.drawable.img_cover_cityscape,
            recentActivityLabel = "51 new posts today",
            tags = listOf("#Synthwave", "#LiveSets", "#Meetups")
        )
    )

    val initialThreads = listOf(
        ChatThread(
            id = "chat_1",
            peerName = "Elena Vance",
            peerHandle = "@elenastudio",
            peerInitials = "EV",
            peerColorHex = 0xFFE11D48,
            isOnline = true,
            unreadCount = 2,
            lastTimeLabel = "2m",
            messages = listOf(
                ChatMessage(
                    id = "m1",
                    senderIsMe = false,
                    text = "Hey Riya! Just saw your rooftop meetup post — the skyline shot looks phenomenal.",
                    timeLabel = "11:24 AM"
                ),
                ChatMessage(
                    id = "m2",
                    senderIsMe = true,
                    text = "Thank you!! Wish you could have made it up before sunset.",
                    timeLabel = "11:26 AM",
                    reaction = "❤️"
                ),
                ChatMessage(
                    id = "m3",
                    senderIsMe = false,
                    text = "Captured this vibe at the studio this morning — ready to collab on next week's reel?",
                    imageDrawableRes = R.drawable.img_post_coffee_studio,
                    timeLabel = "11:28 AM"
                )
            )
        ),
        ChatThread(
            id = "chat_2",
            peerName = "Kai Mercer",
            peerHandle = "@kaimercer",
            peerInitials = "KM",
            peerColorHex = 0xFF635BFF,
            isOnline = true,
            unreadCount = 0,
            lastTimeLabel = "18m",
            messages = listOf(
                ChatMessage(
                    id = "m4",
                    senderIsMe = true,
                    text = "That boardwalk carve reel is trending on Explore right now!",
                    timeLabel = "10:45 AM"
                ),
                ChatMessage(
                    id = "m5",
                    senderIsMe = false,
                    text = "No way! Let's shoot a dual-angle sunset edit this Friday.",
                    timeLabel = "10:52 AM",
                    reaction = "🔥"
                )
            )
        ),
        ChatThread(
            id = "chat_3",
            peerName = "Sora Takahashi",
            peerHandle = "@sorashoots",
            peerInitials = "ST",
            peerColorHex = 0xFF009EC2,
            isOnline = false,
            unreadCount = 1,
            lastTimeLabel = "1h",
            messages = listOf(
                ChatMessage(
                    id = "m6",
                    senderIsMe = false,
                    text = "Sent over the rainy neon presets to the Urban Lens group!",
                    imageDrawableRes = R.drawable.img_post_neon_street,
                    timeLabel = "9:40 AM"
                )
            )
        ),
        ChatThread(
            id = "chat_4",
            peerName = "Marcus Cole",
            peerHandle = "@marcusbeats",
            peerInitials = "MC",
            peerColorHex = 0xFF10B981,
            isOnline = true,
            unreadCount = 0,
            lastTimeLabel = "3h",
            messages = listOf(
                ChatMessage(
                    id = "m7",
                    senderIsMe = false,
                    text = "Mastering the new synth track for your Reels audio library tonight.",
                    timeLabel = "Yesterday"
                )
            )
        )
    )

    val initialNotifications = listOf(
        SocialNotification(
            id = "n1",
            type = NotificationType.LIKE,
            actorName = "Kai Mercer",
            actorInitials = "KM",
            actorColorHex = 0xFF635BFF,
            message = "liked your rooftop twilight post and 48 others reacted",
            timeAgo = "4m ago",
            isRead = false,
            targetLabel = "Rooftop mixer"
        ),
        SocialNotification(
            id = "n2",
            type = NotificationType.COMMENT,
            actorName = "Elena Vance",
            actorInitials = "EV",
            actorColorHex = 0xFFE11D48,
            message = "replied to your comment: \"9 AM window light hits the desk just right.\"",
            timeAgo = "15m ago",
            isRead = false,
            targetLabel = "CreatorDesk"
        ),
        SocialNotification(
            id = "n3",
            type = NotificationType.FOLLOW,
            actorName = "Zoe Lin",
            actorInitials = "ZL",
            actorColorHex = 0xFFF59E0B,
            message = "started following you and added you to Close Friends",
            timeAgo = "42m ago",
            isRead = false
        ),
        SocialNotification(
            id = "n4",
            type = NotificationType.MENTION,
            actorName = "Sora Takahashi",
            actorInitials = "ST",
            actorColorHex = 0xFF009EC2,
            message = "mentioned @riyacreates in Urban Lens Collective",
            timeAgo = "2h ago",
            isRead = true,
            targetLabel = "Urban Lens"
        ),
        SocialNotification(
            id = "n5",
            type = NotificationType.GROUP,
            actorName = "Indie Creators Guild",
            actorInitials = "IC",
            actorColorHex = 0xFF10B981,
            message = "Weekly Reel Challenge #18 is open for submissions!",
            timeAgo = "5h ago",
            isRead = true
        )
    )
}
