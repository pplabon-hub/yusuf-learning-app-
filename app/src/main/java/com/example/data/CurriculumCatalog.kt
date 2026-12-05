package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.SpideyBlue
import com.example.ui.theme.SpideyCyberCyan
import com.example.ui.theme.SpideyGold
import com.example.ui.theme.SpideyRed
import com.example.ui.theme.SpideyStealth
import com.example.ui.theme.SuccessGreen

object CurriculumCatalog {

    val englishAlphabet: List<AlphabetLessonItem> = listOf(
        AlphabetLessonItem("A", "a", "Apple", "আপেল", "🍎", "A for Apple", "en-US", "A, for Apple! আপেল!", Color(0xFFE06C5A)),
        AlphabetLessonItem("B", "b", "Ball", "বল", "⚽", "B for Ball", "en-US", "B, for Ball!", Color(0xFF5DB8A6)),
        AlphabetLessonItem("C", "c", "Cat", "বিড়াল", "🐱", "C for Cat", "en-US", "C, for Cat! Meow!", Color(0xFFE8A55A)),
        AlphabetLessonItem("D", "d", "Duck", "হাঁস", "🦆", "D for Duck", "en-US", "D, for Duck! Quack quack!", Color(0xFF6B9AC4)),
        AlphabetLessonItem("E", "e", "Elephant", "হাতি", "🐘", "E for Elephant", "en-US", "E, for Elephant!", Color(0xFF9C89B8)),
        AlphabetLessonItem("F", "f", "Fish", "মাছ", "🐟", "F for Fish", "en-US", "F, for Fish!", Color(0xFF5DB8A6)),
        AlphabetLessonItem("G", "g", "Grapes", "আঙ্গুর", "🍇", "G for Grapes", "en-US", "G, for Grapes!", Color(0xFF8F77B5)),
        AlphabetLessonItem("H", "h", "House", "বাড়ি", "🏠", "H for House", "en-US", "H, for House!", Color(0xFFCC785C)),
        AlphabetLessonItem("I", "i", "Ice Cream", "আইসক্রিম", "🍦", "I for Ice Cream", "en-US", "I, for Ice Cream!", Color(0xFFE49AB0)),
        AlphabetLessonItem("J", "j", "Juice", "জুস", "🧃", "J for Juice", "en-US", "J, for Juice!", Color(0xFFE8A55A)),
        AlphabetLessonItem("K", "k", "Kite", "ঘুড়ি", "🪁", "K for Kite", "en-US", "K, for Kite!", Color(0xFF5DB872)),
        AlphabetLessonItem("L", "l", "Lion", "সিংহ", "🦁", "L for Lion", "en-US", "L, for Lion!", Color(0xFFD99543)),
        AlphabetLessonItem("M", "m", "Moon", "চাঁদ", "🌙", "M for Moon", "en-US", "M, for Moon!", Color(0xFF6B8EAE)),
        AlphabetLessonItem("N", "n", "Nest", "পাখির বাসা", "🪺", "N for Nest", "en-US", "N, for Nest!", Color(0xFFA67C52)),
        AlphabetLessonItem("O", "o", "Orange", "কমলা", "🍊", "O for Orange", "en-US", "O, for Orange!", Color(0xFFE58A4A)),
        AlphabetLessonItem("P", "p", "Parrot", "তোতা পাখি", "🦜", "P for Parrot", "en-US", "P, for Parrot!", Color(0xFF5DB872)),
        AlphabetLessonItem("Q", "q", "Queen", "রানী", "👑", "Q for Queen", "en-US", "Q, for Queen!", Color(0xFFD4A017)),
        AlphabetLessonItem("R", "r", "Rainbow", "রংধনু", "🌈", "R for Rainbow", "en-US", "R, for Rainbow!", Color(0xFFCC785C)),
        AlphabetLessonItem("S", "s", "Star", "তারা", "⭐", "S for Star", "en-US", "S, for Star!", Color(0xFFE8A55A)),
        AlphabetLessonItem("T", "t", "Tiger", "বাঘ", "🐯", "T for Tiger", "en-US", "T, for Tiger!", Color(0xFFD97D48)),
        AlphabetLessonItem("U", "u", "Umbrella", "ছাতা", "☂️", "U for Umbrella", "en-US", "U, for Umbrella!", Color(0xFF7B8CDE)),
        AlphabetLessonItem("V", "v", "Van", "গাড়ি", "🚐", "V for Van", "en-US", "V, for Van!", Color(0xFF5DB8A6)),
        AlphabetLessonItem("W", "w", "Whale", "তিমি", "🐳", "W for Whale", "en-US", "W, for Whale!", Color(0xFF4F8BB8)),
        AlphabetLessonItem("X", "x", "Xylophone", "জাইলোফোন", "🎵", "X for Xylophone", "en-US", "X, for Xylophone!", Color(0xFF9C89B8)),
        AlphabetLessonItem("Y", "y", "Yusuf", "ইউসুফ", "🦸", "Y for Yusuf!", "en-US", "Y, for Yusuf! Super hero Yusuf!", Color(0xFFCC785C)),
        AlphabetLessonItem("Z", "z", "Zebra", "জেব্রা", "🦓", "Z for Zebra", "en-US", "Z, for Zebra!", Color(0xFF595957))
    )

    val banglaAlphabet: List<AlphabetLessonItem> = listOf(
        // স্বরবর্ণ (Vowels)
        AlphabetLessonItem("অ", "স্বরবর্ণ ১", "অজগর", "Python", "🐍", "অ-তে অজগর", "bn-BD", "অ, অ-তে অজগর", Color(0xFFCC785C)),
        AlphabetLessonItem("আ", "স্বরবর্ণ ২", "আম", "Mango", "🥭", "আ-তে আম", "bn-BD", "আ, আ-তে আম, মিষ্টি আম!", Color(0xFFE8A55A)),
        AlphabetLessonItem("ই", "স্বরবর্ণ ৩", "ইলিশ", "Hilsa Fish", "🐟", "ই-তে ইলিশ", "bn-BD", "ই, ই-তে ইলিশ মাছ", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ঈ", "স্বরবর্ণ ৪", "ঈগল", "Eagle", "🦅", "ঈ-তে ঈগল", "bn-BD", "ঈ, ঈ-তে ঈগল পাখি", Color(0xFF6B8EAE)),
        AlphabetLessonItem("উ", "স্বরবর্ণ ৫", "উট", "Camel", "🐪", "উ-তে উট", "bn-BD", "উ, উ-তে উট চলে মরুভূমিতে", Color(0xFFD99543)),
        AlphabetLessonItem("ঊ", "স্বরবর্ণ ৬", "ঊষা", "Dawn", "🌅", "ঊ-তে ঊষা", "bn-BD", "ঊ, ঊ-তে ঊষা", Color(0xFFE49AB0)),
        AlphabetLessonItem("ঋ", "স্বরবর্ণ ৭", "ঋতু", "Season", "🌸", "ঋ-তে ঋতু", "bn-BD", "ঋ, ঋ-তে ঋতু", Color(0xFF9C89B8)),
        AlphabetLessonItem("এ", "স্বরবর্ণ ৮", "একতারা", "Ektara", "🪕", "এ-তে একতারা", "bn-BD", "এ, এ-তে একতারা", Color(0xFFA67C52)),
        AlphabetLessonItem("ঐ", "স্বরবর্ণ ৯", "ঐরাবত", "Elephant", "🐘", "ঐ-তে ঐরাবত", "bn-BD", "ঐ, ঐ-তে ঐরাবত", Color(0xFF6B9AC4)),
        AlphabetLessonItem("ও", "স্বরবর্ণ ১০", "ওল", "Yam", "🥔", "ও-তে ওল", "bn-BD", "ও, ও-তে ওল", Color(0xFF5DB872)),
        AlphabetLessonItem("ঔ", "স্বরবর্ণ ১১", "ঔষধ", "Medicine", "🌿", "ঔ-তে ঔষধ", "bn-BD", "ঔ, ঔ-তে ঔষধ", Color(0xFF5DB8A6)),
        // ব্যঞ্জনবর্ণ (Core Consonants for age 5 beginner progression)
        AlphabetLessonItem("ক", "ব্যঞ্জনবর্ণ", "কলম", "Pen", "✏️", "ক-তে কলম", "bn-BD", "ক, ক-তে কলম", Color(0xFFCC785C)),
        AlphabetLessonItem("খ", "ব্যঞ্জনবর্ণ", "খরগোশ", "Rabbit", "🐰", "খ-তে খরগোশ", "bn-BD", "খ, খ-তে খরগোশ", Color(0xFFE49AB0)),
        AlphabetLessonItem("গ", "ব্যঞ্জনবর্ণ", "গরু", "Cow", "🐄", "গ-তে গরু", "bn-BD", "গ, গ-তে গরু", Color(0xFF5DB872)),
        AlphabetLessonItem("ঘ", "ব্যঞ্জনবর্ণ", "ঘুড়ি", "Kite", "🪁", "ঘ-তে ঘুড়ি", "bn-BD", "ঘ, ঘ-তে ঘুড়ি উড়ে আকাশে", Color(0xFF6B9AC4)),
        AlphabetLessonItem("ঙ", "ব্যঞ্জনবর্ণ", "ব্যাঙ", "Frog", "🐸", "ঙ-তে ব্যাঙ", "bn-BD", "ঙ, ঙ-তে ব্যাঙ", Color(0xFF5DB872)),
        AlphabetLessonItem("চ", "ব্যঞ্জনবর্ণ", "চাঁদ", "Moon", "🌙", "চ-তে চাঁদ", "bn-BD", "চ, চ-তে চাঁদ মামা", Color(0xFFE8A55A)),
        AlphabetLessonItem("ছ", "ব্যঞ্জনবর্ণ", "ছাতা", "Umbrella", "☂️", "ছ-তে ছাতা", "bn-BD", "ছ, ছ-তে ছাতা", Color(0xFF9C89B8)),
        AlphabetLessonItem("জ", "ব্যঞ্জনবর্ণ", "জাহাজ", "Ship", "🚢", "জ-তে জাহাজ", "bn-BD", "জ, জ-তে জাহাজ", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ঝ", "ব্যঞ্জনবর্ণ", "ঝিনুক", "Shell", "🐚", "ঝ-তে ঝিনুক", "bn-BD", "ঝ, ঝ-তে ঝিনুক", Color(0xFFE49AB0)),
        AlphabetLessonItem("ট", "ব্যঞ্জনবর্ণ", "টিয়া", "Parrot", "🦜", "ট-তে টিয়া পাখি", "bn-BD", "ট, ট-তে টিয়া পাখি", Color(0xFF5DB872)),
        AlphabetLessonItem("ত", "ব্যঞ্জনবর্ণ", "তারা", "Star", "⭐", "ত-তে তারা", "bn-BD", "ত, ত-তে তারা জ্বলে আকাশে", Color(0xFFE8A55A)),
        AlphabetLessonItem("ন", "ব্যঞ্জনবর্ণ", "নৌকা", "Boat", "⛵", "ন-তে নৌকা", "bn-BD", "ন, ন-তে নৌকা", Color(0xFF6B9AC4)),
        AlphabetLessonItem("প", "ব্যঞ্জনবর্ণ", "পাখি", "Bird", "🐦", "প-তে পাখি", "bn-BD", "প, প-তে পাখি", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ফ", "ব্যঞ্জনবর্ণ", "ফুল", "Flower", "🌺", "ফ-তে ফুল", "bn-BD", "ফ, ফ-তে সুন্দর ফুল", Color(0xFFCC785C)),
        AlphabetLessonItem("ব", "ব্যঞ্জনবর্ণ", "বই", "Book", "📖", "ব-তে বই", "bn-BD", "ব, ব-তে বই", Color(0xFF8F77B5)),
        AlphabetLessonItem("ম", "ব্যঞ্জনবর্ণ", "মা", "Mother", "❤️", "ম-তে মা", "bn-BD", "ম, ম-তে মা", Color(0xFFD64545)),
        AlphabetLessonItem("স", "ব্যঞ্জনবর্ণ", "সূর্য", "Sun", "☀️", "স-তে সূর্য", "bn-BD", "স, স-তে সূর্য", Color(0xFFE8A55A)),
        AlphabetLessonItem("হ", "ব্যঞ্জনবর্ণ", "হাতি", "Elephant", "🐘", "হ-তে হাতি", "bn-BD", "হ, হ-তে হাতি", Color(0xFF6B8EAE))
    )

    val arabicAlphabet: List<AlphabetLessonItem> = listOf(
        AlphabetLessonItem("أ", "Alif • আলিফ", "أسد", "Lion • সিংহ", "🦁", "Alif - Asad", "ar-SA", "أَلِف، أَسَد", Color(0xFFCC785C)),
        AlphabetLessonItem("ب", "Ba • বা", "بطة", "Duck • হাঁস", "🦆", "Ba - Battah", "ar-SA", "بَاء، بَطَّة", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ت", "Ta • তা", "تفاحة", "Apple • আপেল", "🍎", "Ta - Tuffahah", "ar-SA", "تَاء، تُفَّاحَة", Color(0xFFD64545)),
        AlphabetLessonItem("ث", "Tha • ছা", "ثعلب", "Fox • শিয়াল", "🦊", "Tha - Tha'lab", "ar-SA", "ثَاء، ثَعْلَب", Color(0xFFE8A55A)),
        AlphabetLessonItem("ج", "Jeem • জীম", "جمل", "Camel • উট", "🐪", "Jeem - Jamal", "ar-SA", "جِيم، جَمَل", Color(0xFFD99543)),
        AlphabetLessonItem("ح", "Ha • হা", "حصان", "Horse • ঘোড়া", "🐴", "Ha - Hisan", "ar-SA", "حَاء، حِصَان", Color(0xFFA67C52)),
        AlphabetLessonItem("خ", "Kha • খা", "خروف", "Sheep • ভেড়া", "🐑", "Kha - Kharoof", "ar-SA", "خَاء، خَرُوف", Color(0xFF6B9AC4)),
        AlphabetLessonItem("د", "Dal • দাল", "دب", "Bear • ভাল্লুক", "🐻", "Dal - Dubb", "ar-SA", "دَال، دُبّ", Color(0xFF8C6D53)),
        AlphabetLessonItem("ذ", "Dhal • জাল", "ذرة", "Corn • ভুট্টা", "🌽", "Dhal - Dhurah", "ar-SA", "ذَال، ذُرَة", Color(0xFFE8A55A)),
        AlphabetLessonItem("ر", "Ra • রা", "رمان", "Pomegranate • ডালিম", "🍎", "Ra - Rumman", "ar-SA", "رَاء، رُمَّان", Color(0xFFCC785C)),
        AlphabetLessonItem("ز", "Zay • যা", "زرافة", "Giraffe • জিরাফ", "🦒", "Zay - Zarafah", "ar-SA", "زَاي، زَرَافَة", Color(0xFFD9A03B)),
        AlphabetLessonItem("س", "Seen • সীন", "سمكة", "Fish • মাছ", "🐟", "Seen - Samakah", "ar-SA", "سِين، سَمَكَة", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ش", "Sheen • শীন", "شمس", "Sun • সূর্য", "☀️", "Sheen - Shams", "ar-SA", "شِين، شَمْس", Color(0xFFE8A55A)),
        AlphabetLessonItem("ص", "Sad • সোয়াদ", "صقر", "Falcon • বাজপাখি", "🦅", "Sad - Saqr", "ar-SA", "صَاد، صَقْر", Color(0xFF6B8EAE)),
        AlphabetLessonItem("ض", "Dad • দোয়াদ", "ضفدع", "Frog • ব্যাঙ", "🐸", "Dad - Difda'", "ar-SA", "ضَاد، ضِفْدَع", Color(0xFF5DB872)),
        AlphabetLessonItem("ط", "Taa • তোয়া", "طائرة", "Airplane • বিমান", "✈️", "Taa - Ta'irah", "ar-SA", "طَاء، طَائِرَة", Color(0xFF6B9AC4)),
        AlphabetLessonItem("ظ", "Dhaa • যোয়া", "ظرف", "Envelope • খাম", "✉️", "Dhaa - Dharf", "ar-SA", "ظَاء، ظَرْف", Color(0xFF9C89B8)),
        AlphabetLessonItem("ع", "Ayn • আইন", "عصفور", "Bird • পাখি", "🐦", "Ayn - Usfoor", "ar-SA", "عَيْن، عُصْفُور", Color(0xFF5DB8A6)),
        AlphabetLessonItem("غ", "Ghayn • গাইন", "غيمة", "Cloud • মেঘ", "☁️", "Ghayn - Ghaymah", "ar-SA", "غَيْن، غَيْمَة", Color(0xFF7B9BB8)),
        AlphabetLessonItem("ف", "Fa • ফা", "فيل", "Elephant • হাতি", "🐘", "Fa - Feel", "ar-SA", "فَاء، فِيل", Color(0xFF8F77B5)),
        AlphabetLessonItem("ق", "Qaf • ক্বফ", "قمر", "Moon • চাঁদ", "🌙", "Qaf - Qamar", "ar-SA", "قَاف، قَمَر", Color(0xFFE8A55A)),
        AlphabetLessonItem("ك", "Kaf • কাফ", "كتاب", "Book • বই", "📖", "Kaf - Kitab", "ar-SA", "كَاف، كِتَاب", Color(0xFFCC785C)),
        AlphabetLessonItem("ل", "Lam • লাম", "ليمون", "Lemon • লেবু", "🍋", "Lam - Laymoon", "ar-SA", "لَام، لَيْمُون", Color(0xFF5DB872)),
        AlphabetLessonItem("م", "Meem • মীম", "موز", "Banana • কলা", "🍌", "Meem - Mawz", "ar-SA", "مِيم، مَوْز", Color(0xFFE8A55A)),
        AlphabetLessonItem("ن", "Noon • নূন", "نجمة", "Star • তারা", "⭐", "Noon - Najmah", "ar-SA", "نُون، نَجْمَة", Color(0xFFD4A017)),
        AlphabetLessonItem("ه", "Ha • হা", "هدية", "Gift • উপহার", "🎁", "Ha - Hadiyyah", "ar-SA", "هَاء، هَدِيَّة", Color(0xFFE49AB0)),
        AlphabetLessonItem("و", "Waw • ওয়াও", "وردة", "Rose • গোলাপ", "🌹", "Waw - Wardah", "ar-SA", "وَاو، وَرْدَة", Color(0xFFD64545)),
        AlphabetLessonItem("ي", "Ya • ইয়া", "يد", "Hand • হাত", "✋", "Ya - Yad (Yusuf!)", "ar-SA", "يَاء، يُوسُف", Color(0xFFCC785C))
    )

    val numbersList: List<NumberLessonItem> = listOf(
        NumberLessonItem(1, "One", "এক", "১", "١", "🍎", Color(0xFFCC785C)),
        NumberLessonItem(2, "Two", "দুই", "২", "٢", "⭐", Color(0xFFE8A55A)),
        NumberLessonItem(3, "Three", "তিন", "৩", "٣", "🎈", Color(0xFF5DB8A6)),
        NumberLessonItem(4, "Four", "চার", "৪", "٤", "🦋", Color(0xFF6B9AC4)),
        NumberLessonItem(5, "Five", "পাঁচ", "৫", "٥", "🍓", Color(0xFFE49AB0)),
        NumberLessonItem(6, "Six", "ছয়", "৬", "٦", "🌻", Color(0xFFD9A03B)),
        NumberLessonItem(7, "Seven", "সাত", "৭", "٧", "🌈", Color(0xFF9C89B8)),
        NumberLessonItem(8, "Eight", "আট", "৮", "٨", "🚗", Color(0xFF5DB872)),
        NumberLessonItem(9, "Nine", "নয়", "৯", "٩", "🐝", Color(0xFFE8A55A)),
        NumberLessonItem(10, "Ten", "দশ", "১০", "١٠", "🌟", Color(0xFFCC785C)),
        NumberLessonItem(11, "Eleven", "এগারো", "১১", "١١", "🍪", Color(0xFFA67C52)),
        NumberLessonItem(12, "Twelve", "বারো", "১২", "١٢", "🎈", Color(0xFF5DB8A6)),
        NumberLessonItem(13, "Thirteen", "তেরো", "১৩", "١٣", "🍒", Color(0xFFD64545)),
        NumberLessonItem(14, "Fourteen", "চৌদ্দ", "১৪", "١٤", "🌼", Color(0xFFE8A55A)),
        NumberLessonItem(15, "Fifteen", "পনেরো", "১৫", "١٥", "🐟", Color(0xFF6B9AC4)),
        NumberLessonItem(16, "Sixteen", "ষোলো", "১৬", "١٦", "🍇", Color(0xFF9C89B8)),
        NumberLessonItem(17, "Seventeen", "সতেরো", "১৭", "١٧", "🍀", Color(0xFF5DB872)),
        NumberLessonItem(18, "Eighteen", "আঠারো", "১৮", "١٨", "🍊", Color(0xFFE58A4A)),
        NumberLessonItem(19, "Nineteen", "উনিশ", "১৯", "١٩", "🌙", Color(0xFF6B8EAE)),
        NumberLessonItem(20, "Twenty", "বিশ", "২০", "٢٠", "🏆", Color(0xFFCC785C))
    )

    val colorLessons: List<ColorLessonItem> = listOf(
        ColorLessonItem("Red", "লাল", "أحمر", Color(0xFFD9534F), "🍎", "Red like a sweet apple!"),
        ColorLessonItem("Blue", "নীল", "أزرق", Color(0xFF4A89C7), "🐳", "Blue like the peaceful sky!"),
        ColorLessonItem("Yellow", "হলুদ", "أصفر", Color(0xFFE8B948), "☀️", "Yellow like the warm sunshine!"),
        ColorLessonItem("Green", "সবুজ", "أخضر", Color(0xFF5DB872), "🍃", "Green like soft garden leaves!"),
        ColorLessonItem("Orange", "কমলা", "برتقالي", Color(0xFFE58A4A), "🍊", "Orange like a juicy orange!"),
        ColorLessonItem("Purple", "বেগুনি", "بنفسجي", Color(0xFF9174B8), "🍇", "Purple like yummy grapes!"),
        ColorLessonItem("Pink", "গোলাপি", "وردي", Color(0xFFE492AC), "🌸", "Pink like a blooming lotus!"),
        ColorLessonItem("Teal", "ফিরোজা", "فيروزي", Color(0xFF5DB8A6), "🦚", "Teal like peacock feathers!"),
        ColorLessonItem("Brown", "বাদামি", "بني", Color(0xFF9C7250), "🐻", "Brown like a cuddly bear!"),
        ColorLessonItem("Coral", "প্রবাল", "مرجاني", Color(0xFFCC785C), "🐚", "Warm coral like ocean shells!"),
        ColorLessonItem("White", "সাদা", "أبيض", Color(0xFFF5F3EE), "☁️", "White like fluffy clouds!"),
        ColorLessonItem("Black", "কালো", "أسود", Color(0xFF282725), "🐼", "Black like a friendly panda!")
    )

    val rhymesAndSongs: List<RhymeSongItem> = listOf(
        RhymeSongItem(
            id = "bn_chand_mama",
            title = "আয় আয় চাঁদ মামা",
            subtitle = "Bangla Classic Rhyme • চাঁদ মামা",
            language = SongLanguage.BANGLA,
            lines = listOf(
                "আয় আয় চাঁদ মামা, টিপ দিয়ে যা,",
                "চাঁদের কপালে চাঁদ টিপ দিয়ে যা।",
                "ধান ভানলে কুঁড়ো দেবো, মাছ কাটলে মুড়ো দেবো,",
                "কালো গাইয়ের দুধ দেবো, দুধ খাবার বাটি দেবো,",
                "ইউসুফ সোনার কপালে চাঁদ টিপ দিয়ে যা!"
            ),
            melodyNotesHz = listOf(523.25, 587.33, 659.25, 587.33, 523.25, 440.0, 523.25, 659.25),
            tempoMs = 460L,
            accentColor = CoralPrimary,
            emoji = "🌙"
        ),
        RhymeSongItem(
            id = "bn_ata_gache",
            title = "আতা গাছে তোতা পাখি",
            subtitle = "Bangla Joyful Poem • তোতা পাখি",
            language = SongLanguage.BANGLA,
            lines = listOf(
                "আতা গাছে তোতা পাখি,",
                "ডালিম গাছে মউ।",
                "এত ডাকি তবু কথা,",
                "কও না কেন বউ?"
            ),
            melodyNotesHz = listOf(440.0, 493.88, 523.25, 587.33, 523.25, 493.88, 440.0, 392.0),
            tempoMs = 420L,
            accentColor = SuccessGreen,
            emoji = "🦜"
        ),
        RhymeSongItem(
            id = "bn_noton_paira",
            title = "নোটন নোটন পায়রাগুলো",
            subtitle = "Bangla Traditional Song • পায়রা",
            language = SongLanguage.BANGLA,
            lines = listOf(
                "নোটন নোটন পায়রাগুলো ঝোঁটন বেঁধেছে,",
                "বড় সাহেবের বিবিগুলো নাইতে এসেছে।",
                "দুই পাড়ে দুই রুই কাতলা ভেসে উঠেছে,",
                "দাদার হাতে কলম ছিল ছুঁড়ে মেরেছে!"
            ),
            melodyNotesHz = listOf(523.25, 659.25, 587.33, 659.25, 783.99, 659.25, 587.33, 523.25),
            tempoMs = 430L,
            accentColor = AccentTeal,
            emoji = "🕊️"
        ),
        RhymeSongItem(
            id = "en_twinkle",
            title = "Twinkle Twinkle Little Star",
            subtitle = "English Lullaby & Rhyme",
            language = SongLanguage.ENGLISH,
            lines = listOf(
                "Twinkle, twinkle, little star,",
                "How I wonder what you are!",
                "Up above the world so high,",
                "Like a diamond in the sky.",
                "Shining bright for Yusuf tonight!"
            ),
            melodyNotesHz = listOf(523.25, 523.25, 783.99, 783.99, 880.0, 880.0, 783.99, 698.46, 698.46, 659.25, 659.25, 587.33, 587.33, 523.25),
            tempoMs = 450L,
            accentColor = AccentAmber,
            emoji = "⭐"
        ),
        RhymeSongItem(
            id = "en_abc_song",
            title = "The Happy ABC Song",
            subtitle = "English Alphabet Melody",
            language = SongLanguage.ENGLISH,
            lines = listOf(
                "A, B, C, D, E, F, G,",
                "H, I, J, K, L, M, N, O, P,",
                "Q, R, S, T, U, V,",
                "W, X, Y and Z!",
                "Now Yusuf knows his A, B, C — next time won't you sing with me!"
            ),
            melodyNotesHz = listOf(523.25, 523.25, 783.99, 783.99, 880.0, 880.0, 783.99, 698.46, 659.25, 587.33, 523.25),
            tempoMs = 400L,
            accentColor = CoralPrimary,
            emoji = "🔤"
        ),
        RhymeSongItem(
            id = "ar_alif_ba_ta",
            title = "أنشودة الحروف • Alif Ba Ta",
            subtitle = "Arabic Alphabet Kids Song",
            language = SongLanguage.ARABIC,
            lines = listOf(
                "ألف، باء، تاء، ثاء",
                "جيم، حاء، خاء، دال",
                "ذال، راء، زاي، سين، شين",
                "هيا نتعلم يا يوسف الجميل!"
            ),
            melodyNotesHz = listOf(440.0, 523.25, 587.33, 659.25, 587.33, 523.25, 493.88, 440.0),
            tempoMs = 470L,
            accentColor = AccentTeal,
            emoji = "🕌"
        ),
        RhymeSongItem(
            id = "ar_qamar",
            title = "يا قمر السماء • Little Moon",
            subtitle = "Arabic Bedtime Poem",
            language = SongLanguage.ARABIC,
            lines = listOf(
                "يا قمر السماء يا جميل،",
                "نورك يضيء في الليل الطويل.",
                "النجم يلمع فوقنا بسكون،",
                "أحلام سعيدة يا يوسف الحنون!"
            ),
            melodyNotesHz = listOf(392.0, 440.0, 523.25, 587.33, 523.25, 440.0, 392.0),
            tempoMs = 520L,
            accentColor = Color(0xFF9C89B8),
            emoji = "✨"
        )
    )

    val spiderHeroSkins: List<SpiderHeroSkin> = listOf(
        SpiderHeroSkin(
            id = "classic_red",
            name = "Classic Web-Hero",
            banglaName = "ক্লাসিক স্পাইডি",
            requiredStars = 0,
            suitPrimary = SpideyRed,
            suitSecondary = SpideyBlue,
            eyeGlow = Color.White,
            webColor = Color(0xFFEFE9DE),
            tagline = "Yusuf's favorite red & blue buddy!"
        ),
        SpiderHeroSkin(
            id = "pastel_star",
            name = "Pastel Star Suit",
            banglaName = "প্যাস্টেল তারা স্যুট",
            requiredStars = 30,
            suitPrimary = CoralPrimary,
            suitSecondary = AccentTeal,
            eyeGlow = Color(0xFFFCF0D4),
            webColor = Color(0xFFFFFFFF),
            tagline = "Warm coral & calming mint edition"
        ),
        SpiderHeroSkin(
            id = "stealth_night",
            name = "Night Stealth Suit",
            banglaName = "রাতের স্টেলথ স্যুট",
            requiredStars = 60,
            suitPrimary = SpideyStealth,
            suitSecondary = Color(0xFF141413),
            eyeGlow = AccentAmber,
            webColor = AccentAmber,
            tagline = "Glows softly in Night Dark Mode"
        ),
        SpiderHeroSkin(
            id = "golden_solar",
            name = "Solar Gold Suit",
            banglaName = "সোনালি সুপার স্যুট",
            requiredStars = 100,
            suitPrimary = SpideyGold,
            suitSecondary = Color(0xFFA9583E),
            eyeGlow = Color(0xFFFFFFFF),
            webColor = Color(0xFFFFF3C4),
            tagline = "Unlocked by super quiz champions!"
        ),
        SpiderHeroSkin(
            id = "cyber_teal",
            name = "Futuristic Cyber Suit",
            banglaName = "ফিউচার সাইবার স্যুট",
            requiredStars = 160,
            suitPrimary = SpideyCyberCyan,
            suitSecondary = Color(0xFF1B3B4B),
            eyeGlow = Color(0xFFE0FFF9),
            webColor = Color(0xFF8FF7E7),
            tagline = "Ultimate AI Genius Hero suit!"
        )
    )

    val offlineIqPuzzles: List<IqPuzzleItem> = listOf(
        IqPuzzleItem(
            id = "iq_1",
            level = 1,
            promptEnglish = "Which picture comes next in the pattern?",
            promptBangla = "ইউসুফ, এরপর কোন ছবিটি বসবে বলো তো?",
            sequence = listOf("🍎", "⭐", "🍎", "?"),
            options = listOf("⭐", "🚗", "🐘"),
            correctIndex = 0,
            explanation = "Apple, Star, Apple, Star! Great pattern spotting, Yusuf!"
        ),
        IqPuzzleItem(
            id = "iq_2",
            level = 1,
            promptEnglish = "Find the missing buddy in the line!",
            promptBangla = "লাইনের পরের বন্ধুটি খুঁজে বের করো!",
            sequence = listOf("🦋", "🌸", "🦋", "?"),
            options = listOf("🐟", "🌸", "🌙"),
            correctIndex = 1,
            explanation = "Butterfly and Flower take turns! Wonderful job!"
        ),
        IqPuzzleItem(
            id = "iq_3",
            level = 2,
            promptEnglish = "Count carefully! Which number comes next?",
            promptBangla = "গুনে বলো তো, এরপর কোন সংখ্যাটি আসবে?",
            sequence = listOf("1", "2", "3", "?"),
            options = listOf("5", "4", "1"),
            correctIndex = 1,
            explanation = "One, two, three, FOUR! You are a counting star!"
        ),
        IqPuzzleItem(
            id = "iq_4",
            level = 2,
            promptEnglish = "Which one is the odd one out (not a fruit)?",
            promptBangla = "কোনটি ফল নয়, আলাদা কোনটি?",
            sequence = listOf("🍎", "🥭", "🍌", "🚗"),
            options = listOf("🚗", "🍎", "🍌"),
            correctIndex = 0,
            explanation = "The car zooms on roads while the others are yummy fruits!"
        ),
        IqPuzzleItem(
            id = "iq_5",
            level = 3,
            promptEnglish = "Complete the 3-step sky pattern!",
            promptBangla = "আকাশের ৩ ধাপের প্যাটার্ন সম্পূর্ণ করো!",
            sequence = listOf("☀️", "🌙", "⭐", "☀️", "?"),
            options = listOf("⭐", "🌙", "🍎"),
            correctIndex = 1,
            explanation = "Sun, Moon, Star, Sun, MOON! Super smart thinking!"
        ),
        IqPuzzleItem(
            id = "iq_6",
            level = 3,
            promptEnglish = "How many stars are shining here: ⭐⭐ + ⭐ = ?",
            promptBangla = "এখানে মোট কয়টি তারা আছে: ⭐⭐ + ⭐ = ?",
            sequence = listOf("⭐", "⭐", "+", "⭐", "="),
            options = listOf("2", "3", "4"),
            correctIndex = 1,
            explanation = "Two stars plus one star equals THREE stars!"
        ),
        IqPuzzleItem(
            id = "iq_7",
            level = 4,
            promptEnglish = "Match the Bangla number order!",
            promptBangla = "বাংলা সংখ্যার পরের সংখ্যাটি কী হবে?",
            sequence = listOf("১", "২", "৩", "৪", "?"),
            options = listOf("৫", "৭", "২"),
            correctIndex = 0,
            explanation = "এক, দুই, তিন, চার, পাঁচ (৫)! সাবাশ ইউসুফ!"
        ),
        IqPuzzleItem(
            id = "iq_8",
            level = 4,
            promptEnglish = "Which animal swims in the water?",
            promptBangla = "কোন প্রাণীটি পানিতে সাঁতার কাটে?",
            sequence = listOf("🌊", "💧", "?"),
            options = listOf("🦁", "🐟", "🦅"),
            correctIndex = 1,
            explanation = "Fish swim happily in cool blue water!"
        )
    )

    fun generateQuizQuestions(count: Int = 6): List<QuizQuestionItem> {
        val pool = mutableListOf<QuizQuestionItem>()

        // English letter questions
        englishAlphabet.shuffled().take(2).forEach { target ->
            val distractors = englishAlphabet.filter { it.symbol != target.symbol }.shuffled().take(2)
            val all = (listOf(target) + distractors).shuffled()
            pool.add(
                QuizQuestionItem(
                    category = LearningCategory.ENGLISH,
                    promptEnglish = "Tap the letter for ${target.word} ${target.emoji}",
                    promptBangla = "${target.wordMeaning} (${target.word}) কোন ইংরেজি অক্ষর দিয়ে শুরু হয়?",
                    spokenPrompt = "Yusuf, which letter is for ${target.word}?",
                    spokenLocale = "en-US",
                    displayClue = "${target.emoji} ${target.word}",
                    options = all.map { it.symbol },
                    correctIndex = all.indexOf(target)
                )
            )
        }

        // Bangla letter questions
        banglaAlphabet.shuffled().take(2).forEach { target ->
            val distractors = banglaAlphabet.filter { it.symbol != target.symbol }.shuffled().take(2)
            val all = (listOf(target) + distractors).shuffled()
            pool.add(
                QuizQuestionItem(
                    category = LearningCategory.BANGLA,
                    promptEnglish = "Find the Bangla letter for ${target.word} ${target.emoji}",
                    promptBangla = "ইউসুফ, ${target.word} ${target.emoji} কোন বর্ণ দিয়ে হয়?",
                    spokenPrompt = "ইউসুফ, ${target.word} কোন বর্ণ দিয়ে হয়?",
                    spokenLocale = "bn-BD",
                    displayClue = "${target.emoji} ${target.word}",
                    options = all.map { it.symbol },
                    correctIndex = all.indexOf(target)
                )
            )
        }

        // Arabic letter question
        arabicAlphabet.shuffled().take(1).forEach { target ->
            val distractors = arabicAlphabet.filter { it.symbol != target.symbol }.shuffled().take(2)
            val all = (listOf(target) + distractors).shuffled()
            pool.add(
                QuizQuestionItem(
                    category = LearningCategory.ARABIC,
                    promptEnglish = "Tap Arabic letter ${target.secondaryLabel} ${target.emoji}",
                    promptBangla = "আরবি হরফ ${target.secondaryLabel} কোনটি?",
                    spokenPrompt = target.speechText,
                    spokenLocale = "ar-SA",
                    displayClue = "${target.emoji} ${target.secondaryLabel}",
                    options = all.map { it.symbol },
                    correctIndex = all.indexOf(target)
                )
            )
        }

        // Numbers or Color question
        val numberTarget = numbersList.take(10).random()
        val numDistractors = numbersList.take(10).filter { it.number != numberTarget.number }.shuffled().take(2)
        val numAll = (listOf(numberTarget) + numDistractors).shuffled()
        pool.add(
            QuizQuestionItem(
                category = LearningCategory.NUMBERS,
                promptEnglish = "Count the ${numberTarget.countEmoji}! How many?",
                promptBangla = "গুনে বলো তো কয়টি ${numberTarget.countEmoji} আছে?",
                spokenPrompt = "Yusuf, count how many! ${numberTarget.wordEnglish}!",
                spokenLocale = "en-US",
                displayClue = numberTarget.countEmoji.repeat(numberTarget.number.coerceAtMost(8)),
                options = numAll.map { "${it.number} (${it.banglaDigit})" },
                correctIndex = numAll.indexOf(numberTarget)
            )
        )

        val colorTarget = colorLessons.take(8).random()
        val colorDistractors = colorLessons.take(8).filter { it.nameEnglish != colorTarget.nameEnglish }.shuffled().take(2)
        val colorAll = (listOf(colorTarget) + colorDistractors).shuffled()
        pool.add(
            QuizQuestionItem(
                category = LearningCategory.COLORS,
                promptEnglish = "Which color is ${colorTarget.nameBangla} (${colorTarget.nameEnglish})?",
                promptBangla = "${colorTarget.nameBangla} রঙটি কোনটি?",
                spokenPrompt = "ইউসুফ, ${colorTarget.nameBangla} রং কোনটি?",
                spokenLocale = "bn-BD",
                displayClue = "${colorTarget.objectEmoji} ${colorTarget.nameBangla}",
                options = colorAll.map { "${it.nameEnglish} • ${it.nameBangla}" },
                correctIndex = colorAll.indexOf(colorTarget)
            )
        )

        return pool.shuffled().take(count)
    }
}
