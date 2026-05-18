package com.playverse.app.data.repo

import com.playverse.app.data.model.Banner
import com.playverse.app.data.model.CartLine
import com.playverse.app.data.model.Category
import com.playverse.app.data.model.Game
import com.playverse.app.data.model.GameRating
import com.playverse.app.data.model.Order
import com.playverse.app.data.model.OrderLine
import com.playverse.app.data.model.OrderStatus
import com.playverse.app.data.model.PaymentMethod
import com.playverse.app.data.model.Review
import com.playverse.app.data.model.ReviewFilter
import com.playverse.app.data.model.ReviewSummary
import com.playverse.app.data.model.Subscription
import com.playverse.app.data.model.UserProfile
import java.net.URLEncoder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory repository seeded with a gaming-themed mock catalog. Exposes
 * StateFlows so a future Retrofit-backed implementation can swap in by
 * emitting into the same flows without touching downstream code.
 *
 * Cover/hero/screenshot artwork is generated on-demand by Pollinations.ai
 * (free, no-auth) from per-game prompts and stable seeds, so:
 *   - the URL is the only artifact we need to ship,
 *   - Coil disk-caches by URL across launches,
 *   - re-seeding the catalog re-uses the same image bytes for unchanged IDs.
 *
 * Favorites / owned ids / recently-viewed / cart / orders live here too,
 * which makes them globally observable — every surface re-renders on change
 * without cross-screen plumbing.
 */
object GameRepository {

    // 24h from process start — enough to render the offer-countdown ticker.
    private val OFFER_EXPIRY: Long = System.currentTimeMillis() + 24L * 60 * 60 * 1000

    private const val RECENTLY_VIEWED_CAP = 12

    /**
     * Per-game art-direction prompts. Declared at the *top* of the object so
     * its initializer runs before `_games` / `_orders` — both of which call
     * `seedGames()` / `seedOrders()` from their own property initializers and
     * read this map. (A `by lazy` delegate wouldn't help here: the delegate
     * field itself is still assigned in declaration order during <clinit>, so
     * a read above its declaration would see a null delegate.)
     */
    private val GAME_PROMPTS: Map<String, String> = mapOf(
        "g1"  to "epic high-fantasy game cover, knight in glowing silver armor raising a " +
            "blazing sword toward a circling dragon, ruined castle on a stormy mountain, " +
            "dramatic purple lightning sky, painterly dark fantasy art",
        "g2"  to "dark fantasy soulslike cover, hooded warrior wielding an ancient runed " +
            "longsword, kneeling before a ruined cathedral, blood-red moon, gothic " +
            "souls-like art, hand-painted",
        "g3"  to "whimsical adventure cover, lush misty valley with floating crystals " +
            "and a tiny stone cottage, ancient cliffside ruins, soft dawn light, " +
            "painterly fantasy illustration",
        "g4"  to "sci-fi space opera cover, sleek futuristic starship cruising past a " +
            "purple nebula and a ringed gas giant, neon-cyan engine trail, cinematic " +
            "AAA game key art",
        "g5"  to "cyberpunk ninja cover, masked ninja with glowing katana leaping across " +
            "neon-lit Tokyo rooftops at night, rain reflections, holographic billboards, " +
            "blade-runner aesthetic",
        "g6"  to "16-bit pixel art game cover, brave knight hero on grassy plateau with " +
            "floating golden coins and crystals, sunny blue sky, classic SNES era, " +
            "vibrant retro pixels",
        "g7"  to "gothic vampire game cover, lone hooded figure standing on a foggy cliff " +
            "above a decaying castle, crimson sunset sky, atmospheric oil-painting style, " +
            "moody horror art",
        "g8"  to "cozy storybook cover, warm little cottage with smoking chimney, sunflower " +
            "garden, golden twilight sky, hand-drawn ghibli-style illustration",
        "g9"  to "dark fantasy throne room cover, ominous black-armored king seated on an " +
            "obsidian throne wreathed in violet runes, smoky shadow tendrils, dramatic " +
            "rim lighting, AAA cinematic key art",
        "g10" to "anime JRPG game cover, young swordsman with flowing red scarf and twin " +
            "blades, surrounded by cherry-blossom storm, mountain temple in background, " +
            "vibrant cel-shaded illustration",
        "g11" to "open-world viking saga cover, axe-wielding warrior on a cliff above a " +
            "fjord with dragons circling, aurora borealis sky, epic high fantasy art, " +
            "cinematic composition",
        "g12" to "street racing game cover, hyper supercar drifting around a rain-slick " +
            "neon city corner at night, motion blur, holographic billboards reflecting " +
            "in the asphalt, automotive photography",
        "g13" to "vintage aviation game cover, classic propeller plane soaring over " +
            "emerald tropical islands, golden hour sunlight breaking through cumulus " +
            "clouds, painterly realism",
        "g14" to "stylized city builder cover, sprawling modern metropolis at golden " +
            "hour, glass skyscrapers and elevated trains, isometric perspective, " +
            "clean architectural rendering",
        "g15" to "tactical sci-fi FPS cover, four armored soldiers with plasma rifles " +
            "advancing through a fiery alien colony corridor, holographic HUD elements, " +
            "gritty cinematic key art",
        "g16" to "high-speed hack-and-slash cover, glowing cyber warrior cleaving through " +
            "holographic enemies on a digital arena, neon lightning trails, vibrant " +
            "cyber arena art",
        "g17" to "minimalist puzzle game cover, paper-craft world with origami trees and " +
            "glowing paper lanterns, dreamy pastel sky, papercut illustration, " +
            "warm-soft palette",
        "g18" to "retro pixel art cover, friendly cartoon skeleton hero with tiny sword " +
            "exploring a torch-lit pixel dungeon, 16-bit chiptune aesthetic, vibrant " +
            "pixels",
        "g19" to "surreal indie adventure cover, low-poly forest glitching with floating " +
            "vaporwave ribbons, melancholy mood, dusk pastel sky, indie game art",
        "g20" to "cute cafe management game cover, animal customers at fairy-lit outdoor " +
            "cafe tables, woodland clearing, illustrated children's-book style, " +
            "warm cozy palette",
        "g21" to "farming sim cover, moonlit pumpkin patch glowing with fireflies, " +
            "scarecrow in a wide hat under a giant harvest moon, cozy autumn night, " +
            "watercolor illustration",
        "g22" to "premium racing game cover, gleaming supercar bursting across a sunset " +
            "speedway finish line with confetti, professional gloss automotive art",
        "g23" to "sci-fi 4X strategy cover, allied fleet of starships forming a tactical " +
            "wedge over a hostile alien planet, holographic command overlay, glowing " +
            "star systems, cinematic AAA art",
        "g24" to "atmospheric horror game cover, ghostly veiled figure at the end of a " +
            "flooded mansion hallway, single candle flickering, foggy blue palette, " +
            "cinematic dread",
    )

    private val _games = MutableStateFlow(seedGames())
    val games: StateFlow<List<Game>> = _games.asStateFlow()

    private val _banners = MutableStateFlow(seedBanners())
    val banners: StateFlow<List<Banner>> = _banners.asStateFlow()

    private val _categories = MutableStateFlow(seedCategories())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _favorites = MutableStateFlow(seedWishlist())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _ownedIds = MutableStateFlow(seedOwned())
    val ownedIds: StateFlow<Set<String>> = _ownedIds.asStateFlow()

    private val _recentlyViewed = MutableStateFlow(seedRecentlyViewed())
    val recentlyViewed: StateFlow<List<String>> = _recentlyViewed.asStateFlow()

    private val _profile = MutableStateFlow(seedProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private val _cart = MutableStateFlow<List<CartLine>>(emptyList())
    val cart: StateFlow<List<CartLine>> = _cart.asStateFlow()

    private val _orders = MutableStateFlow(seedOrders())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _subscription = MutableStateFlow(seedSubscription())
    val subscription: StateFlow<Subscription> = _subscription.asStateFlow()

    // Lazy so the `DEFAULT_REVIEWS_*` constants — declared further down in
    // this file — are guaranteed initialized before [seedReviews] reads them.
    // Eager init would observe `null` because Kotlin's `<clinit>` runs top to
    // bottom and `reviewsByGame` is declared before those constants.
    private val reviewsByGame: Map<String, List<Review>> by lazy { seedReviews() }

    fun gameById(id: String): Game? = _games.value.firstOrNull { it.id == id }

    fun toggleFavorite(id: String) {
        val current = _favorites.value
        _favorites.value = if (id in current) current - id else current + id
    }

    /** Optimistically toggles ownership. Real impl would route through purchase flow. */
    fun toggleOwned(id: String) {
        val current = _ownedIds.value
        _ownedIds.value = if (id in current) current - id else current + id
    }

    /**
     * Records that the user opened the Detail page for [id]. Newest entry
     * goes to the head; the list is deduped and capped at [RECENTLY_VIEWED_CAP]
     * so it stays bounded over a long session.
     */
    fun markViewed(id: String) {
        val existing = _recentlyViewed.value
        _recentlyViewed.value = (listOf(id) + existing.filterNot { it == id })
            .take(RECENTLY_VIEWED_CAP)
    }

    // ----- cart ------------------------------------------------------------

    fun isInCart(gameId: String): Boolean = _cart.value.any { it.gameId == gameId }

    fun addToCart(gameId: String) {
        if (isInCart(gameId)) return
        val game = gameById(gameId) ?: return
        _cart.value = _cart.value + CartLine(
            gameId    = gameId,
            priceAtAdd = game.price,
            addedAtMs = System.currentTimeMillis(),
        )
    }

    fun removeFromCart(gameId: String) {
        _cart.value = _cart.value.filterNot { it.gameId == gameId }
    }

    fun clearCart() { _cart.value = emptyList() }

    fun cartSubtotal(): Double = _cart.value.sumOf { it.priceAtAdd }

    // ----- orders ----------------------------------------------------------

    /**
     * Finalizes the current cart into an [Order] using [paymentMethod], adds
     * the games to ownership, then empties the cart. Returns the receipt so
     * the UI can navigate to the confirmation page.
     */
    fun placeOrder(paymentMethod: PaymentMethod): Order {
        val lines = _cart.value.mapNotNull { line ->
            val g = gameById(line.gameId) ?: return@mapNotNull null
            OrderLine(
                gameId = g.id, title = g.title, coverUrl = g.coverUrl,
                price = line.priceAtAdd,
            )
        }
        val total = lines.sumOf { it.price }
        val order = Order(
            id = "PV-${System.currentTimeMillis() % 100_000}",
            lines = lines,
            total = total,
            paymentMethod = paymentMethod,
            placedAtMs = System.currentTimeMillis(),
            status = OrderStatus.Completed,
        )
        _orders.value = listOf(order) + _orders.value
        _ownedIds.value = _ownedIds.value + lines.map { it.gameId }
        _cart.value = emptyList()
        return order
    }

    fun orderById(id: String): Order? = _orders.value.firstOrNull { it.id == id }

    // ----- reviews ---------------------------------------------------------

    fun reviewsFor(gameId: String, filter: ReviewFilter = ReviewFilter.MostHelpful): List<Review> {
        val all = reviewsByGame[gameId].orEmpty()
        return when (filter) {
            ReviewFilter.MostHelpful -> all.sortedByDescending { it.helpfulVotes }
            ReviewFilter.Recent      -> all.sortedBy { it.postedDaysAgo }
            ReviewFilter.Critical    -> all.sortedBy { it.rating }
        }
    }

    fun reviewSummaryFor(gameId: String): ReviewSummary {
        val all = reviewsByGame[gameId].orEmpty()
        if (all.isEmpty()) return ReviewSummary.Empty
        val avg = all.sumOf { it.rating }.toDouble() / all.size
        val dist = all.groupingBy { it.rating }.eachCount()
        return ReviewSummary(average = avg, total = all.size, distribution = dist)
    }

    // ----- discovery -------------------------------------------------------

    /**
     * Returns games whose title, subtitle, or tags contain [query] (case-insensitive).
     * Empty query returns the empty list — callers decide whether to show the catalog
     * or a "Start typing" empty state.
     */
    fun search(query: String): List<Game> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val needle = trimmed.lowercase()
        return _games.value.filter { game ->
            game.title.lowercase().contains(needle) ||
                game.subtitle.lowercase().contains(needle) ||
                game.tags.any { it.lowercase().contains(needle) }
        }
    }

    /**
     * Filters games for the Home "Popular" list by category id.
     * "popular" maps to the full catalog (the default filter chip).
     */
    fun gamesByCategory(categoryId: String): List<Game> {
        val all = _games.value
        return when (categoryId) {
            "popular"   -> all
            "epic"      -> all.filter { tag -> tag.tags.any { it in EPIC_TAGS } }
            "realistic" -> all.filter { tag -> tag.tags.any { it in REALISTIC_TAGS } }
            "indie"     -> all.filter { tag -> tag.tags.any { it in INDIE_TAGS } }
            "action"    -> all.filter { tag -> tag.tags.any { it in ACTION_TAGS } }
            else        -> all
        }
    }

    /**
     * Recommendations for the Profile dashboard. We look at the genre tags of
     * the owned + recently-viewed games and surface unowned titles that share
     * at least one tag. Falls back to the first few catalog entries when the
     * user has no signal yet.
     */
    fun recommendations(limit: Int = 6): List<Game> {
        val signalIds = (_ownedIds.value + _recentlyViewed.value.toSet())
        if (signalIds.isEmpty()) return _games.value.take(limit)
        val signalTags = signalIds.mapNotNull(::gameById).flatMap { it.tags }.toSet()
        if (signalTags.isEmpty()) return _games.value.take(limit)
        return _games.value
            .filter { it.id !in _ownedIds.value && it.tags.any { tag -> tag in signalTags } }
            .take(limit)
    }

    private val EPIC_TAGS      = setOf("rpg", "fantasy", "epic", "open-world", "souls")
    private val REALISTIC_TAGS = setOf("sci-fi", "open-world", "sim", "racing", "strategy")
    private val INDIE_TAGS     = setOf("indie", "retro", "puzzle", "roguelike")
    private val ACTION_TAGS    = setOf("action", "stealth", "souls", "fps", "horror")

    // ----- image generation ------------------------------------------------

    /**
     * Builds a deterministic Pollinations.ai image URL from a free-form prompt.
     * Same (prompt, w, h, seed) → same image, so Coil's disk cache stays warm
     * across launches and re-renders.
     *
     * Quality knobs:
     *   - `model=flux` is the highest-fidelity free tier (vs. `turbo`).
     *   - `enhance=true` runs the prompt through an LLM upgrade pass server-side
     *     before generation — visibly tighter compositions and lighting.
     *   - `nologo=true` strips the Pollinations watermark.
     *   - `nofeed=true` keeps the images out of the public feed (private gen).
     */
    private fun pollinations(prompt: String, w: Int, h: Int, seed: Int): String {
        val encoded = URLEncoder.encode(prompt, "UTF-8")
        return "https://image.pollinations.ai/prompt/$encoded" +
            "?width=$w&height=$h&seed=$seed" +
            "&model=flux&enhance=true&nologo=true&nofeed=true"
    }

    /** Stable, non-negative seed derived from a game id. */
    private fun seedOf(id: String): Int = (id.hashCode() and 0x7FFFFFFF) % 1_000_000

    /** Quality-boost suffix appended to every image prompt. */
    private const val QUALITY = "ultra detailed, sharp focus, AAA game key art, " +
        "concept art masterpiece, cinematic lighting, vivid color grading, " +
        "octane render quality, professional composition, trending on artstation, " +
        "no text, no logo, no watermark"

    private fun coverFor(id: String, prompt: String) =
        pollinations("$prompt, square cover art composition, hero subject centered, $QUALITY",
            1024, 1024, seedOf(id))

    private fun heroFor(id: String, prompt: String) =
        pollinations("$prompt, cinematic wide vertical hero key art, dynamic composition, " +
            "dramatic atmosphere, $QUALITY",
            1280, 1600, seedOf(id) + 1)

    private fun shotFor(id: String, prompt: String, n: Int) =
        pollinations("$prompt, in-game screenshot variation #$n, immersive gameplay perspective, " +
            "richly detailed environment, $QUALITY",
            1280, 720, seedOf(id) + 10 + n)

    private fun screenshotsFor(id: String, prompt: String) = listOf(
        shotFor(id, prompt, 1),
        shotFor(id, prompt, 2),
        shotFor(id, prompt, 3),
        shotFor(id, prompt, 4),
        shotFor(id, prompt, 5),
    )

    private fun bannerFor(id: String, prompt: String) =
        pollinations("$prompt, wide cinematic 16:9 banner art, marketing splash, " +
            "vibrant chromatic lighting, $QUALITY",
            1600, 900, seedOf(id) + 100)

    private fun avatarFor(seed: String) =
        pollinations("stylized gamer profile portrait, neon cyberpunk lighting, " +
            "abstract avatar, glossy finish, $QUALITY",
            256, 256, (seed.hashCode() and 0x7FFFFFFF) % 1_000_000)

    // ----- seed data -------------------------------------------------------

    private fun seedCategories() = listOf(
        Category("popular",   "Popular picks"),
        Category("epic",      "Epic adventures"),
        Category("realistic", "Realistic sims"),
        Category("indie",     "Indie gems"),
        Category("action",    "Action"),
    )

    private fun seedBanners() = listOf(
        Banner(
            id = "b1", badge = "Hot Picks",
            tagline = "LIMITED-TIME DISCOUNTS AWAIT!",
            imageUrl = bannerFor("b1",
                "epic fantasy landscape, lone hero silhouette overlooking misty mountains " +
                    "at dawn, dramatic purple sky, soaring birds, painterly fantasy art"),
            linkedGameId = "g1",
        ),
        Banner(
            id = "b2", badge = "New Drop",
            tagline = "PIXEL HEROES UNLEASHED!",
            imageUrl = bannerFor("b2",
                "16-bit pixel art adventure scene, brave knight on grassy plateau, " +
                    "glowing coins and crystals, retro chiptune aesthetic, vibrant colors"),
            linkedGameId = "g6",
        ),
        Banner(
            id = "b3", badge = "Summer Sale",
            tagline = "EPIC SUMMER SALE NOW",
            imageUrl = bannerFor("b3",
                "neon-lit cyberpunk skyline at night, holographic billboards, flying cars, " +
                    "ultra-detailed sci-fi cityscape, cinematic blade runner aesthetic"),
            linkedGameId = "g5",
        ),
        Banner(
            id = "b4", badge = "Subscriber Perk",
            tagline = "PLAYVERSE+ EXCLUSIVES",
            imageUrl = bannerFor("b4",
                "stylized space opera scene, gleaming starship cruising past ringed planet, " +
                    "nebula in purple and cyan, cinematic sci-fi key art"),
            linkedGameId = "g4",
        ),
    )

    /** Pre-owned so Home's "Continue playing" rail and Library tabs show content immediately. */
    private fun seedOwned() = setOf("g2", "g6", "g17", "g14", "g21")

    /** Pre-favorited so Library's Wishlist tab has content out of the box. */
    private fun seedWishlist() = setOf("g4", "g7", "g10", "g22", "g24")

    /** Seeds the Home "Recently viewed" rail without requiring the user to navigate. */
    private fun seedRecentlyViewed() = listOf("g4", "g7", "g15", "g10", "g3")

    private fun seedProfile() = UserProfile(
        displayName = "Alex Riven",
        handle      = "@alex.riven",
        avatarUrl   = avatarFor("alex.riven"),
        level       = 42,
        xp          = 8_412,
        xpToNext    = 10_000,
        achievements = 137,
        hoursPlayed  = 1_204,
    )

    private fun seedSubscription() = Subscription(
        tier = "PlayVerse+ Premium",
        isActive = true,
        renewalDateLabel = "Renews 12 June 2026",
        priceLabel = "$11.99 / month",
        perksCount = 8,
    )

    /**
     * Pre-seeded purchase history so the dashboard renders a recent-orders
     * section before the user makes their first in-session purchase.
     */
    private fun seedOrders(): List<Order> {
        val now = System.currentTimeMillis()
        val day = 24L * 60 * 60 * 1000
        return listOf(
            Order(
                id = "PV-90142",
                lines = listOf(
                    OrderLine("g2", "Eternal Blade", lookupCoverFromSeeds("g2"), 10.33),
                ),
                total = 10.33,
                paymentMethod = PaymentMethod.Card,
                placedAtMs = now - (3 * day),
                status = OrderStatus.Completed,
            ),
            Order(
                id = "PV-88210",
                lines = listOf(
                    OrderLine("g6", "Pixel Quest Hero", lookupCoverFromSeeds("g6"),  9.99),
                    OrderLine("g3", "Mystic Valley",    lookupCoverFromSeeds("g3"), 24.99),
                ),
                total = 34.98,
                paymentMethod = PaymentMethod.PayPal,
                placedAtMs = now - (18 * day),
                status = OrderStatus.Completed,
            ),
            Order(
                id = "PV-85011",
                lines = listOf(
                    OrderLine("g17", "Lullaby of Lights", lookupCoverFromSeeds("g17"), 14.99),
                    OrderLine("g14", "Concrete Heart",    lookupCoverFromSeeds("g14"), 29.99),
                    OrderLine("g21", "Moonlit Harvest",   lookupCoverFromSeeds("g21"), 22.99),
                ),
                total = 67.97,
                paymentMethod = PaymentMethod.StoreCredit,
                placedAtMs = now - (42 * day),
                status = OrderStatus.Completed,
            ),
            Order(
                id = "PV-81344",
                lines = listOf(
                    OrderLine("g12", "Drift Republic", lookupCoverFromSeeds("g12"), 44.99),
                ),
                total = 44.99,
                paymentMethod = PaymentMethod.Card,
                placedAtMs = now - (61 * day),
                status = OrderStatus.Refunded,
            ),
        )
    }

    /**
     * Resolves a cover URL for an order line *without* depending on
     * `_games.value` (which isn't initialized yet when `seedOrders` runs in
     * the property initializer chain). We mirror the cover-prompt lookup table
     * directly so receipts stay stable.
     */
    private fun lookupCoverFromSeeds(id: String): String =
        coverFor(id, GAME_PROMPTS.getValue(id))

    private fun seedGames(): List<Game> = listOf(
        Game(
            id = "g1",
            title = "Dragon Quest Legend",
            subtitle = "Epic Fantasy RPG",
            price = 19.99,
            coverUrl = coverFor("g1", GAME_PROMPTS.getValue("g1")),
            heroUrl  = heroFor("g1", GAME_PROMPTS.getValue("g1")),
            rating = GameRating.TEEN,
            ratingDescriptor = "Fantasy Violence",
            description = "Journey across a fractured kingdom of dragons, sorcerers, and " +
                "forgotten gods. Build your party of six, master nine schools of elemental " +
                "combat, and carve out the legend the realm needs.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("rpg", "fantasy", "epic", "try-demo"),
            screenshots = screenshotsFor("g1", GAME_PROMPTS.getValue("g1")),
        ),
        Game(
            id = "g2",
            title = "Eternal Blade",
            subtitle = "Soulslike Fantasy",
            price = 10.33,
            coverUrl = coverFor("g2", GAME_PROMPTS.getValue("g2")),
            heroUrl  = heroFor("g2", GAME_PROMPTS.getValue("g2")),
            rating = GameRating.TEEN,
            ratingDescriptor = "Mild Violence",
            description = "Wield a blade that remembers every life it has cut down. A " +
                "soulslike blend of methodical combat and a story-rich, hand-painted world " +
                "stitched together from forty hours of bespoke encounters.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("rpg", "souls", "fantasy"),
            screenshots = screenshotsFor("g2", GAME_PROMPTS.getValue("g2")),
        ),
        Game(
            id = "g3",
            title = "Mystic Valley",
            subtitle = "Adventure Quest",
            price = 24.99,
            coverUrl = coverFor("g3", GAME_PROMPTS.getValue("g3")),
            heroUrl  = heroFor("g3", GAME_PROMPTS.getValue("g3")),
            rating = GameRating.EVERYONE_10,
            ratingDescriptor = "Cartoon Mischief",
            description = "Stake out a homestead, befriend the valley's eccentrics, and " +
                "uncover the cliffside ruins everyone keeps pretending aren't there.",
            expiresAt = null,
            tags = listOf("adventure", "cozy", "sim", "try-demo"),
            screenshots = screenshotsFor("g3", GAME_PROMPTS.getValue("g3")),
        ),
        Game(
            id = "g4",
            title = "Galactic Odyssey: Infinite Horizon",
            subtitle = "Open-Universe Sci-Fi",
            price = 49.99,
            coverUrl = coverFor("g4", GAME_PROMPTS.getValue("g4")),
            heroUrl  = heroFor("g4", GAME_PROMPTS.getValue("g4")),
            rating = GameRating.TEEN,
            ratingDescriptor = "Mild Violence",
            description = "Embark on an epic journey through the stars. Customize your " +
                "fleet, forge alliances, and discover uncharted worlds in this open-universe " +
                "adventure across a thousand procedural systems.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("sci-fi", "open-world", "epic"),
            screenshots = screenshotsFor("g4", GAME_PROMPTS.getValue("g4")),
        ),
        Game(
            id = "g5",
            title = "Cyber Ninja Reboot",
            subtitle = "Cyberpunk Action",
            price = 0.0,
            coverUrl = coverFor("g5", GAME_PROMPTS.getValue("g5")),
            heroUrl  = heroFor("g5", GAME_PROMPTS.getValue("g5")),
            rating = GameRating.MATURE,
            ratingDescriptor = "Intense Violence",
            description = "A free-trial neon thriller. Slip through Neo-Kyoto's rooftops, " +
                "carve down megacorp goons with a singing katana, and unravel the " +
                "conspiracy that wiped your name from the network.",
            expiresAt = null,
            tags = listOf("action", "stealth", "free-trial"),
            screenshots = screenshotsFor("g5", GAME_PROMPTS.getValue("g5")),
        ),
        Game(
            id = "g6",
            title = "Pixel Quest Hero",
            subtitle = "Retro Platformer",
            price = 9.99,
            coverUrl = coverFor("g6", GAME_PROMPTS.getValue("g6")),
            heroUrl  = heroFor("g6", GAME_PROMPTS.getValue("g6")),
            rating = GameRating.EVERYONE,
            ratingDescriptor = "Comic Mischief",
            description = "A bite-sized homage to 16-bit platformers, with chiptune boss " +
                "fights and 60 hand-tuned levels of pixel-perfect challenge.",
            expiresAt = null,
            tags = listOf("indie", "retro", "free-trial", "try-demo"),
            screenshots = screenshotsFor("g6", GAME_PROMPTS.getValue("g6")),
        ),
        Game(
            id = "g7",
            title = "Crimson Dusk",
            subtitle = "Atmospheric Adventure",
            price = 59.99,
            coverUrl = coverFor("g7", GAME_PROMPTS.getValue("g7")),
            heroUrl  = heroFor("g7", GAME_PROMPTS.getValue("g7")),
            rating = GameRating.MATURE,
            ratingDescriptor = "Blood, Strong Language",
            description = "A vampiric travelogue across the dying kingdom of Volkmar. " +
                "Pre-order to unlock the Bloodmoon weapon set and a sixty-page digital art book.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("adventure", "horror", "pre-order"),
            screenshots = screenshotsFor("g7", GAME_PROMPTS.getValue("g7")),
        ),
        Game(
            id = "g8",
            title = "Heartland Tales",
            subtitle = "Storybook Cozy Sim",
            price = 32.99,
            coverUrl = coverFor("g8", GAME_PROMPTS.getValue("g8")),
            heroUrl  = heroFor("g8", GAME_PROMPTS.getValue("g8")),
            rating = GameRating.EVERYONE,
            ratingDescriptor = "Mild Cartoon Violence",
            description = "A storybook life sim. Bake, befriend, garden, and gently solve " +
                "the mystery of what's been singing under the willow tree at midnight.",
            expiresAt = null,
            tags = listOf("cozy", "sim", "pre-order"),
            screenshots = screenshotsFor("g8", GAME_PROMPTS.getValue("g8")),
        ),
        Game(
            id = "g9",
            title = "Shadow Throne",
            subtitle = "Dark Fantasy RPG",
            price = 39.99,
            coverUrl = coverFor("g9", GAME_PROMPTS.getValue("g9")),
            heroUrl  = heroFor("g9", GAME_PROMPTS.getValue("g9")),
            rating = GameRating.MATURE,
            ratingDescriptor = "Violence, Blood",
            description = "Seize a cursed crown in a kingdom of obsidian and ash. Branching " +
                "loyalty arcs let three rival factions rewrite the throne room — and your " +
                "ending — every playthrough.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("rpg", "fantasy", "epic", "souls"),
            screenshots = screenshotsFor("g9", GAME_PROMPTS.getValue("g9")),
        ),
        Game(
            id = "g10",
            title = "Aria of Embers",
            subtitle = "Anime JRPG",
            price = 44.99,
            coverUrl = coverFor("g10", GAME_PROMPTS.getValue("g10")),
            heroUrl  = heroFor("g10", GAME_PROMPTS.getValue("g10")),
            rating = GameRating.TEEN,
            ratingDescriptor = "Fantasy Violence",
            description = "A turn-based anime JRPG with hand-painted cinematics. Recruit a " +
                "band of sword-singers and chase the sunrise across a continent learning " +
                "to sing again.",
            expiresAt = null,
            tags = listOf("rpg", "fantasy", "epic", "try-demo"),
            screenshots = screenshotsFor("g10", GAME_PROMPTS.getValue("g10")),
        ),
        Game(
            id = "g11",
            title = "Wyrmstone",
            subtitle = "Open-World Viking Saga",
            price = 54.99,
            coverUrl = coverFor("g11", GAME_PROMPTS.getValue("g11")),
            heroUrl  = heroFor("g11", GAME_PROMPTS.getValue("g11")),
            rating = GameRating.MATURE,
            ratingDescriptor = "Strong Violence",
            description = "Raid the dragon-haunted fjords, build a longhouse worth a saga, " +
                "and decide whether the wyrms must die — or learn to sing back.",
            expiresAt = null,
            tags = listOf("rpg", "fantasy", "open-world", "epic"),
            screenshots = screenshotsFor("g11", GAME_PROMPTS.getValue("g11")),
        ),
        Game(
            id = "g12",
            title = "Drift Republic",
            subtitle = "Street Racing Sim",
            price = 44.99,
            coverUrl = coverFor("g12", GAME_PROMPTS.getValue("g12")),
            heroUrl  = heroFor("g12", GAME_PROMPTS.getValue("g12")),
            rating = GameRating.EVERYONE,
            ratingDescriptor = "Mild Suggestive Themes",
            description = "Build the crew, tune the car, own the corner. Forty hand-laid " +
                "kilometres of neon downtown and an online drift league that runs every " +
                "Saturday night.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("racing", "sim"),
            screenshots = screenshotsFor("g12", GAME_PROMPTS.getValue("g12")),
        ),
        Game(
            id = "g13",
            title = "Verdant Skies",
            subtitle = "Vintage Aviation Sim",
            price = 34.99,
            coverUrl = coverFor("g13", GAME_PROMPTS.getValue("g13")),
            heroUrl  = heroFor("g13", GAME_PROMPTS.getValue("g13")),
            rating = GameRating.EVERYONE,
            ratingDescriptor = "No Descriptors",
            description = "Pilot a fleet of meticulously simulated propeller aircraft across " +
                "the emerald island chain of Verdania. Realistic weather, full ATC, gorgeous " +
                "skies.",
            expiresAt = null,
            tags = listOf("sim"),
            screenshots = screenshotsFor("g13", GAME_PROMPTS.getValue("g13")),
        ),
        Game(
            id = "g14",
            title = "Concrete Heart",
            subtitle = "Modern City Builder",
            price = 29.99,
            coverUrl = coverFor("g14", GAME_PROMPTS.getValue("g14")),
            heroUrl  = heroFor("g14", GAME_PROMPTS.getValue("g14")),
            rating = GameRating.EVERYONE_10,
            ratingDescriptor = "Mild Suggestive Themes",
            description = "Found a megacity from a single intersection. Layered zoning, " +
                "honest traffic models, and a citizen sentiment system that punishes the " +
                "lazy planner.",
            expiresAt = null,
            tags = listOf("sim", "strategy"),
            screenshots = screenshotsFor("g14", GAME_PROMPTS.getValue("g14")),
        ),
        Game(
            id = "g15",
            title = "Hollow Strike",
            subtitle = "Tactical Sci-Fi FPS",
            price = 39.99,
            coverUrl = coverFor("g15", GAME_PROMPTS.getValue("g15")),
            heroUrl  = heroFor("g15", GAME_PROMPTS.getValue("g15")),
            rating = GameRating.MATURE,
            ratingDescriptor = "Intense Violence",
            description = "A six-mission military sci-fi campaign. Drop in solo or with " +
                "three squadmates, sweep hollowed-out colony ships, and pray the AI didn't " +
                "memorize your loadout.",
            expiresAt = null,
            tags = listOf("action", "fps", "sci-fi", "free-trial"),
            screenshots = screenshotsFor("g15", GAME_PROMPTS.getValue("g15")),
        ),
        Game(
            id = "g16",
            title = "Velocity Rift",
            subtitle = "Hack-and-Slash Arena",
            price = 29.99,
            coverUrl = coverFor("g16", GAME_PROMPTS.getValue("g16")),
            heroUrl  = heroFor("g16", GAME_PROMPTS.getValue("g16")),
            rating = GameRating.TEEN,
            ratingDescriptor = "Stylized Violence",
            description = "Carve through holographic gladiators on a shifting digital arena. " +
                "Twelve weapon archetypes, a meta-progression that respects your run, and a " +
                "drum-and-bass score that does not stop.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("action", "free-trial"),
            screenshots = screenshotsFor("g16", GAME_PROMPTS.getValue("g16")),
        ),
        Game(
            id = "g17",
            title = "Lullaby of Lights",
            subtitle = "Papercraft Puzzle",
            price = 14.99,
            coverUrl = coverFor("g17", GAME_PROMPTS.getValue("g17")),
            heroUrl  = heroFor("g17", GAME_PROMPTS.getValue("g17")),
            rating = GameRating.EVERYONE,
            ratingDescriptor = "No Descriptors",
            description = "Fold and unfold a world made of paper to coax fireflies home. " +
                "Forty meditative puzzles set to a lullaby soundtrack.",
            expiresAt = null,
            tags = listOf("indie", "puzzle"),
            screenshots = screenshotsFor("g17", GAME_PROMPTS.getValue("g17")),
        ),
        Game(
            id = "g18",
            title = "8-Bit Bones",
            subtitle = "Retro Roguelike",
            price = 12.99,
            coverUrl = coverFor("g18", GAME_PROMPTS.getValue("g18")),
            heroUrl  = heroFor("g18", GAME_PROMPTS.getValue("g18")),
            rating = GameRating.EVERYONE_10,
            ratingDescriptor = "Cartoon Violence",
            description = "Crawl one-screen dungeons as an apologetic skeleton, dunk on " +
                "necromancers, lose, do it again. Synth chiptune that respects your seizures.",
            expiresAt = null,
            tags = listOf("indie", "retro", "roguelike"),
            screenshots = screenshotsFor("g18", GAME_PROMPTS.getValue("g18")),
        ),
        Game(
            id = "g19",
            title = "Glitchwood",
            subtitle = "Surreal Indie Adventure",
            price = 19.99,
            coverUrl = coverFor("g19", GAME_PROMPTS.getValue("g19")),
            heroUrl  = heroFor("g19", GAME_PROMPTS.getValue("g19")),
            rating = GameRating.TEEN,
            ratingDescriptor = "Suggestive Themes",
            description = "Walk a low-poly forest that keeps glitching out of step with " +
                "your memory. A short, sharp, melancholic indie about what we forget on " +
                "purpose.",
            expiresAt = null,
            tags = listOf("indie", "adventure", "try-demo"),
            screenshots = screenshotsFor("g19", GAME_PROMPTS.getValue("g19")),
        ),
        Game(
            id = "g20",
            title = "Tinywild Cafe",
            subtitle = "Cozy Cafe Manager",
            price = 17.99,
            coverUrl = coverFor("g20", GAME_PROMPTS.getValue("g20")),
            heroUrl  = heroFor("g20", GAME_PROMPTS.getValue("g20")),
            rating = GameRating.EVERYONE,
            ratingDescriptor = "No Descriptors",
            description = "Open a cafe for woodland creatures. Hand-bake a hundred recipes, " +
                "decorate twelve rooms, and let a very polite fox tell you it's closing time.",
            expiresAt = null,
            tags = listOf("cozy", "sim", "indie", "try-demo"),
            screenshots = screenshotsFor("g20", GAME_PROMPTS.getValue("g20")),
        ),
        Game(
            id = "g21",
            title = "Moonlit Harvest",
            subtitle = "Farming Sim",
            price = 22.99,
            coverUrl = coverFor("g21", GAME_PROMPTS.getValue("g21")),
            heroUrl  = heroFor("g21", GAME_PROMPTS.getValue("g21")),
            rating = GameRating.EVERYONE,
            ratingDescriptor = "Mild Fantasy Violence",
            description = "Tend an enchanted farm beneath a watchful moon. Twelve seasons, " +
                "forty heritage crops, and a pet owl who occasionally tells you the truth.",
            expiresAt = null,
            tags = listOf("cozy", "sim", "indie"),
            screenshots = screenshotsFor("g21", GAME_PROMPTS.getValue("g21")),
        ),
        Game(
            id = "g22",
            title = "Racing Reign",
            subtitle = "Premium Racing",
            price = 44.99,
            coverUrl = coverFor("g22", GAME_PROMPTS.getValue("g22")),
            heroUrl  = heroFor("g22", GAME_PROMPTS.getValue("g22")),
            rating = GameRating.EVERYONE,
            ratingDescriptor = "Mild Lyrics",
            description = "A flagship racing sim spanning six continents. Pre-order to " +
                "unlock the Apex Heritage car pack and the Founder paint kit.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("racing", "sim", "pre-order"),
            screenshots = screenshotsFor("g22", GAME_PROMPTS.getValue("g22")),
        ),
        Game(
            id = "g23",
            title = "Starforge Tactics",
            subtitle = "4X Space Strategy",
            price = 39.99,
            coverUrl = coverFor("g23", GAME_PROMPTS.getValue("g23")),
            heroUrl  = heroFor("g23", GAME_PROMPTS.getValue("g23")),
            rating = GameRating.TEEN,
            ratingDescriptor = "Mild Violence",
            description = "Lead a young federation across a procedural galaxy. Real-time " +
                "battles, turn-based diplomacy, and twelve playable species — pre-order " +
                "for the Founder fleet cosmetics.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("strategy", "sci-fi", "pre-order"),
            screenshots = screenshotsFor("g23", GAME_PROMPTS.getValue("g23")),
        ),
        Game(
            id = "g24",
            title = "Phantom Veil",
            subtitle = "Atmospheric Horror",
            price = 29.99,
            coverUrl = coverFor("g24", GAME_PROMPTS.getValue("g24")),
            heroUrl  = heroFor("g24", GAME_PROMPTS.getValue("g24")),
            rating = GameRating.MATURE,
            ratingDescriptor = "Intense Horror, Blood",
            description = "A two-handed survival horror across a drowning mansion. Pre-order " +
                "for the Witness lantern and the deluxe orchestral score.",
            expiresAt = OFFER_EXPIRY,
            tags = listOf("horror", "action", "pre-order"),
            screenshots = screenshotsFor("g24", GAME_PROMPTS.getValue("g24")),
        ),
    )

    // A small canned review set per game, deliberately uneven so the
    // distribution histogram has visible variance.
    private fun seedReviews(): Map<String, List<Review>> {
        fun reviews(gameId: String, set: List<ReviewSeed>): Pair<String, List<Review>> =
            gameId to set.mapIndexed { i, s ->
                Review(
                    id            = "$gameId-r$i",
                    author        = s.author,
                    avatarUrl     = avatarFor("$gameId-$i"),
                    rating        = s.rating,
                    title         = s.title,
                    body          = s.body,
                    helpfulVotes  = s.helpful,
                    postedDaysAgo = s.daysAgo,
                )
            }
        return mapOf(
            reviews("g1",  DEFAULT_REVIEWS_RPG),
            reviews("g2",  DEFAULT_REVIEWS_SOULS),
            reviews("g3",  DEFAULT_REVIEWS_COZY),
            reviews("g4",  DEFAULT_REVIEWS_SPACE),
            reviews("g5",  DEFAULT_REVIEWS_ACTION),
            reviews("g6",  DEFAULT_REVIEWS_RETRO),
            reviews("g7",  DEFAULT_REVIEWS_VAMPIRE),
            reviews("g8",  DEFAULT_REVIEWS_COZY),
            reviews("g9",  DEFAULT_REVIEWS_SOULS),
            reviews("g10", DEFAULT_REVIEWS_RPG),
            reviews("g11", DEFAULT_REVIEWS_SPACE),
            reviews("g12", DEFAULT_REVIEWS_RACING),
            reviews("g13", DEFAULT_REVIEWS_SIM),
            reviews("g14", DEFAULT_REVIEWS_SIM),
            reviews("g15", DEFAULT_REVIEWS_ACTION),
            reviews("g16", DEFAULT_REVIEWS_ACTION),
            reviews("g17", DEFAULT_REVIEWS_COZY),
            reviews("g18", DEFAULT_REVIEWS_RETRO),
            reviews("g19", DEFAULT_REVIEWS_RETRO),
            reviews("g20", DEFAULT_REVIEWS_COZY),
            reviews("g21", DEFAULT_REVIEWS_COZY),
            reviews("g22", DEFAULT_REVIEWS_RACING),
            reviews("g23", DEFAULT_REVIEWS_SPACE),
            reviews("g24", DEFAULT_REVIEWS_VAMPIRE),
        )
    }

    private data class ReviewSeed(
        val author: String, val rating: Int, val title: String,
        val body: String, val helpful: Int, val daysAgo: Int,
    )

    private val DEFAULT_REVIEWS_RPG = listOf(
        ReviewSeed("Mira", 5, "A modern fantasy classic",
            "The combat is electric and the lore weaves through every dungeon. I've already started a second playthrough.",
            helpful = 312, daysAgo = 4),
        ReviewSeed("Jin", 4, "Spectacular, with caveats",
            "Open world is gorgeous; quest markers can feel busy in the mid-game. Still one of my favorites this year.",
            helpful = 198, daysAgo = 11),
        ReviewSeed("Reza", 5, "Soundtrack alone is worth it",
            "Sixty hours in and the music still moves me. Combat encounters scale beautifully.",
            helpful = 142, daysAgo = 22),
        ReviewSeed("Ash", 3, "Great fights, repetitive dungeons",
            "Boss design is top tier. Filler dungeons get samey after the second act.",
            helpful = 88, daysAgo = 33),
    )
    private val DEFAULT_REVIEWS_SOULS = listOf(
        ReviewSeed("Kai", 5, "Methodical and merciless",
            "Every blade trade matters. The world art is painted by hand and you can tell.",
            helpful = 421, daysAgo = 6),
        ReviewSeed("Lia", 4, "Demanding but fair",
            "Patient combat rewards study. Some bosses gate progression too hard.",
            helpful = 180, daysAgo = 18),
        ReviewSeed("Nox", 2, "Brutal difficulty curve",
            "Lovely art, but the third boss broke me. I'm here for the story, not the wall.",
            helpful = 62, daysAgo = 29),
    )
    private val DEFAULT_REVIEWS_COZY = listOf(
        ReviewSeed("Sora", 5, "Comfort game of the year",
            "I made a cup of tea, sat down for 15 minutes, and somehow lost three hours. Magical.",
            helpful = 256, daysAgo = 2),
        ReviewSeed("Vee", 5, "Charming top to bottom",
            "Every NPC feels written by someone who actually cared. Lovely soundtrack.",
            helpful = 188, daysAgo = 14),
        ReviewSeed("Mo", 4, "Slow start, big heart",
            "Takes a while to open up. By autumn I was hooked.",
            helpful = 97, daysAgo = 25),
    )
    private val DEFAULT_REVIEWS_SPACE = listOf(
        ReviewSeed("Eve", 5, "Procedural done right",
            "The systems generation finally feels handcrafted. Found a binary star with a ringed gas giant on hour 12.",
            helpful = 504, daysAgo = 3),
        ReviewSeed("Tomi", 4, "Massive, sometimes empty",
            "When it shines it shines. Mid-game travel needs work.",
            helpful = 233, daysAgo = 9),
        ReviewSeed("Jade", 5, "Best space sim in a decade",
            "Ship building alone has consumed weekends. The faction stories are surprisingly sharp.",
            helpful = 311, daysAgo = 17),
        ReviewSeed("Riku", 3, "Beautiful but buggy",
            "Crashed twice on a Series S in deep space. Hope the patch fixes the save corruption.",
            helpful = 76, daysAgo = 4),
    )
    private val DEFAULT_REVIEWS_ACTION = listOf(
        ReviewSeed("Ren", 5, "Neon perfection",
            "Movement is so good I want to mod it into every other game I own.",
            helpful = 289, daysAgo = 7),
        ReviewSeed("Ada", 4, "Stylish, occasionally chaotic",
            "Crowd combat can get visually noisy. Stealth approach is unbeatable.",
            helpful = 134, daysAgo = 19),
        ReviewSeed("Quinn", 5, "Live-service done right",
            "Six weeks in and the seasonal drops still feel hand-tuned. Great gunplay.",
            helpful = 211, daysAgo = 8),
    )
    private val DEFAULT_REVIEWS_RETRO = listOf(
        ReviewSeed("Pix", 5, "Genuine 16-bit love letter",
            "Tight platforming, chiptune that respects the era. 60 levels of joy.",
            helpful = 220, daysAgo = 5),
        ReviewSeed("Ben", 4, "Charming, occasionally cruel",
            "Some levels lean hard into difficulty. I respect it.",
            helpful = 91, daysAgo = 21),
    )
    private val DEFAULT_REVIEWS_VAMPIRE = listOf(
        ReviewSeed("Lex", 5, "Goth in the best way",
            "It's a travelogue, it's a tragedy, it's gorgeous. Pre-ordering was worth it for the art book.",
            helpful = 167, daysAgo = 6),
        ReviewSeed("Mae", 4, "Atmosphere over action",
            "If you want fast combat, look elsewhere. If you want vibes, this is unmissable.",
            helpful = 102, daysAgo = 16),
    )
    private val DEFAULT_REVIEWS_RACING = listOf(
        ReviewSeed("Cam", 5, "Handling model is the star",
            "Every car feels distinct under my wheel. The drift league is a great social hook.",
            helpful = 198, daysAgo = 5),
        ReviewSeed("Sky", 4, "Online has hiccups",
            "Single player and time trials are top tier. Matchmaking can be cranky on launch nights.",
            helpful = 121, daysAgo = 13),
        ReviewSeed("Dru", 3, "Wants a wheel to shine",
            "On a controller it's fine. On a wheel it's transcendent — and that gates it for me.",
            helpful = 60, daysAgo = 27),
    )
    private val DEFAULT_REVIEWS_SIM = listOf(
        ReviewSeed("Ivo", 5, "The sim I waited a decade for",
            "Honest weather, honest cockpits, honest ATC. Lost a Sunday to a single VFR hop.",
            helpful = 254, daysAgo = 4),
        ReviewSeed("Hana", 4, "Steep on-ramp, huge payoff",
            "First two hours are a tutorial slog. Then it clicks and you can't put it down.",
            helpful = 144, daysAgo = 12),
        ReviewSeed("Otto", 3, "Hardware-hungry",
            "On a mid-spec laptop the framerate dips in dense cities. Pretty though.",
            helpful = 70, daysAgo = 20),
    )
}
