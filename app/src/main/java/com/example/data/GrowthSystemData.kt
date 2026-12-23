package com.example.data

data class RoadmapPhase(
    val dayRange: String,
    val title: String,
    val goal: String,
    val actions: List<String>,
)

data class NichePlaybook(
    val niche: String,
    val contentPillars: String,
    val hookStyle: String,
    val trustFactor: String,
)

data class MistakeFix(
    val mistake: String,
    val fix: String,
)

data class GrowthWorksheetRow(
    val phase: String,
    val mainGoal: String = "",
    val contentPillars: String = "",
    val reviewDate: String = "",
)

/**
 * Distilled from the attached guide: "0 Se 100K Tak — 90 Din Ka System"
 */
object GrowthSystemData {
    val coreNote = "90 din mein 0 se 100K sirf luck se nahi hota — consistency, narrow niche, strong hook aur comments engagement odds ko best banata hai."

    val fiveCommonTraits: List<String> = listOf(
        "Ek Specific, Narrow Niche (jitna narrow, utna fast algorithm samajhta hai)",
        "Ek Repeatable Content Format (2–3 formats par consistently kaam karo)",
        "Pehle 3 Second Ka Strong Hook (universal retention rule)",
        "Daily Ya Near-Daily Posting (algorithm fast data collect karta hai)",
        "Comments Aur DMs Ka Active Engagement (early loyal audience banti hai)",
    )

    val phases: List<RoadmapPhase> = listOf(
        RoadmapPhase(
            dayRange = "DAY 0–30",
            title = "Foundation",
            goal = "Views nahi, clarity — apni niche, format aur hook style test karo.",
            actions = listOf(
                "Apni narrow niche finalize karo (1 sentence mein clear)",
                "3 content pillars decide karo (tips, myths, story/comedy)",
                "Daily post karo — chahe views kam ho, data collect ho raha hai",
                "Har video ka hook alag test karo, jo best chale note karo",
            ),
        ),
        RoadmapPhase(
            dayRange = "DAY 31–60",
            title = "Growth",
            goal = "Jo kaam kar raha hai uspar double down karo.",
            actions = listOf(
                "Top 3 chalne wali videos ka format repeat karo (naye topics par)",
                "Comments mein active raho — har genuine comment ka reply do",
                "2–3 similar-size creators ke saath collab try karo",
                "Posting consistency maintain karo — drop mat karo",
            ),
        ),
        RoadmapPhase(
            dayRange = "DAY 61–90",
            title = "Compounding",
            goal = "Loyal base ko deeper engage karo aur scale karo.",
            actions = listOf(
                "Ek 'signature' content series shuru karo jiska audience wait kare",
                "Community post / poll / Q&A se audience participate karao",
                "Best-performing content upgrade karke dobara try karo",
                "Data se apna Day 91–180 plan banao",
            ),
        ),
    )

    val nichePlaybooks: List<NichePlaybook> = listOf(
        NichePlaybook(
            niche = "Finance",
            contentPillars = "Money myths, simple explainers, 'yeh galti mat karo' warnings",
            hookStyle = "Loss-aversion ('yeh galti aapko paisa dubo degi')",
            trustFactor = "Sources aur disclaimers clearly do",
        ),
        NichePlaybook(
            niche = "Real Estate",
            contentPillars = "Property tours, buying-process explainers, price/legal myths",
            hookStyle = "Visual reveal ('yeh flat sirf itne mein') + specific numbers",
            trustFactor = "Apna city/area clearly mention karo",
        ),
        NichePlaybook(
            niche = "Vlogs",
            contentPillars = "Day-in-life, behind-the-scenes, relatable struggles",
            hookStyle = "Emotional/relatable opening line, personality-driven",
            trustFactor = "Consistency of personality — audience aapko 'jaante' hain",
        ),
        NichePlaybook(
            niche = "Travel",
            contentPillars = "Hidden spots, budget breakdowns, planning tips",
            hookStyle = "'Log jaana bhool jaate hain' hidden-gem angle",
            trustFactor = "Cinematography & visual quality differentiator hai",
        ),
        NichePlaybook(
            niche = "Gym / Fitness",
            contentPillars = "Form correction, myths, transformation progress",
            hookStyle = "Result-first (pehle transformation dikhao, phir process)",
            trustFactor = "Apni khud ki visible progress consistency dikhao",
        ),
        NichePlaybook(
            niche = "Cooking",
            contentPillars = "Quick recipes, hacks, ingredient swaps",
            hookStyle = "Visual/sensory ('yeh dekh kar bhookh lag jaayegi') + time claim",
            trustFactor = "Video quality aur sound (sizzle, chop) design ka hissa hai",
        ),
        NichePlaybook(
            niche = "Tech",
            contentPillars = "Reviews, comparisons, 'yeh setting on karo' tips",
            hookStyle = "Specific stat/number ('99% log yeh nahi jaante')",
            trustFactor = "Accuracy — galat info tech audience jaldi pakad leti hai",
        ),
    )

    val mistakesAndFixes: List<MistakeFix> = listOf(
        MistakeFix(
            mistake = "Har hafte niche badalna",
            fix = "Kam se kam 60 din ek niche ko commit karo judge karne se pehle",
        ),
        MistakeFix(
            mistake = "Inconsistent posting",
            fix = "Pehle 30 din daily posting non-negotiable rakho",
        ),
        MistakeFix(
            mistake = "Sirf views dekhna, comments ignore karna",
            fix = "Comments/saves early growth ke sabse strong signals hain",
        ),
        MistakeFix(
            mistake = "Trends bina niche angle ke copy karna",
            fix = "Trend ko apni niche ke angle se jodo, generic mat banao",
        ),
        MistakeFix(
            mistake = "Ek video flop hone par ruk jaana",
            fix = "Pehle 30 din flops normal hain — pattern 10–15 videos ke baad dikhta hai",
        ),
    )

    val weeklyChecklist: List<Pair<String, String>> = listOf(
        "wk_days_posted" to "Is hafte kitne din post kiya — target se kam ho to wajah samjho",
        "wk_best_video" to "Kaunsa video best perform kiya, aur kyun",
        "wk_watch_time" to "Average watch time / completion rate trend kaisa hai",
        "wk_follower_src" to "Naye followers ka source kya tha (explore, hashtag, collab)",
        "wk_comments" to "Comments mein log kya keh rahe hain — repeat questions agla topic",
    )
}
