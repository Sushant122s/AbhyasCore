package `in`.abhyascore.core.common

import kotlinx.serialization.Serializable

@Serializable
data class LocalizedStrings(
    val language: LanguageCode,
    val appTitle: String = "AbhyasCore",
    val offlineReady: String,
    val draftBanner: String,
    val homeGreeting: String,
    val learnCycleSubtitle: String,
    val startLearning: String,
    val startPractice: String,
    val dueRevisions: String,
    val takeMockTest: String,
    val weakConcepts: String,
    val searchPlaceholder: String,
    val noContentTitle: String,
    val noContentBody: String,
    val fallbackNotice: String
)

object AppStrings {
    fun forLanguage(language: LanguageCode): LocalizedStrings = when (language) {
        LanguageCode.HI -> LocalizedStrings(
            language = LanguageCode.HI,
            offlineReady = "ऑफ़लाइन तैयार",
            draftBanner = "ड्राफ़्ट / डेमो सामग्री — विशेषज्ञ द्वारा सत्यापित नहीं",
            homeGreeting = "आज की पढ़ाई शुरू करें",
            learnCycleSubtitle = "सीखें → याद करें → अभ्यास → गलती जांच → दोहराएं → पुनः जांच → दक्षता",
            startLearning = "कॉन्सेप्ट सीखें",
            startPractice = "अभ्यास शुरू करें",
            dueRevisions = "बाकी रिवीजन",
            takeMockTest = "मॉक टेस्ट दें",
            weakConcepts = "कमज़ोर विषय",
            searchPlaceholder = "कॉन्सेप्ट, प्रश्न, फ़ॉर्मूला खोजें...",
            noContentTitle = "अभी कोई सामग्री उपलब्ध नहीं है",
            noContentBody = "इस परीक्षा का कॉन्सेप्ट पैक अभी जोड़ा नहीं गया है। केवल SSC CGL Tier-I का ड्राफ़्ट डेमो पैक उपलब्ध है।",
            fallbackNotice = "इस हिस्से का पूरा हिन्दी अनुवाद अभी समीक्षा में है; अंग्रेज़ी पाठ दिखाया जा रहा है।"
        )
        LanguageCode.HINGLISH -> LocalizedStrings(
            language = LanguageCode.HINGLISH,
            offlineReady = "Offline Ready",
            draftBanner = "DRAFT / DEMO CONTENT — Expert Review Pending",
            homeGreeting = "Aaj ki study start karein",
            learnCycleSubtitle = "Learn → Recall → Practise → Diagnose → Revise → Retest → Mastery",
            startLearning = "Concepts Padhein",
            startPractice = "Practice Shuru Karein",
            dueRevisions = "Pending Revision",
            takeMockTest = "Mock Test Dein",
            weakConcepts = "Weak Concepts",
            searchPlaceholder = "Concept, question, formula search karein...",
            noContentTitle = "Abhi is exam ka content pack ready nahi hai",
            noContentBody = "Registry ready hai, lekin content release gradual hoga. Abhi sirf SSC CGL Tier-I draft demo pack bundled hai.",
            fallbackNotice = "Iska full Hinglish translation abhi review pending hai; English text dikhaya ja raha hai."
        )
        else -> LocalizedStrings(
            language = language,
            offlineReady = "Offline Ready",
            draftBanner = "DRAFT / DEMO CONTENT — Not Expert Reviewed",
            homeGreeting = "Ready for focused self-study",
            learnCycleSubtitle = "Learn → Recall → Practise → Diagnose → Revise → Retest → Measure Mastery",
            startLearning = "Learn Concepts",
            startPractice = "Start Practice",
            dueRevisions = "Due Revisions",
            takeMockTest = "Exam Simulator",
            weakConcepts = "Weak Concepts",
            searchPlaceholder = "Search concepts, questions, formulas...",
            noContentTitle = "No content pack installed yet",
            noContentBody = "This examination is registered in the shared architecture, but learning content has not been released yet. Only the SSC CGL Tier-I draft demo pack is currently bundled.",
            fallbackNotice = "Full translation for this language is pending review; English text is shown honestly."
        )
    }
}
