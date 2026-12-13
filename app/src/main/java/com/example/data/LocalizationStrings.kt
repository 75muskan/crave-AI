package com.example.data

import com.example.model.AppLanguage
import com.example.model.DietaryFilter
import com.example.model.MoodCategory
import com.example.model.MoodContext
import com.example.model.RegionGroup

data class UiStrings(
    val appTagline: String,
    val homeGreeting: String,
    val homeSubGreeting: String,
    val moodMatchCta: String,
    val moodMatchSub: String,
    val addSelectCta: String,
    val selectedCta: String,
    val searchPlaceholder: String,
    val vegLabel: String,
    val nonVegLabel: String,
    val bothLabel: String,
    val pureVegBadge: String,
    val nonVegBadge: String,
    val moodSheetTitle: String,
    val moodSheetSubtitle: String,
    val top5Badge: String,
    val aiThinking: String,
    val aiErrorRetry: String,
    val profileTitle: String,
    val continueWithGmail: String,
    val signOut: String,
    val savedFavorites: String,
    val pastMoodOrders: String,
    val noFavoritesYet: String,
    val noOrdersYet: String,
    val dietaryPrefLabel: String,
    val varietyLabel: String,
    val dishesCountSuffix: String,
    val emptyFilterTip: String,
    val closeLabel: String,
    val splashSubtitle: String,
    val addedToastPrefix: String,
    val trayTitle: String
)

object LocalizationStrings {

    fun get(language: AppLanguage): UiStrings = when (language) {
        AppLanguage.HINGLISH -> UiStrings(
            appTagline = "Mood ke hisaab se ekdum sahi plate",
            homeGreeting = "Aaj kya mood hai?",
            homeSubGreeting = "Wheel ghumao ya AI Mood Match try karo",
            moodMatchCta = "Mood & Vibe Match",
            moodMatchSub = "Top 5 AI Picks • No Confusion",
            addSelectCta = "+ Add / Select",
            selectedCta = "Selected ✓",
            searchPlaceholder = "Search dish ya state (e.g. Indore, Dosa, Ramen)...",
            vegLabel = "Veg",
            nonVegLabel = "Non-Veg",
            bothLabel = "Both",
            pureVegBadge = "Pure Veg",
            nonVegBadge = "Non-Veg",
            moodSheetTitle = "Apna Mood & Vibe Chuno",
            moodSheetSubtitle = "Gemini AI laayega sirf Top 5 best-matching dishes",
            top5Badge = "TOP 5 AI CURATED PICKS",
            aiThinking = "Gemini aapke mood ke hisaab se Top 5 plates dhoondh raha hai...",
            aiErrorRetry = "Retry AI Match",
            profileTitle = "Foodie Profile",
            continueWithGmail = "Continue with Gmail",
            signOut = "Sign Out",
            savedFavorites = "Saved Favorites",
            pastMoodOrders = "Past Mood Orders",
            noFavoritesYet = "Abhi tak koi favorite save nahi hai. Dil icon tap karo!",
            noOrdersYet = "Koi mood order nahi hai. Apna pehla plate select karo!",
            dietaryPrefLabel = "Dietary Vibe",
            varietyLabel = "Varieties",
            dishesCountSuffix = "dishes ready",
            emptyFilterTip = "Is filter mein koi dish nahi mili. Filter change karke dekho!",
            closeLabel = "Close",
            splashSubtitle = "Mood • Craving • Desipan",
            addedToastPrefix = "Plate mein add ho gaya:",
            trayTitle = "Selected Plates"
        )

        AppLanguage.INDORI -> UiStrings(
            appTagline = "Sarafa se Chhappan tak — ek number swaad!",
            homeGreeting = "Bhiya/Bhen, aaj kya mood hai?",
            homeSubGreeting = "Ek number chatkara chuno — bilkul jhakas!",
            moodMatchCta = "Mood & Vibe Match",
            moodMatchSub = "Bhiya Top 5 Jhakas Picks • Zero Tension",
            addSelectCta = "+ Le Lo / Add",
            selectedCta = "Set Hai ✓",
            searchPlaceholder = "Bhiya kya khana hai? (Poha, Dosa, Garadu)...",
            vegLabel = "Shuddh Veg",
            nonVegLabel = "Non-Veg",
            bothLabel = "Dono",
            pureVegBadge = "Shuddh Veg",
            nonVegBadge = "Non-Veg",
            moodSheetTitle = "Bhiya Mood Batao, Swaad Pao",
            moodSheetSubtitle = "Sirf Top 5 ek number plates — zyada sochne ka kaam hi nahi",
            top5Badge = "EK NUMBER TOP 5 PICKS",
            aiThinking = "Ruko bhiya, Gemini ek number Top 5 plates nikaal raha hai...",
            aiErrorRetry = "Phir Se Try Karo",
            profileTitle = "Indori Foodie Adda",
            continueWithGmail = "Continue with Gmail",
            signOut = "Bahar Niklo",
            savedFavorites = "Dil Se Pasandida",
            pastMoodOrders = "Purane Mood Orders",
            noFavoritesYet = "Arre bhiya, abhi tak kuch favorite nahi kiya!",
            noOrdersYet = "Abhi tak ek bhi plate order nahi hui bhiya!",
            dietaryPrefLabel = "Khane Ki Pasand",
            varietyLabel = "Variety Chuno",
            dishesCountSuffix = "ek number dishes",
            emptyFilterTip = "Is filter mein kuch nahi mila bhiya, filter badal ke dekho!",
            closeLabel = "Band Karo",
            splashSubtitle = "Ek Number • Jhakas • Badmosh",
            addedToastPrefix = "Jhakas! Add ho gaya:",
            trayTitle = "Chuni Hui Plates"
        )

        AppLanguage.RAJASTHANI -> UiStrings(
            appTagline = "Padharo sa! Dil aur mood ro asali swaad",
            homeGreeting = "Khamma Ghani! Aaj kai khane ro man hai?",
            homeSubGreeting = "Chakri ghumao ya ekdam chokho AI Match dekho",
            moodMatchCta = "Mood & Vibe Match",
            moodMatchSub = "Ekdam Chokho Top 5 Picks",
            addSelectCta = "+ Chuno / Add",
            selectedCta = "Chun Liyo ✓",
            searchPlaceholder = "Kai chahije sa? (Dal Baati, Kachori, Ramen)...",
            vegLabel = "Shuddh Veg",
            nonVegLabel = "Non-Veg",
            bothLabel = "Dono",
            pureVegBadge = "Shuddh Veg",
            nonVegBadge = "Non-Veg",
            moodSheetTitle = "Aapno Mood & Mausam Batao Sa",
            moodSheetSubtitle = "Gemini AI laavela sirf Top 5 ekdam chokho dishes",
            top5Badge = "EKDAM CHOKHO TOP 5",
            aiThinking = "Khamma Ghani! Gemini aapne vaaste Top 5 swaad chhat riyo hai...",
            aiErrorRetry = "Pachho Try Karo",
            profileTitle = "Mharo Foodie Khata",
            continueWithGmail = "Continue with Gmail",
            signOut = "Sign Out",
            savedFavorites = "Pasandida Vyanjan",
            pastMoodOrders = "Purana Mood Orders",
            noFavoritesYet = "Haju tak koi pasandida dish save koni kari sa!",
            noOrdersYet = "Haju tak koi order koni hai sa!",
            dietaryPrefLabel = "Bhojan Pasand",
            varietyLabel = "Prakar Chuno",
            dishesCountSuffix = "chokho dishes",
            emptyFilterTip = "In filter mein koi dish koni mili sa, dusro try karo!",
            closeLabel = "Band Karo",
            splashSubtitle = "Ekdam Chokho • Padharo Sa",
            addedToastPrefix = "Chokho sa! Add ho gayo:",
            trayTitle = "Chuni Hui Thali"
        )

        AppLanguage.HINDI -> UiStrings(
            appTagline = "हर मूड और मौसम के लिए सटीक स्वाद",
            homeGreeting = "आज आपका क्या खाने का मन है?",
            homeSubGreeting = "व्हील घुमाएँ या एआई मूड मैच आज़माएँ",
            moodMatchCta = "मूड और वाइब मैच",
            moodMatchSub = "शीर्ष 5 एआई पसंद • बिना उलझन",
            addSelectCta = "+ जोड़ें / चुनें",
            selectedCta = "चयनित ✓",
            searchPlaceholder = "डिश या राज्य खोजें (जैसे पोहा, डोसा, रामेन)...",
            vegLabel = "शाकाहारी",
            nonVegLabel = "मांसाहारी",
            bothLabel = "दोनों",
            pureVegBadge = "शुद्ध शाकाहारी",
            nonVegBadge = "मांसाहारी",
            moodSheetTitle = "अपना मूड और ज़रूरत चुनें",
            moodSheetSubtitle = "जेमिनी एआई चुनेगा केवल सर्वश्रेष्ठ 5 व्यंजन",
            top5Badge = "शीर्ष 5 एआई चयन",
            aiThinking = "जेमिनी आपके मूड के अनुसार शीर्ष 5 व्यंजन चुन रहा है...",
            aiErrorRetry = "पुनः प्रयास करें",
            profileTitle = "फ़ूडी प्रोफ़ाइल",
            continueWithGmail = "Gmail से जारी रखें",
            signOut = "साइन आउट",
            savedFavorites = "पसंदीदा व्यंजन",
            pastMoodOrders = "पिछले मूड ऑर्डर",
            noFavoritesYet = "अभी तक कोई पसंदीदा व्यंजन सहेजा नहीं गया है।",
            noOrdersYet = "अभी तक कोई मूड ऑर्डर नहीं है।",
            dietaryPrefLabel = "आहार पसंद",
            varietyLabel = "किस्में चुनें",
            dishesCountSuffix = "व्यंजन उपलब्ध",
            emptyFilterTip = "इस फ़िल्टर में कोई व्यंजन नहीं मिला। फ़िल्टर बदलें!",
            closeLabel = "बंद करें",
            splashSubtitle = "मूड • स्वाद • देसीपन",
            addedToastPrefix = "थाली में जोड़ा गया:",
            trayTitle = "चुने हुए व्यंजन"
        )

        AppLanguage.ENGLISH -> UiStrings(
            appTagline = "Zero decision fatigue — only plates that fit your vibe",
            homeGreeting = "What's your mood today?",
            homeSubGreeting = "Spin the wheel or let Gemini curate your Top 5",
            moodMatchCta = "Mood & Vibe Match",
            moodMatchSub = "Top 5 AI Curated Picks • Zero Fatigue",
            addSelectCta = "+ Add / Select",
            selectedCta = "Selected ✓",
            searchPlaceholder = "Search dish or Indian state (e.g. Dosa, Poha, Ramen)...",
            vegLabel = "Veg",
            nonVegLabel = "Non-Veg",
            bothLabel = "Both",
            pureVegBadge = "Pure Veg",
            nonVegBadge = "Non-Veg",
            moodSheetTitle = "Pick Your Mood & Context",
            moodSheetSubtitle = "Gemini AI curates strictly the Top 5 best-matching plates",
            top5Badge = "TOP 5 AI CURATED PICKS",
            aiThinking = "Gemini is curating your Top 5 mood-matched dishes...",
            aiErrorRetry = "Retry AI Match",
            profileTitle = "Foodie Profile",
            continueWithGmail = "Continue with Gmail",
            signOut = "Sign Out",
            savedFavorites = "Saved Favorites",
            pastMoodOrders = "Past Mood Orders",
            noFavoritesYet = "No saved favorites yet. Tap the heart on any dish!",
            noOrdersYet = "No past mood orders yet. Select your first plate!",
            dietaryPrefLabel = "Dietary Filter",
            varietyLabel = "Varieties",
            dishesCountSuffix = "dishes curated",
            emptyFilterTip = "No dishes match this filter. Try switching dietary or state filters!",
            closeLabel = "Close",
            splashSubtitle = "Mood • Craving • Culture",
            addedToastPrefix = "Added to your tray:",
            trayTitle = "Selected Plates"
        )
    }

    fun moodCategoryLabel(category: MoodCategory, language: AppLanguage): String = when (category) {
        MoodCategory.EMOTION -> when (language) {
            AppLanguage.HINDI -> "मूड और भावनाएँ"
            AppLanguage.INDORI -> "Dil Ka Mood"
            AppLanguage.RAJASTHANI -> "Man Ro Bhaav"
            AppLanguage.ENGLISH -> "Emotions & Moods"
            AppLanguage.HINGLISH -> "Emotions & Moods"
        }
        MoodCategory.BODY_NEED -> when (language) {
            AppLanguage.HINDI -> "जीवनशैली और शरीर की ज़रूरत"
            AppLanguage.INDORI -> "Body & Energy Need"
            AppLanguage.RAJASTHANI -> "Sehat & Zaroorat"
            AppLanguage.ENGLISH -> "Lifestyle & Body Needs"
            AppLanguage.HINGLISH -> "Lifestyle & Body Needs"
        }
        MoodCategory.WEATHER_OCCASION -> when (language) {
            AppLanguage.HINDI -> "मौसम और खास अवसर"
            AppLanguage.INDORI -> "Mausam & Party Vibe"
            AppLanguage.RAJASTHANI -> "Mausam & Utsav"
            AppLanguage.ENGLISH -> "Weather & Occasions"
            AppLanguage.HINGLISH -> "Weather & Special Occasions"
        }
    }

    fun moodLabel(mood: MoodContext, language: AppLanguage): String = when (mood) {
        MoodContext.HAPPY -> when (language) {
            AppLanguage.HINDI -> "खुश / उत्साहित"
            AppLanguage.INDORI -> "Ekdum Khush"
            AppLanguage.RAJASTHANI -> "Chokho Mood"
            else -> "Happy"
        }
        MoodContext.SAD_LOW -> when (language) {
            AppLanguage.HINDI -> "उदास / लो मूड"
            AppLanguage.INDORI -> "Thoda Low Feel"
            AppLanguage.RAJASTHANI -> "Udaas Man"
            else -> "Sad / Low"
        }
        MoodContext.STRESSED -> when (language) {
            AppLanguage.HINDI -> "तनावग्रस्त"
            AppLanguage.INDORI -> "Bhot Tension Hai"
            AppLanguage.RAJASTHANI -> "Chinta / Stress"
            else -> "Stressed"
        }
        MoodContext.LAZY_TIRED -> when (language) {
            AppLanguage.HINDI -> "थका हुआ / आलस"
            AppLanguage.INDORI -> "Aalas Aa Riya"
            AppLanguage.RAJASTHANI -> "Thakyo / Aalas"
            else -> "Lazy / Tired"
        }
        MoodContext.CRAVING_SPICY -> when (language) {
            AppLanguage.HINDI -> "तीखा खाने की तलब"
            AppLanguage.INDORI -> "Teekha Chatkara"
            AppLanguage.RAJASTHANI -> "Teekho Chatpato"
            else -> "Craving Spicy"
        }
        MoodContext.ROMANTIC_DATE -> when (language) {
            AppLanguage.HINDI -> "रोमांटिक डेट"
            AppLanguage.INDORI -> "Date Night Vibe"
            AppLanguage.RAJASTHANI -> "Romantic Vibe"
            else -> "Romantic / Date Vibe"
        }
        MoodContext.POST_GYM -> when (language) {
            AppLanguage.HINDI -> "वर्कआउट के बाद / हाई प्रोटीन"
            AppLanguage.INDORI -> "Gym Ke Baad Protein"
            AppLanguage.RAJASTHANI -> "Gym / Tagdo Protein"
            else -> "Post-Gym / High Protein"
        }
        MoodContext.PERIOD_COMFORT -> when (language) {
            AppLanguage.HINDI -> "पीरियड्स में आराम"
            AppLanguage.INDORI -> "Warm & Cozy Comfort"
            AppLanguage.RAJASTHANI -> "Garam Aaram"
            else -> "Period Comfort / Cramps Relief"
        }
        MoodContext.LIGHT_SICK -> when (language) {
            AppLanguage.HINDI -> "हल्का भोजन / तबीयत ठीक नहीं"
            AppLanguage.INDORI -> "Halka Phulka Comfort"
            AppLanguage.RAJASTHANI -> "Halko Bhojan"
            else -> "Light / Sick Day"
        }
        MoodContext.LATE_NIGHT -> when (language) {
            AppLanguage.HINDI -> "देर रात की भूख"
            AppLanguage.INDORI -> "Sarafa Late Night"
            AppLanguage.RAJASTHANI -> "Raat Ri Bhookh"
            else -> "Late Night Craving"
        }
        MoodContext.RAINY_MONSOON -> when (language) {
            AppLanguage.HINDI -> "बारिश / मानसून"
            AppLanguage.INDORI -> "Rimjhim Baarish"
            AppLanguage.RAJASTHANI -> "Sawan / Baarish"
            else -> "Rainy / Monsoon"
        }
        MoodContext.CHILLY_WINTER -> when (language) {
            AppLanguage.HINDI -> "कड़कती सर्दी"
            AppLanguage.INDORI -> "Thandi Ka Garadu"
            AppLanguage.RAJASTHANI -> "Thand / Sardi"
            else -> "Chilly Winter"
        }
        MoodContext.HOT_SUMMER -> when (language) {
            AppLanguage.HINDI -> "तेज़ गर्मी"
            AppLanguage.INDORI -> "Garmi Mein Thanda"
            AppLanguage.RAJASTHANI -> "Taapdo / Garmi"
            else -> "Hot Summer"
        }
        MoodContext.HOUSE_PARTY -> when (language) {
            AppLanguage.HINDI -> "हाउस पार्टी / जश्न"
            AppLanguage.INDORI -> "Doston Ki Mehfil"
            AppLanguage.RAJASTHANI -> "Jashn / Mehfil"
            else -> "House Party / Celebration"
        }
    }

    fun regionLabel(region: RegionGroup, language: AppLanguage): String = when (region) {
        RegionGroup.ALL -> if (language == AppLanguage.HINDI) "सभी" else "All 28+ Global"
        RegionGroup.MP -> "Madhya Pradesh"
        RegionGroup.UP -> "Uttar Pradesh"
        RegionGroup.MAHARASHTRA -> "Maharashtra"
        RegionGroup.RAJASTHAN -> "Rajasthan"
        RegionGroup.GUJARAT -> "Gujarat"
        RegionGroup.PUNJAB_DELHI -> "Punjab & Delhi"
        RegionGroup.SOUTH_INDIA -> "South India"
        RegionGroup.EAST_NORTHEAST -> "East & Northeast"
        RegionGroup.MORE_STATES -> "Himalayan & Coastal"
        RegionGroup.INTERNATIONAL -> "Global"
    }

    fun dietaryLabel(filter: DietaryFilter, strings: UiStrings): String = when (filter) {
        DietaryFilter.VEG -> strings.vegLabel
        DietaryFilter.NON_VEG -> strings.nonVegLabel
        DietaryFilter.BOTH -> strings.bothLabel
    }
}
