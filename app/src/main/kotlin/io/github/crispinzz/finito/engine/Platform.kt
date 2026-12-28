package io.github.crispinzz.finito.engine

/** The networks Finito understands. [verified] is true only when the rules were checked on the real app. */
enum class Platform(
    val key: String,
    val label: String,
    val videos: String,
    val packages: Set<String>,
    val verified: Boolean,
    /** Prefix of the app's view ids, when it is not simply its package name. */
    val idPrefix: String? = null,
) {
    Instagram("instagram", "Instagram", "Reels", setOf("com.instagram.android"), true),
    YouTube("youtube", "YouTube", "Shorts", setOf("com.google.android.youtube"), true),
    TikTok("tiktok", "TikTok", "Para você", setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"), true),
    Facebook("facebook", "Facebook", "Reels", setOf("com.facebook.katana"), false),
    X("x", "X", "Vídeos em sequência", setOf("com.twitter.android"), false),
    Snapchat("snapchat", "Snapchat", "Spotlight", setOf("com.snapchat.android"), false),
    Kwai("kwai", "Kwai", "Vídeos", setOf("com.kwai.video"), true, idPrefix = "com.kwai.video.basis");

    companion object {
        private val byPackage = entries.flatMap { p -> p.packages.map { it to p } }.toMap()

        fun ofPackage(name: CharSequence?): Platform? = byPackage[name?.toString()]
        fun ofKey(key: String): Platform? = entries.firstOrNull { it.key == key }
    }
}
