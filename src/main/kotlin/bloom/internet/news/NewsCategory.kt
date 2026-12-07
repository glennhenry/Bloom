package bloom.internet.news

/**
 * News category.
 * @property id Unique identifier.
 * @property display Display name.
 */
data class NewsCategory(
    val id: String,
    val display: String
)

val newsCategories = listOf(
    NewsCategory("world", "World"),
    NewsCategory("politics", "Politics"),
    NewsCategory("finance", "Finance"),
    NewsCategory("health", "Health"),
    NewsCategory("lifestyle", "Lifestyle"),
    NewsCategory("culinary", "Culinary"),
    NewsCategory("gossip", "Gossip"),
    NewsCategory("beauty", "Beauty"),
    NewsCategory("science-tech", "Science & Technology"),
    NewsCategory("entertainment", "Entertainment"),
    NewsCategory("kpop", "K-pop"),
    NewsCategory("movies", "Movies"),
    NewsCategory("music", "Music"),
    NewsCategory("gaming", "Gaming"),
    NewsCategory("sports", "Sports"),
    NewsCategory("others", "Others"),
)
