package `in`.abhyascore.core.common

import kotlinx.serialization.Serializable

@Serializable
data class LocalizedStrings(
    val language: LanguageCode,
    val appTitle: String = "AbhyasCore",
    val navHome: String,
    val navLearn: String,
    val navPractice: String,
    val navRevise: String,
    val navProfile: String,
    val offlineReady: String,
    val draftBanner: String,
    val homeGreeting: String,
    val todayTargetLabel: String,
    val continueLearning: String,
    val todayPlanTitle: String,
    val dueRevisionLabel: String,
    val progressLabel: String,
    val recommendedNextLabel: String,
    val searchPlaceholder: String,
    val noContentTitle: String,
    val noContentBody: String,
    val fallbackNotice: String
)

object AppStrings {
    fun forLanguage(language: LanguageCode): LocalizedStrings = when (language) {
        LanguageCode.HI -> LocalizedStrings(
            language = LanguageCode.HI,
            navHome = "होम",
            navLearn = "सीखें",
            navPractice = "अभ्यास",
            navRevise = "दोहराएं",
            navProfile = "प्रोफ़ाइल",
            offlineReady = "ऑफ़लाइन तैयार",
            draftBanner = "ड्राफ़्ट सामग्री — अभी विशेषज्ञ समीक्षा बाकी है।",
            homeGreeting = "नमस्ते! आज की पढ़ाई शुरू करें",
            todayTargetLabel = "आज का अध्ययन लक्ष्य",
            continueLearning = "जहाँ छोड़ा था वहाँ से जारी रखें",
            todayPlanTitle = "आज की अध्ययन योजना",
            dueRevisionLabel = "आज दोहराने के लिए",
            progressLabel = "आपकी तैयारी की प्रगति",
            recommendedNextLabel = "आगे का सुझाव",
            searchPlaceholder = "विषय, प्रश्न या सूत्र खोजें...",
            noContentTitle = "इस परीक्षा की सामग्री अभी तैयार हो रही है",
            noContentBody = "अभी SSC CGL Tier-I का ड्राफ़्ट डेमो पैक उपलब्ध है। आप कभी भी परीक्षा बदल सकते हैं।",
            fallbackNotice = "कुछ पाठ अभी अंग्रेज़ी में दिखाया जा रहा है (हिन्दी अनुवाद समीक्षा में)।"
        )
        LanguageCode.HINGLISH -> LocalizedStrings(
            language = LanguageCode.HINGLISH,
            navHome = "Home",
            navLearn = "Padhein",
            navPractice = "Practice",
            navRevise = "Revise",
            navProfile = "Profile",
            offlineReady = "Offline",
            draftBanner = "Draft demo content — expert review pending.",
            homeGreeting = "Namaste! Aaj ki study shuru karein",
            todayTargetLabel = "Aaj ka study target",
            continueLearning = "Jahan chhoda tha wahin se continue karein",
            todayPlanTitle = "Aaj ka study plan",
            dueRevisionLabel = "Aaj revise karne layak",
            progressLabel = "Aapki preparation progress",
            recommendedNextLabel = "Next recommendation",
            searchPlaceholder = "Concept, question ya formula search karein...",
            noContentTitle = "Is exam ka content abhi ready ho raha hai",
            noContentBody = "Abhi SSC CGL Tier-I ka draft demo pack available hai. Aap upar se exam switch kar sakte hain.",
            fallbackNotice = "Kuch text abhi English mein hai (Hinglish translation review pending)."
        )
        else -> LocalizedStrings(
            language = language,
            navHome = "Home",
            navLearn = "Learn",
            navPractice = "Practice",
            navRevise = "Revision",
            navProfile = "Profile",
            offlineReady = "Offline",
            draftBanner = "Draft demo content — awaiting expert review.",
            homeGreeting = "Welcome back",
            todayTargetLabel = "Today's study target",
            continueLearning = "Continue learning",
            todayPlanTitle = "Today's study plan",
            dueRevisionLabel = "Due for revision",
            progressLabel = "Preparation progress",
            recommendedNextLabel = "Recommended next",
            searchPlaceholder = "Search concepts, questions, or formulas...",
            noContentTitle = "Content for this exam isn't ready yet",
            noContentBody = "The SSC CGL Tier-I draft demo pack is currently available. You can switch exams anytime.",
            fallbackNotice = "Full translation is pending review; English text is shown honestly."
        )
    }
}
