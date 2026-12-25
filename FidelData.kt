package com.fiseha.fidelstudio.data

data class FidelOrder(
    val orderIndex: Int,
    val orderName: String,
    val vowelLabel: String,
    val char: String,
    val syllable: String
)

data class FidelFamily(
    val id: String,
    val familyName: String,
    val tip: String,
    val exampleAmharic: String,
    val examplePhonetic: String,
    val exampleEnglish: String,
    val orders: List<FidelOrder>
)

data class FidelCharItem(
    val id: String,
    val familyId: String,
    val familyName: String,
    val orderName: String,
    val char: String,
    val syllable: String,
    val tip: String,
    val exampleAmharic: String,
    val examplePhonetic: String,
    val exampleEnglish: String
)

data class FeedbackPhrase(
    val amharic: String,
    val phonetic: String,
    val english: String,
    val isCorrect: Boolean
)

object FidelData {
    private val orderNames = listOf("Ge'ez", "Ka'ib", "Salis", "Rabi'", "Hamis", "Sadis", "Sabi'")
    private val vowelLabels = listOf("ä / a", "u", "i", "ā", "ē", "ə", "o")

    private fun family(
        id: String,
        name: String,
        chars: List<String>,
        syllables: List<String>,
        tip: String,
        exAm: String,
        exPh: String,
        exEn: String
    ): FidelFamily = FidelFamily(
        id = id,
        familyName = name,
        tip = tip,
        exampleAmharic = exAm,
        examplePhonetic = exPh,
        exampleEnglish = exEn,
        orders = chars.indices.map { i ->
            FidelOrder(i, orderNames[i], vowelLabels[i], chars[i], syllables[i])
        }
    )

    val families: List<FidelFamily> = listOf(
        family("ha1", "Ha (ሀ)", listOf("ሀ","ሁ","ሂ","ሃ","ሄ","ህ","ሆ"), listOf("ha","hu","hi","ha","hē","hə","ho"), "Soft h sound as in hat.", "ሀገር", "hager", "country"),
        family("le", "Le (ለ)", listOf("ለ","ሉ","ሊ","ላ","ሌ","ል","ሎ"), listOf("le","lu","li","la","lē","lə","lo"), "Clear l sound as in lamp.", "ልጅ", "lij", "child"),
        family("ha2", "Hha (ሐ)", listOf("ሐ","ሑ","ሒ","ሓ","ሔ","ሕ","ሖ"), listOf("ha","hu","hi","ha","hē","hə","ho"), "Pronounced like ሀ in modern Amharic.", "ሐኪም", "hakim", "doctor"),
        family("me", "Me (መ)", listOf("መ","ሙ","ሚ","ማ","ሜ","ም","ሞ"), listOf("me","mu","mi","ma","mē","mə","mo"), "Clear m sound as in map.", "መጽሐፍ", "metshaf", "book"),
        family("se2", "Se (ሠ)", listOf("ሠ","ሡ","ሢ","ሣ","ሤ","ሥ","ሦ"), listOf("se","su","si","sa","sē","sə","so"), "Pronounced like regular s.", "ሥራ", "sira", "work"),
        family("re", "Re (ረ)", listOf("ረ","ሩ","ሪ","ራ","ሬ","ር","ሮ"), listOf("re","ru","ri","ra","rē","rə","ro"), "Lightly tapped r.", "ሩዝ", "ruz", "rice"),
        family("se1", "Se (ሰ)", listOf("ሰ","ሱ","ሲ","ሳ","ሴ","ስ","ሶ"), listOf("se","su","si","sa","sē","sə","so"), "Most common s letter.", "ሰላም", "selam", "peace / hello"),
        family("she", "She (ሸ)", listOf("ሸ","ሹ","ሺ","ሻ","ሼ","ሽ","ሾ"), listOf("she","shu","shi","sha","shē","shə","sho"), "ሰ with top bar = sh.", "ሻይ", "shay", "tea"),
        family("qe", "Qe (ቀ)", listOf("ቀ","ቁ","ቂ","ቃ","ቄ","ቅ","ቆ"), listOf("qe","qu","qi","qa","qē","qə","qo"), "Ejective k from back of mouth.", "ቀን", "qen", "day"),
        family("be", "Be (በ)", listOf("በ","ቡ","ቢ","ባ","ቤ","ብ","ቦ"), listOf("be","bu","bi","ba","bē","bə","bo"), "Crisp b as in book.", "ቡና", "buna", "coffee"),
        family("te", "Te (ተ)", listOf("ተ","ቱ","ቲ","ታ","ቴ","ት","ቶ"), listOf("te","tu","ti","ta","tē","tə","to"), "Soft dental t.", "ተማሪ", "temari", "student"),
        family("che", "Che (ቸ)", listOf("ቸ","ቹ","ቺ","ቻ","ቼ","ች","ቾ"), listOf("che","chu","chi","cha","chē","chə","cho"), "ተ with top bar = ch.", "ቸር", "cher", "kind"),
        family("ha3", "Hxa (ኀ)", listOf("ኀ","ኁ","ኂ","ኃ","ኄ","ኅ","ኆ"), listOf("ha","hu","hi","ha","hē","hə","ho"), "Pronounced like ሀ today.", "ኃይል", "hayl", "strength"),
        family("ne", "Ne (ነ)", listOf("ነ","ኑ","ኒ","ና","ኔ","ን","ኖ"), listOf("ne","nu","ni","na","nē","nə","no"), "Clear n as in noon.", "ነገ", "nege", "tomorrow"),
        family("nye", "Nye (ኘ)", listOf("ኘ","ኙ","ኚ","ኛ","ኜ","ኝ","ኞ"), listOf("nye","nyu","nyi","nya","nyē","nyə","nyo"), "ነ with top bar = ny.", "እኛ", "igna", "we"),
        family("a1", "A (አ)", listOf("አ","ኡ","ኢ","ኣ","ኤ","እ","ኦ"), listOf("a","u","i","a","ē","ə","o"), "Pure vowel carrier.", "አበባ", "abeba", "flower"),
        family("ke", "Ke (ከ)", listOf("ከ","ኩ","ኪ","ካ","ኬ","ክ","ኮ"), listOf("ke","ku","ki","ka","kē","kə","ko"), "Standard k as in kite.", "ከተማ", "ketema", "city"),
        family("khe", "Khe (ኸ)", listOf("ኸ","ኹ","ኺ","ኻ","ኼ","ኽ","ኾ"), listOf("he","hu","hi","ha","hē","hə","ho"), "Soft breathing h.", "ኸረ", "here", "oh really"),
        family("we", "We (ወ)", listOf("ወ","ዉ","ዊ","ዋ","ዌ","ው","ዎ"), listOf("we","wu","wi","wa","wē","wə","wo"), "Clear w as in water.", "ውሃ", "wiha", "water"),
        family("a2", "Aa (ዐ)", listOf("ዐ","ዑ","ዒ","ዓ","ዔ","ዕ","ዖ"), listOf("a","u","i","a","ē","ə","o"), "Second vowel carrier.", "ዓመት", "amet", "year"),
        family("ze", "Ze (ዘ)", listOf("ዘ","ዙ","ዚ","ዛ","ዜ","ዝ","ዞ"), listOf("ze","zu","zi","za","zē","zə","zo"), "Buzzing z sound.", "ዛሬ", "zarē", "today"),
        family("zhe", "Zhe (ዠ)", listOf("ዠ","ዡ","ዢ","ዣ","ዤ","ዥ","ዦ"), listOf("zhe","zhu","zhi","zha","zhē","zhə","zho"), "ዘ with top bar = zh.", "ዠንጉርጉር", "zhengurgur", "striped"),
        family("ye", "Ye (የ)", listOf("የ","ዩ","ዪ","ያ","ዬ","ይ","ዮ"), listOf("ye","yu","yi","ya","yē","yə","yo"), "Clean y as in yes.", "የእኔ", "yēnē", "mine"),
        family("de", "De (ደ)", listOf("ደ","ዱ","ዲ","ዳ","ዴ","ድ","ዶ"), listOf("de","du","di","da","dē","də","do"), "Crisp d as in door.", "ደህና", "dehna", "well"),
        family("je", "Je (ጀ)", listOf("ጀ","ጁ","ጂ","ጃ","ጄ","ጅ","ጆ"), listOf("je","ju","ji","ja","jē","jə","jo"), "ደ with top bar = j.", "ጀበና", "jebena", "coffee pot"),
        family("ge", "Ge (ገ)", listOf("ገ","ጉ","ጊ","ጋ","ጌ","ግ","ጎ"), listOf("ge","gu","gi","ga","gē","gə","go"), "Hard g as in go.", "ጎበዝ", "gobez", "well done"),
        family("te2", "T'e (ጠ)", listOf("ጠ","ጡ","ጢ","ጣ","ጤ","ጥ","ጦ"), listOf("t'e","t'u","t'i","t'a","t'ē","t'ə","t'o"), "Ejective t.", "ጥሩ", "tiru", "good"),
        family("che2", "Ch'e (ጨ)", listOf("ጨ","ጩ","ጪ","ጫ","ጬ","ጭ","ጮ"), listOf("ch'e","ch'u","ch'i","ch'a","ch'ē","ch'ə","ch'o"), "Ejective ch.", "ጨው", "chew", "salt"),
        family("pe2", "P'e (ጰ)", listOf("ጰ","ጱ","ጲ","ጳ","ጴ","ጵ","ጶ"), listOf("p'e","p'u","p'i","p'a","p'ē","p'ə","p'o"), "Ejective p.", "ኢትዮጵያ", "Ityopiya", "Ethiopia"),
        family("tse1", "Tse (ጸ)", listOf("ጸ","ጹ","ጺ","ጻ","ጼ","ጽ","ጾ"), listOf("tse","tsu","tsi","tsa","tsē","tsə","tso"), "Ejective ts.", "ጸሐይ", "tsehay", "sun"),
        family("tse2", "Tsae (ፀ)", listOf("ፀ","ፁ","ፂ","ፃ","ፄ","ፅ","ፆ"), listOf("tse","tsu","tsi","tsa","tsē","tsə","tso"), "Same sound as ጸ.", "ፀሐይ", "tsehay", "sun"),
        family("fe", "Fe (ፈ)", listOf("ፈ","ፉ","ፊ","ፋ","ፌ","ፍ","ፎ"), listOf("fe","fu","fi","fa","fē","fə","fo"), "Clear f sound.", "ፊደል", "fidel", "script"),
        family("pe", "Pe (ፐ)", listOf("ፐ","ፑ","ፒ","ፓ","ፔ","ፕ","ፖ"), listOf("pe","pu","pi","pa","pē","pə","po"), "Standard p sound.", "ፖስታ", "posta", "mail")
    )

    val allChars: List<FidelCharItem> = families.flatMap { fam ->
        fam.orders.map { ord ->
            FidelCharItem(
                id = "${fam.id}_${ord.orderIndex}",
                familyId = fam.id,
                familyName = fam.familyName,
                orderName = ord.orderName,
                char = ord.char,
                syllable = ord.syllable,
                tip = fam.tip,
                exampleAmharic = fam.exampleAmharic,
                examplePhonetic = fam.examplePhonetic,
                exampleEnglish = fam.exampleEnglish
            )
        }
    }

    val starterIds = setOf("ha1", "le", "me", "se1", "be", "te", "ne", "a1", "ke", "fe")

    val correctFeedback = listOf(
        FeedbackPhrase("ትክክል ነህ!", "Tikikil neh!", "You are correct!", true),
        FeedbackPhrase("ጎበዝ! ትክክል ነው።", "Gobez! Tikikil new.", "Well done! Correct.", true),
        FeedbackPhrase("በጣም ጥሩ! ትክክል ነህ።", "Betam tiru! Tikikil neh.", "Very good! Right.", true)
    )

    val wrongFeedback = listOf(
        FeedbackPhrase("ተሳስተሃል!", "Tesastehal!", "You are wrong!", false),
        FeedbackPhrase("ስህተት ነው! እንደገና ሞክር።", "Sihtet new! Indegena mokir.", "Wrong! Try again.", false),
        FeedbackPhrase("ትክክል አይደለም።", "Tikikil aydelem.", "Not correct.", false)
    )
}
