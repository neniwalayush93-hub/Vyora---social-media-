package com.example.data

import com.example.R
import com.google.firebase.Timestamp

data class CreatorInfo(
    val id: String,
    val displayName: String,
    val handle: String,
    val bio: String,
    val location: String,
    val avatarKey: String,
    val followersCount: Long,
    val followingCount: Long,
    val likesCount: Long,
    val isLive: Boolean = false,
    val isCurated: Boolean = true,
    val passions: List<String> = emptyList()
)

data class LiveHighlight(
    val id: String,
    val creator: CreatorInfo,
    val title: String,
    val badge: String, // Live or Premier
    val mediaKey: String,
    val viewers: Long,
    val likes: Long,
    val comments: Long
)

data class FeedItemUi(
    val id: String,
    val userId: String,
    val authorName: String,
    val authorHandle: String,
    val authorAvatarKey: String,
    val caption: String,
    val location: String,
    val mediaType: String, // photo, video, reel
    val mediaKey: String,
    val mediaData: String,
    val tags: List<String>,
    val likesCount: Long,
    val commentsCount: Long,
    val viewsCount: Long,
    val createdAtMillis: Long,
    val isRemote: Boolean,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false
)

data class StoryItemUi(
    val id: String,
    val userId: String,
    val authorName: String,
    val authorHandle: String,
    val authorAvatarKey: String,
    val mediaKey: String,
    val mediaData: String,
    val caption: String,
    val likesCount: Long,
    val viewsCount: Long,
    val isSeen: Boolean = false,
    val isRemote: Boolean = false
)

object VyoraCatalog {
    val allPassions: List<String> = listOf(
        "Music", "Movie", "Books", "Gaming", "Nature",
        "Adventure", "Wellness", "Design", "Tech", "Singing",
        "Cycling", "News", "Football", "Travel", "Fashion", "Food"
    )

    val mediaPresetKeys: List<Pair<String, String>> = listOf(
        "studio" to "Velvet Studio",
        "city_night" to "Neon City",
        "campfire" to "Lake Dusk",
        "cafe" to "Morning Cafe",
        "flower" to "Plum Bloom"
    )

    fun drawableForKey(key: String): Int = when (key) {
        "studio" -> R.drawable.img_post_studio
        "city_night" -> R.drawable.img_post_city_night
        "campfire" -> R.drawable.img_post_campfire
        "cafe" -> R.drawable.img_post_cafe
        "flower" -> R.drawable.img_post_flower
        "logo" -> R.drawable.img_vyora_logo
        else -> R.drawable.img_post_studio
    }

    val curatedCreators: List<CreatorInfo> = listOf(
        CreatorInfo(
            id = "creator_charlotte",
            displayName = "Charlotte Ava",
            handle = "charlotte",
            bio = "Editorial portrait photographer & visual storyteller",
            location = "London, UK",
            avatarKey = "studio",
            followersCount = 248_000L,
            followingCount = 194L,
            likesCount = 3_400_000L,
            isLive = false,
            passions = listOf("Design", "Movie", "Music", "Travel")
        ),
        CreatorInfo(
            id = "creator_eleanor",
            displayName = "Eleanor Rosie",
            handle = "eleanor_rosie",
            bio = "Videomaker & photographer capturing moody light",
            location = "Paris, France",
            avatarKey = "flower",
            followersCount = 132_000L,
            followingCount = 120L,
            likesCount = 2_500_000L,
            isLive = false,
            passions = listOf("Nature", "Design", "Wellness", "Books")
        ),
        CreatorInfo(
            id = "creator_olivia",
            displayName = "Olivia Kaira",
            handle = "olivia_kaira",
            bio = "Night street fashion & neon city reels",
            location = "Tokyo, Japan",
            avatarKey = "city_night",
            followersCount = 418_000L,
            followingCount = 305L,
            likesCount = 5_100_000L,
            isLive = false,
            passions = listOf("Fashion", "Music", "Tech", "Adventure")
        ),
        CreatorInfo(
            id = "creator_bessie",
            displayName = "Bessie Cooper",
            handle = "bessicop",
            bio = "Vision Day Creator • Live sessions & behind the lens",
            location = "Berlin, Germany",
            avatarKey = "campfire",
            followersCount = 655_000L,
            followingCount = 121L,
            likesCount = 7_800_000L,
            isLive = true,
            passions = listOf("Adventure", "Nature", "Singing", "Cycling")
        ),
        CreatorInfo(
            id = "creator_lilly",
            displayName = "Lilly M",
            handle = "lilly_m",
            bio = "Artisan cafes, warm ceramics & slow mornings",
            location = "Copenhagen, Denmark",
            avatarKey = "cafe",
            followersCount = 89_200L,
            followingCount = 240L,
            likesCount = 920_000L,
            isLive = false,
            passions = listOf("Food", "Books", "Design", "Wellness")
        )
    )

    val liveHighlights: List<LiveHighlight> = listOf(
        LiveHighlight(
            id = "live_campfire",
            creator = curatedCreators[3],
            title = "Twilight Lake Campfire Q&A",
            badge = "Live",
            mediaKey = "campfire",
            viewers = 1_240L,
            likes = 358L,
            comments = 42L
        ),
        LiveHighlight(
            id = "premier_cafe",
            creator = curatedCreators[4],
            title = "Slow Morning Brew Premiere",
            badge = "Premier",
            mediaKey = "cafe",
            viewers = 1_180L,
            likes = 225L,
            comments = 18L
        )
    )

    private val baseTime = 1_735_400_000_000L

    val curatedStories: List<StoryItemUi> = listOf(
        StoryItemUi(
            id = "story_lilly",
            userId = "creator_lilly",
            authorName = "Lilly M",
            authorHandle = "lilly_m",
            authorAvatarKey = "cafe",
            mediaKey = "cafe",
            mediaData = "",
            caption = "Morning pour-over & quiet light",
            likesCount = 412L,
            viewsCount = 2_400L
        ),
        StoryItemUi(
            id = "story_camila",
            userId = "creator_charlotte",
            authorName = "Charlotte",
            authorHandle = "charlotte",
            authorAvatarKey = "studio",
            mediaKey = "studio",
            mediaData = "",
            caption = "Backstage velvet portrait session",
            likesCount = 1_205L,
            viewsCount = 6_800L
        ),
        StoryItemUi(
            id = "story_olivia",
            userId = "creator_olivia",
            authorName = "Olivia",
            authorHandle = "olivia_kaira",
            authorAvatarKey = "city_night",
            mediaKey = "city_night",
            mediaData = "",
            caption = "Tokyo midnight bokeh walk",
            likesCount = 2_180L,
            viewsCount = 9_100L
        ),
        StoryItemUi(
            id = "story_bessie",
            userId = "creator_bessie",
            authorName = "Bessie",
            authorHandle = "bessicop",
            authorAvatarKey = "campfire",
            mediaKey = "campfire",
            mediaData = "",
            caption = "Live by the alpine lake tonight",
            likesCount = 980L,
            viewsCount = 4_900L
        ),
        StoryItemUi(
            id = "story_eleanor",
            userId = "creator_eleanor",
            authorName = "Eleanor",
            authorHandle = "eleanor_rosie",
            authorAvatarKey = "flower",
            mediaKey = "flower",
            mediaData = "",
            caption = "Macro studies in deep plum",
            likesCount = 670L,
            viewsCount = 3_200L
        )
    )

    val curatedPosts: List<FeedItemUi> = listOf(
        FeedItemUi(
            id = "curated_post_1",
            userId = "creator_charlotte",
            authorName = "Charlotte Ava",
            authorHandle = "charlotte",
            authorAvatarKey = "studio",
            caption = "Golden rim light against crimson velvet curtains. Shot on 50mm f/1.4",
            location = "London, UK",
            mediaType = "photo",
            mediaKey = "studio",
            mediaData = "",
            tags = listOf("Design", "Fashion", "Movie"),
            likesCount = 23_500L,
            commentsCount = 1_300L,
            viewsCount = 84_200L,
            createdAtMillis = baseTime,
            isRemote = false
        ),
        FeedItemUi(
            id = "curated_post_2",
            userId = "creator_olivia",
            authorName = "Olivia Kaira",
            authorHandle = "olivia_kaira",
            authorAvatarKey = "city_night",
            caption = "Midnight reflections after rain in the neon district",
            location = "Shibuya, Tokyo",
            mediaType = "reel",
            mediaKey = "city_night",
            mediaData = "",
            tags = listOf("Fashion", "Travel", "Music"),
            likesCount = 31_200L,
            commentsCount = 2_410L,
            viewsCount = 142_000L,
            createdAtMillis = baseTime - 3_600_000L,
            isRemote = false
        ),
        FeedItemUi(
            id = "curated_post_3",
            userId = "creator_bessie",
            authorName = "Bessie Cooper",
            authorHandle = "bessicop",
            authorAvatarKey = "campfire",
            caption = "Nothing beats a twilight campfire reflected across still alpine water",
            location = "Dolomites, Italy",
            mediaType = "video",
            mediaKey = "campfire",
            mediaData = "",
            tags = listOf("Nature", "Adventure", "Travel"),
            likesCount = 18_900L,
            commentsCount = 742L,
            viewsCount = 67_500L,
            createdAtMillis = baseTime - 7_200_000L,
            isRemote = false
        ),
        FeedItemUi(
            id = "curated_post_4",
            userId = "creator_eleanor",
            authorName = "Eleanor Rosie",
            authorHandle = "eleanor_rosie",
            authorAvatarKey = "flower",
            caption = "Velvet petals glowing inside deep twilight violet",
            location = "Paris, France",
            mediaType = "reel",
            mediaKey = "flower",
            mediaData = "",
            tags = listOf("Nature", "Design", "Wellness"),
            likesCount = 14_600L,
            commentsCount = 528L,
            viewsCount = 51_800L,
            createdAtMillis = baseTime - 10_800_000L,
            isRemote = false
        ),
        FeedItemUi(
            id = "curated_post_5",
            userId = "creator_lilly",
            authorName = "Lilly M",
            authorHandle = "lilly_m",
            authorAvatarKey = "cafe",
            caption = "First sunlight hitting warm walnut wood & fresh espresso",
            location = "Copenhagen",
            mediaType = "photo",
            mediaKey = "cafe",
            mediaData = "",
            tags = listOf("Food", "Wellness", "Design"),
            likesCount = 9_420L,
            commentsCount = 316L,
            viewsCount = 29_300L,
            createdAtMillis = baseTime - 14_400_000L,
            isRemote = false
        )
    )

    val curatedComments: Map<String, List<VyoraComment>> = mapOf(
        "curated_post_1" to listOf(
            VyoraComment(
                id = "cc1",
                postId = "curated_post_1",
                userId = "creator_eleanor",
                authorName = "Eleanor Rosie",
                authorHandle = "eleanor_rosie",
                authorAvatarKey = "flower",
                text = "That rim light on the hair is pure cinema!",
                createdAt = Timestamp.now()
            ),
            VyoraComment(
                id = "cc2",
                postId = "curated_post_1",
                userId = "creator_olivia",
                authorName = "Olivia Kaira",
                authorHandle = "olivia_kaira",
                authorAvatarKey = "city_night",
                text = "The velvet backdrop pairs so well with warm tungsten.",
                createdAt = Timestamp.now()
            )
        ),
        "curated_post_2" to listOf(
            VyoraComment(
                id = "cc3",
                postId = "curated_post_2",
                userId = "creator_bessie",
                authorName = "Bessie Cooper",
                authorHandle = "bessicop",
                authorAvatarKey = "campfire",
                text = "Tokyo at night always hits different!",
                createdAt = Timestamp.now()
            )
        )
    )

    fun seedNotifications(recipientId: String): List<VyoraNotification> = listOf(
        VyoraNotification(
            id = "notif_seed_1",
            recipientId = recipientId,
            fromUserId = "creator_charlotte",
            fromName = "Charlotte Ava",
            fromAvatarKey = "studio",
            type = "like",
            message = "liked your latest reel on Vyora",
            postId = "curated_post_1",
            read = false,
            createdAt = Timestamp.now()
        ),
        VyoraNotification(
            id = "notif_seed_2",
            recipientId = recipientId,
            fromUserId = "creator_eleanor",
            fromName = "Eleanor Rosie",
            fromAvatarKey = "flower",
            type = "follow",
            message = "started following you",
            read = false,
            createdAt = Timestamp.now()
        ),
        VyoraNotification(
            id = "notif_seed_3",
            recipientId = recipientId,
            fromUserId = "creator_bessie",
            fromName = "Bessie Cooper",
            fromAvatarKey = "campfire",
            type = "comment",
            message = "commented: \"Pure cinematic lighting!\"",
            postId = "curated_post_3",
            read = true,
            createdAt = Timestamp.now()
        ),
        VyoraNotification(
            id = "notif_seed_4",
            recipientId = recipientId,
            fromUserId = "creator_olivia",
            fromName = "Olivia Kaira",
            fromAvatarKey = "city_night",
            type = "story",
            message = "replied to your story",
            read = true,
            createdAt = Timestamp.now()
        )
    )
}
