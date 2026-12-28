package chronos.skyco.online.ui

enum class AppLanguage(val storageValue: String) {
    ENGLISH("en"),
    NEPALI("ne");

    companion object {
        fun fromStorage(value: String?): AppLanguage =
            entries.firstOrNull { it.storageValue == value } ?: ENGLISH
    }
}

private val nepaliTranslations = mapOf(
    "Your Calendar. Your Time. Your World." to "तपाईंको पात्रो। तपाईंको समय। तपाईंको संसार।",
    "Festival listings, holiday sources, countdowns and personal events are planned for the next milestone." to "पर्वहरूको सूची, बिदाका स्रोत, काउन्टडाउन र व्यक्तिगत कार्यक्रम अर्को चरणमा थपिनेछन्।",
    "Language, appearance, privacy and local backup controls will be added in a later milestone." to "भाषा, देखावट, गोपनीयता र स्थानीय ब्याकअपका नियन्त्रण पछि थपिनेछन्।",
    "The bundled calendar table could not be loaded; BS conversion is disabled." to "समावेशित पात्रो तालिका लोड भएन; वि.सं. रूपान्तरण बन्द गरिएको छ।",
    "This Gregorian date is outside the bundled BS range" to "यो इस्वी मिति समावेशित वि.सं. दायराभन्दा बाहिर छ",
    "Coverage is evidence-labelled. Some years are consensus or disputed, so the app does not describe every historical mapping as officially verified." to "प्रत्येक मितिको प्रमाण स्तर देखाइएको छ। केही वर्षका तथ्य सहमति वा विवादित छन्, त्यसैले सबै ऐतिहासिक रूपान्तरणलाई आधिकारिक रूपमा प्रमाणित भनिएको छैन।",
    "More tools and personal calendar features are being built for CHRONOS." to "CHRONOS का थप उपकरण र व्यक्तिगत पात्रो सुविधाहरू निर्माण हुँदैछन्।",
    "BS day shown first; Gregorian day shown below. Dates use the bundled evidence-labelled mapping." to "पहिले वि.सं.को दिन र तल इस्वी दिन देखाइएको छ। मितिहरू समावेशित प्रमाणसहितको तालिकाबाट लिइएका हुन्।",
    "Only dates inside the bundled calendar range can be converted. No future month lengths are guessed." to "समावेशित पात्रो दायराभित्रका मिति मात्र रूपान्तरण गर्न सकिन्छ। भविष्यका महिनाका दिन अनुमान गरिँदैन।",
    "The next BS birthday is outside the bundled calendar range, so it is not estimated." to "अर्को वि.सं. जन्मदिन समावेशित पात्रो दायराभन्दा बाहिर छ; यसको अनुमान गरिएको छैन।",
    "Age years, months, and days use Gregorian dates. BS birthday anniversaries use only bundled year data and are not estimated beyond that range." to "उमेरका वर्ष, महिना र दिन इस्वी मितिबाट गणना हुन्छन्। वि.सं. जन्मदिन समावेशित वर्षको तथ्यमा आधारित हुन्छ; दायराबाहिर अनुमान गरिँदैन।",
    "Enter each date in its selected calendar system. BS dates require a year in the bundled calendar data." to "हरेक मिति छानिएको पात्रोअनुसार लेख्नुहोस्। वि.सं. मितिका लागि समावेशित पात्रोमा भएको वर्ष चाहिन्छ।",
    "The result is absolute, regardless of input order." to "मिति लेखेको क्रम जे भए पनि नतिजा उही हुन्छ।",
    "Date invalid or outside the supported calendar range." to "मिति अमान्य छ वा समर्थित पात्रो दायराभन्दा बाहिर छ।",
    "Calculate age as of " to "यो मितिसम्मको उमेर गणना गर्नुहोस्: ",
    "Next birthday: " to "अर्को जन्मदिन: ",
    "Data evidence:" to "मिति प्रमाण:",
    "Source references:" to "स्रोत:",
    "Calendar data unavailable" to "पात्रो डाटा उपलब्ध छैन",
    "Date mapping unavailable" to "मिति रूपान्तरण उपलब्ध छैन",
    "Calendar data is unavailable." to "पात्रो डाटा उपलब्ध छैन।",
    "Calendar data could not be loaded" to "पात्रो डाटा लोड हुन सकेन",
    "Calendar coverage" to "पात्रोको दायरा",
    "Date tools" to "मिति उपकरण",
    "Date converter" to "मिति रूपान्तरण",
    "Enter a Bikram Sambat date as YYYY-MM-DD." to "वि.सं.को मिति YYYY-MM-DD ढाँचामा लेख्नुहोस्।",
    "Enter a Gregorian date as YYYY-MM-DD." to "इस्वी मिति YYYY-MM-DD ढाँचामा लेख्नुहोस्।",
    "Use the YYYY-MM-DD format." to "YYYY-MM-DD ढाँचा प्रयोग गर्नुहोस्।",
    "Birth date cannot be in the future." to "जन्ममिति भविष्यको हुन सक्दैन।",
    "Age calculator" to "उमेर गणक",
    "Date difference" to "मिति अन्तर",
    "Date of birth" to "जन्ममिति",
    "First date" to "पहिलो मिति",
    "Second date" to "दोस्रो मिति",
    "Exact age" to "ठ्याक्कै उमेर",
    "days remaining" to "दिन बाँकी",
    "days lived" to "बितेका दिन",
    "Elapsed difference" to "बितेको अन्तर",
    "Calculate difference" to "अन्तर गणना गर्नुहोस्",
    "Calculate age" to "उमेर गणना गर्नुहोस्",
    "Convert date" to "मिति रूपान्तरण गर्नुहोस्",
    "Previous month" to "अघिल्लो महिना",
    "Next month" to "अर्को महिना",
    "In development" to "निर्माणाधीन",
    "Language" to "भाषा",
    "Choose the language used throughout CHRONOS." to "CHRONOS मा प्रयोग हुने भाषा छान्नुहोस्।",
    "Your choice is saved on this device." to "तपाईंको छनोट यस उपकरणमा सुरक्षित हुन्छ।",
    "Home" to "गृहपृष्ठ",
    "Calendar" to "पात्रो",
    "Convert" to "रूपान्तरण",
    "Events" to "कार्यक्रम",
    "Settings" to "सेटिङ",
    "Difference" to "अन्तर",
    "Today" to "आज",
    "TODAY" to "आज",
    "BIKRAM SAMBAT" to "विक्रम संवत्",
    "Bikram Sambat" to "विक्रम संवत्",
    "BS to AD" to "वि.सं. बाट ई.सं.",
    "AD to BS" to "ई.सं. बाट वि.सं.",
    "BS date" to "वि.सं. मिति",
    "AD date" to "ई.सं. मिति",
    "Result" to "नतिजा",
    "Weekday:" to "बार:",
    "years" to "वर्ष",
    "months" to "महिना",
    "days" to "दिन",
    "weeks" to "हप्ता",
    "AD" to "ई.सं.",
    "BS" to "वि.सं.",
    "verified" to "प्रमाणित",
    "consensus" to "सहमति",
    "disputed" to "विवादित",
    "January" to "जनवरी", "Jan" to "जनवरी",
    "February" to "फेब्रुअरी", "Feb" to "फेब्रुअरी",
    "March" to "मार्च", "Mar" to "मार्च",
    "April" to "अप्रिल", "Apr" to "अप्रिल",
    "May" to "मे",
    "June" to "जुन", "Jun" to "जुन",
    "July" to "जुलाई", "Jul" to "जुलाई",
    "August" to "अगस्ट", "Aug" to "अगस्ट",
    "September" to "सेप्टेम्बर", "Sep" to "सेप्टेम्बर",
    "October" to "अक्टोबर", "Oct" to "अक्टोबर",
    "November" to "नोभेम्बर", "Nov" to "नोभेम्बर",
    "December" to "डिसेम्बर", "Dec" to "डिसेम्बर",
    "Baisakh" to "वैशाख",
    "Jestha" to "जेठ",
    "Ashadh" to "असार",
    "Shrawan" to "श्रावण",
    "Bhadra" to "भाद्र",
    "Ashwin" to "आश्विन",
    "Kartik" to "कार्तिक",
    "Mangsir" to "मंसिर",
    "Poush" to "पौष",
    "Magh" to "माघ",
    "Falgun" to "फाल्गुन",
    "Chaitra" to "चैत",
    "Sunday" to "आइतबार", "Sun" to "आइत",
    "Monday" to "सोमबार", "Mon" to "सोम",
    "Tuesday" to "मंगलबार", "Tue" to "मंगल",
    "Wednesday" to "बुधबार", "Wed" to "बुध",
    "Thursday" to "बिहीबार", "Thu" to "बिही",
    "Friday" to "शुक्रबार", "Fri" to "शुक्र",
    "Saturday" to "शनिबार", "Sat" to "शनि"
)

private val orderedNepaliTranslations = nepaliTranslations.entries.sortedByDescending { it.key.length }

private const val westernDigits = "0123456789"
private const val nepaliDigits = "०१२३४५६७८९"

fun AppLanguage.localize(text: String): String {
    if (this == AppLanguage.ENGLISH) return text
    var translated = text
    orderedNepaliTranslations.forEach { (english, nepali) -> translated = translated.replace(english, nepali) }
    return translated.toNepaliDigits()
}

fun String.toNepaliDigits(): String = map { character ->
    val index = westernDigits.indexOf(character)
    if (index < 0) character else nepaliDigits[index]
}.joinToString("")

fun String.toWesternDigits(): String = map { character ->
    val index = nepaliDigits.indexOf(character)
    if (index < 0) character else westernDigits[index]
}.joinToString("")
