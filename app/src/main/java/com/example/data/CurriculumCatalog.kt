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
        // ১১টি স্বরবর্ণ (All 11 Vowels)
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
        // ৩৯টি ব্যঞ্জনবর্ণ (Complete 39 Consonants)
        AlphabetLessonItem("ক", "ব্যঞ্জনবর্ণ ১", "কলম", "Pen", "✏️", "ক-তে কলম", "bn-BD", "ক, ক-তে কলম", Color(0xFFCC785C)),
        AlphabetLessonItem("খ", "ব্যঞ্জনবর্ণ ২", "খরগোশ", "Rabbit", "🐰", "খ-তে খরগোশ", "bn-BD", "খ, খ-তে খরগোশ", Color(0xFFE49AB0)),
        AlphabetLessonItem("গ", "ব্যঞ্জনবর্ণ ৩", "গরু", "Cow", "🐄", "গ-তে গরু", "bn-BD", "গ, গ-তে গরু", Color(0xFF5DB872)),
        AlphabetLessonItem("ঘ", "ব্যঞ্জনবর্ণ ৪", "ঘুড়ি", "Kite", "🪁", "ঘ-তে ঘুড়ি", "bn-BD", "ঘ, ঘ-তে ঘুড়ি উড়ে আকাশে", Color(0xFF6B9AC4)),
        AlphabetLessonItem("ঙ", "ব্যঞ্জনবর্ণ ৫", "ব্যাঙ", "Frog", "🐸", "ঙ-তে ব্যাঙ", "bn-BD", "ঙ, ঙ-তে ব্যাঙ ডাকে ঘ্যাঙর ঘ্যাঙ", Color(0xFF5DB872)),
        AlphabetLessonItem("চ", "ব্যঞ্জনবর্ণ ৬", "চাঁদ", "Moon", "🌙", "চ-তে চাঁদ", "bn-BD", "চ, চ-তে চাঁদ মামা", Color(0xFFE8A55A)),
        AlphabetLessonItem("ছ", "ব্যঞ্জনবর্ণ ৭", "ছাতা", "Umbrella", "☂️", "ছ-তে ছাতা", "bn-BD", "ছ, ছ-তে ছাতা", Color(0xFF9C89B8)),
        AlphabetLessonItem("জ", "ব্যঞ্জনবর্ণ ৮", "জাহাজ", "Ship", "🚢", "জ-তে জাহাজ", "bn-BD", "জ, জ-তে জাহাজ চলে সাগরে", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ঝ", "ব্যঞ্জনবর্ণ ৯", "ঝিনুক", "Shell", "🐚", "ঝ-তে ঝিনুক", "bn-BD", "ঝ, ঝ-তে ঝিনুক", Color(0xFFE49AB0)),
        AlphabetLessonItem("ঞ", "ব্যঞ্জনবর্ণ ১০", "মিঞা", "Cat Meow", "🐱", "ঞ-তে মিঞা", "bn-BD", "ঞ, ঞ-তে মিঞা বিড়াল", Color(0xFFE8A55A)),
        AlphabetLessonItem("ট", "ব্যঞ্জনবর্ণ ১১", "টিয়া", "Parrot", "🦜", "ট-তে টিয়া পাখি", "bn-BD", "ট, ট-তে টিয়া পাখি", Color(0xFF5DB872)),
        AlphabetLessonItem("ঠ", "ব্যঞ্জনবর্ণ ১২", "ঠেলাগাড়ি", "Handcart", "🛒", "ঠ-তে ঠেলাগাড়ি", "bn-BD", "ঠ, ঠ-তে ঠেলাগাড়ি", Color(0xFF6B8EAE)),
        AlphabetLessonItem("ড", "ব্যঞ্জনবর্ণ ১৩", "ডাব", "Green Coconut", "🥥", "ড-তে ডাব", "bn-BD", "ড, ড-তে মিষ্টি ডাব", Color(0xFF5DB872)),
        AlphabetLessonItem("ঢ", "ব্যঞ্জনবর্ণ ১৪", "ঢাক", "Drum", "🥁", "ঢ-তে ঢাক", "bn-BD", "ঢ, ঢ-তে ঢাক বাজে ঢুম ঢুম", Color(0xFFCC785C)),
        AlphabetLessonItem("ণ", "ব্যঞ্জনবর্ণ ১৫", "হরিণ", "Deer", "🦌", "ণ-তে হরিণ", "bn-BD", "ণ, ণ-তে সুন্দর হরিণ", Color(0xFFD99543)),
        AlphabetLessonItem("ত", "ব্যঞ্জনবর্ণ ১৬", "তারা", "Star", "⭐", "ত-তে তারা", "bn-BD", "ত, ত-তে তারা জ্বলে আকাশে", Color(0xFFE8A55A)),
        AlphabetLessonItem("থ", "ব্যঞ্জনবর্ণ ১৭", "থালা", "Plate", "🍽️", "থ-তে থালা", "bn-BD", "থ, থ-তে ভাতের থালা", Color(0xFF6B9AC4)),
        AlphabetLessonItem("দ", "ব্যঞ্জনবর্ণ ১৮", "দোয়েল", "Magpie Robin", "🐦", "দ-তে দোয়েল", "bn-BD", "দ, দ-তে দোয়েল পাখি গান গায়", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ধ", "ব্যঞ্জনবর্ণ ১৯", "ধান", "Paddy", "🌾", "ধ-তে ধান", "bn-BD", "ধ, ধ-তে সোনালি ধান", Color(0xFFD9A03B)),
        AlphabetLessonItem("ন", "ব্যঞ্জনবর্ণ ২০", "নৌকা", "Boat", "⛵", "ন-তে নৌকা", "bn-BD", "ন, ন-তে নৌকা চলে নদীতে", Color(0xFF6B9AC4)),
        AlphabetLessonItem("প", "ব্যঞ্জনবর্ণ ২১", "পাখি", "Bird", "🐤", "প-তে পাখি", "bn-BD", "প, প-তে পাখি উড়ে যায়", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ফ", "ব্যঞ্জনবর্ণ ২২", "ফুল", "Flower", "🌺", "ফ-তে ফুল", "bn-BD", "ফ, ফ-তে সুন্দর ফুল", Color(0xFFCC785C)),
        AlphabetLessonItem("ব", "ব্যঞ্জনবর্ণ ২৩", "বই", "Book", "📖", "ব-তে বই", "bn-BD", "ব, ব-তে গল্পের বই", Color(0xFF8F77B5)),
        AlphabetLessonItem("ভ", "ব্যঞ্জনবর্ণ ২৪", "ভাল্লুক", "Bear", "🐻", "ভ-তে ভাল্লুক", "bn-BD", "ভ, ভ-তে মিষ্টি ভাল্লুক", Color(0xFFA67C52)),
        AlphabetLessonItem("ম", "ব্যঞ্জনবর্ণ ২৫", "মা", "Mother", "❤️", "ম-তে মা", "bn-BD", "ম, ম-তে প্রিয় মা", Color(0xFFD64545)),
        AlphabetLessonItem("য", "ব্যঞ্জনবর্ণ ২৬", "যব", "Barley", "🌱", "য-তে যব", "bn-BD", "য, য-তে সবুজ যব", Color(0xFF5DB872)),
        AlphabetLessonItem("র", "ব্যঞ্জনবর্ণ ২৭", "রংধনু", "Rainbow", "🌈", "র-তে রংধনু", "bn-BD", "র, র-তে সাত রঙের রংধনু", Color(0xFFE58A4A)),
        AlphabetLessonItem("ল", "ব্যঞ্জনবর্ণ ২৮", "লাটিম", "Spinning Top", "🪀", "ল-তে লাটিম", "bn-BD", "ল, ল-তে লাটিম ঘোরে বনবন", Color(0xFF9C89B8)),
        AlphabetLessonItem("শ", "ব্যঞ্জনবর্ণ ২৯", "শাপলা", "Water Lily", "🪷", "শ-তে শাপলা", "bn-BD", "শ, শ-তে সাদা শাপলা ফুল", Color(0xFFE49AB0)),
        AlphabetLessonItem("ষ", "ব্যঞ্জনবর্ণ ৩০", "ষাঁড়", "Bull", "🐂", "ষ-তে ষাঁড়", "bn-BD", "ষ, ষ-তে শক্তিশালী ষাঁড়", Color(0xFFA67C52)),
        AlphabetLessonItem("স", "ব্যঞ্জনবর্ণ ৩১", "সূর্য", "Sun", "☀️", "স-তে সূর্য", "bn-BD", "স, স-তে উজ্জ্বল সূর্য", Color(0xFFE8A55A)),
        AlphabetLessonItem("হ", "ব্যঞ্জনবর্ণ ৩২", "হাতি", "Elephant", "🐘", "হ-তে হাতি", "bn-BD", "হ, হ-তে বড় হাতি", Color(0xFF6B8EAE)),
        AlphabetLessonItem("ড়", "ব্যঞ্জনবর্ণ ৩৩", "গাড়ি", "Car", "🚗", "ড়-তে গাড়ি", "bn-BD", "ড়, ড়-তে লাল গাড়ি চলে", Color(0xFFD64545)),
        AlphabetLessonItem("ঢ়", "ব্যঞ্জনবর্ণ ৩৪", "আষাঢ়", "Rainy Month", "🌧️", "ঢ়-তে আষাঢ়", "bn-BD", "ঢ়, ঢ়-তে আষাঢ় মাসে বৃষ্টি পড়ে", Color(0xFF4F8BB8)),
        AlphabetLessonItem("য়", "ব্যঞ্জনবর্ণ ৩৫", "ময়ূর", "Peacock", "🦚", "য়-তে ময়ূর", "bn-BD", "য়, য়-তে ময়ূর নাচে পেখম মেলে", Color(0xFF5DB8A6)),
        AlphabetLessonItem("ৎ", "ব্যঞ্জনবর্ণ ৩৬", "মৎস্য", "Fish", "🐠", "ৎ-তে মৎস্য", "bn-BD", "খণ্ড ত, মৎস্য সাঁতার কাটে", Color(0xFF00BBF9)),
        AlphabetLessonItem("ং", "ব্যঞ্জনবর্ণ ৩৭", "চিংড়ি", "Shrimp", "🦐", "ং-তে চিংড়ি", "bn-BD", "অনুস্বার, চিংড়ি মাছ", Color(0xFFE58A4A)),
        AlphabetLessonItem("ঃ", "ব্যঞ্জনবর্ণ ৩৮", "দুঃখ নয় হাসি", "Smile", "😊", "ঃ-তে বিসর্গ", "bn-BD", "বিসর্গ, ইউসুফ সবসময় হাসে", Color(0xFFFFD166)),
        AlphabetLessonItem("ঁ", "ব্যঞ্জনবর্ণ ৩৯", "চাঁদ", "Crescent Moon", "🌙", "ঁ-তে চন্দ্রবিন্দু", "bn-BD", "চন্দ্রবিন্দু, আকাশে হাসে চাঁদ", Color(0xFF9C89B8))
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
            id = "bn_hattima_tim",
            title = "হাট্টিমা টিম টিম",
            subtitle = "Bangla Favorite Poem • হাট্টিমা টিম টিম",
            language = SongLanguage.BANGLA,
            lines = listOf(
                "হাট্টিমা টিম টিম,",
                "তারা মাঠে পাড়ে ডিম।",
                "তাদের খাড়া দুটো শিং,",
                "তারা হাট্টিমা টিম টিম!"
            ),
            melodyNotesHz = listOf(523.25, 659.25, 783.99, 659.25, 587.33, 659.25, 523.25, 587.33),
            tempoMs = 450L,
            accentColor = Color(0xFFFF6B9D),
            emoji = "🥚"
        ),
        RhymeSongItem(
            id = "bn_aam_pata",
            title = "আম পাতা জোড়া জোড়া",
            subtitle = "Bangla Playful Rhyme • আম পাতা",
            language = SongLanguage.BANGLA,
            lines = listOf(
                "আম পাতা জোড়া জোড়া,",
                "মারব চাবুক, চড়ব ঘোড়া।",
                "ওরে বুবু সরে দাঁড়া,",
                "আসছে আমার পাগলা ঘোড়া!"
            ),
            melodyNotesHz = listOf(587.33, 659.25, 783.99, 880.0, 783.99, 659.25, 587.33, 523.25),
            tempoMs = 440L,
            accentColor = Color(0xFF06D6A0),
            emoji = "🐴"
        ),
        RhymeSongItem(
            id = "bn_tai_tai",
            title = "তাই তাই তাই, মামার বাড়ি যাই",
            subtitle = "Bangla Clap Rhyme • মামার বাড়ি",
            language = SongLanguage.BANGLA,
            lines = listOf(
                "তাই, তাই, তাই,",
                "মামার বাড়ি যাই।",
                "মামা দিলো দুধ-ভাত,",
                "পেট ভরে খাই!",
                "মামী এলো হাসিমুখে, ইউসুফকে আদর করে!"
            ),
            melodyNotesHz = listOf(523.25, 523.25, 659.25, 587.33, 659.25, 783.99, 659.25, 523.25),
            tempoMs = 460L,
            accentColor = Color(0xFFFF9F1C),
            emoji = "🏡"
        ),
        RhymeSongItem(
            id = "bn_bhor_holo",
            title = "ভোর হলো দোর খোলো",
            subtitle = "Kazi Nazrul Islam • সকালের কবিতা",
            language = SongLanguage.BANGLA,
            lines = listOf(
                "ভোর হলো, দোর খোলো,",
                "খুকুমণি ওঠো রে!",
                "ঐ ডাকে, জুঁই শাখে,",
                "ফুল-খুকি ছোটো রে!",
                "খোলো খোলো চোখ, সোনা ইউসুফ, নতুন সকাল এলো!"
            ),
            melodyNotesHz = listOf(440.0, 523.25, 587.33, 659.25, 783.99, 659.25, 587.33, 523.25),
            tempoMs = 500L,
            accentColor = Color(0xFF00BBF9),
            emoji = "🌅"
        ),
        RhymeSongItem(
            id = "en_baa_baa",
            title = "Baa, Baa, Black Sheep",
            subtitle = "English Classic Nursery Rhyme",
            language = SongLanguage.ENGLISH,
            lines = listOf(
                "Baa, baa, black sheep, have you any wool?",
                "Yes sir, yes sir, three bags full.",
                "One for the master, and one for the dame,",
                "And one for little Yusuf, who lives down the lane!"
            ),
            melodyNotesHz = listOf(523.25, 523.25, 783.99, 783.99, 880.0, 880.0, 783.99, 698.46, 659.25, 587.33, 523.25),
            tempoMs = 460L,
            accentColor = Color(0xFF9B5DE5),
            emoji = "🐑"
        ),
        RhymeSongItem(
            id = "en_johny_johny",
            title = "Johny, Johny, Yes Papa",
            subtitle = "English Fun Story Rhyme",
            language = SongLanguage.ENGLISH,
            lines = listOf(
                "Johny, Johny, yes Papa!",
                "Eating sugar? No, Papa!",
                "Telling lies? No, Papa!",
                "Open your mouth — ha, ha, ha!"
            ),
            melodyNotesHz = listOf(587.33, 659.25, 587.33, 523.25, 587.33, 659.25, 783.99, 659.25),
            tempoMs = 450L,
            accentColor = Color(0xFFFF4D6D),
            emoji = "😄"
        ),
        RhymeSongItem(
            id = "en_humpty_dumpty",
            title = "Humpty Dumpty",
            subtitle = "English Classic Poem",
            language = SongLanguage.ENGLISH,
            lines = listOf(
                "Humpty Dumpty sat on a wall,",
                "Humpty Dumpty had a great fall.",
                "All the king's horses, and all the king's men,",
                "Helped Humpty smile, and get back up again!"
            ),
            melodyNotesHz = listOf(523.25, 587.33, 659.25, 523.25, 659.25, 698.46, 783.99, 659.25, 587.33, 523.25),
            tempoMs = 470L,
            accentColor = Color(0xFFE09F3E),
            emoji = "🏰"
        ),
        RhymeSongItem(
            id = "en_wheels_bus",
            title = "The Wheels on the Bus",
            subtitle = "English Sing-Along Adventure",
            language = SongLanguage.ENGLISH,
            lines = listOf(
                "The wheels on the bus go round and round,",
                "Round and round, round and round!",
                "The horn on the bus goes beep, beep, beep,",
                "All through the sunny town!"
            ),
            melodyNotesHz = listOf(392.0, 523.25, 523.25, 523.25, 659.25, 783.99, 659.25, 523.25, 587.33, 493.88, 392.0),
            tempoMs = 440L,
            accentColor = Color(0xFF00B4D8),
            emoji = "🚌"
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
        ),
        RhymeSongItem(
            id = "ar_arnab",
            title = "أرنبي الصغير • Little Bunny",
            subtitle = "Arabic Sweet Kids Poem",
            language = SongLanguage.ARABIC,
            lines = listOf(
                "أرنبي الصغير، أبيض جميل،",
                "يقفز بسعادة، في الحقل الطويل.",
                "يأكل الجزر، ويلعب معي،",
                "أهلاً يا صديقي، يا يوسف الذكي!"
            ),
            melodyNotesHz = listOf(440.0, 493.88, 523.25, 659.25, 587.33, 523.25, 493.88, 440.0),
            tempoMs = 500L,
            accentColor = Color(0xFF06D6A0),
            emoji = "🐰"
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

    /**
     * Generates a joyful tap-to-animate bilingual phonics mini-story (display text + spoken TTS script)
     * tailored for 5-year-old Yusuf.
     */
    fun buildPhonicsMiniStory(item: AlphabetLessonItem, childNameBn: String): Pair<String, String> {
        return when (item.speechLocaleTag) {
            "bn-BD" -> {
                val display = "${item.emoji} স্পাইডি আর $childNameBn আজ দেখলো \"${item.word}\" (${item.wordMeaning})! বলো তো: ${item.symbol}-তে ${item.word}!"
                val spoken = "$childNameBn! স্পাইডি আর তুমি আজ দেখলে ${item.word}! ${item.symbol}-তে ${item.word}!"
                display to spoken
            }
            "ar-SA" -> {
                val display = "${item.emoji} Spidey spotted \"${item.word}\" (${item.wordMeaning})! ${item.symbol} makes the ${item.secondaryLabel} sound!"
                val spoken = "${item.speechText}! ${item.pronunciationHint}!"
                display to spoken
            }
            else -> {
                val display = "${item.emoji} Spidey found a magic ${item.word} (${item.wordMeaning}) for $childNameBn! ${item.symbol}-${item.secondaryLabel} says ${item.word}!"
                val spoken = "Look Yusuf! Spidey found a magic ${item.word}! ${item.symbol} is for ${item.word}!"
                display to spoken
            }
        }
    }

    fun buildNumberMiniStory(item: NumberLessonItem, childNameBn: String): Pair<String, String> {
        val display = "${item.countEmoji} স্পাইডি $childNameBn-এর জন্য ${item.banglaDigit} (${item.number}) টি ${item.countEmoji} এনেছে! Count: ${item.wordEnglish} • ${item.wordBangla}!"
        val spoken = "$childNameBn! স্পাইডি তোমার জন্য ${item.wordBangla} টি উপহার এনেছে! ${item.wordEnglish}!"
        return display to spoken
    }

    fun buildColorMiniStory(item: ColorLessonItem, childNameBn: String): Pair<String, String> {
        val display = "${item.objectEmoji} Spidey painted a bright ${item.nameEnglish} (${item.nameBangla} • ${item.nameArabic}) rainbow for $childNameBn! ${item.examplePhrase}"
        val spoken = "$childNameBn! স্পাইডি আঁকলো সুন্দর ${item.nameBangla} রং! ${item.nameEnglish}!"
        return display to spoken
    }

    private fun buildEnglishQuestion(target: AlphabetLessonItem, isReview: Boolean): QuizQuestionItem {
        val distractors = englishAlphabet.filter { it.symbol != target.symbol }.shuffled().take(2)
        val all = (listOf(target) + distractors).shuffled()
        return QuizQuestionItem(
            category = LearningCategory.ENGLISH,
            promptEnglish = "Tap the letter for ${target.word} ${target.emoji}",
            promptBangla = "${target.wordMeaning} (${target.word}) কোন ইংরেজি অক্ষর দিয়ে শুরু হয়?",
            spokenPrompt = "Yusuf, which letter is for ${target.word}?",
            spokenLocale = "en-US",
            displayClue = "${target.emoji} ${target.word}",
            options = all.map { it.symbol },
            correctIndex = all.indexOf(target),
            reviewKey = "ENGLISH|${target.symbol}",
            isReviewBoost = isReview
        )
    }

    private fun buildBanglaQuestion(target: AlphabetLessonItem, isReview: Boolean): QuizQuestionItem {
        val distractors = banglaAlphabet.filter { it.symbol != target.symbol }.shuffled().take(2)
        val all = (listOf(target) + distractors).shuffled()
        return QuizQuestionItem(
            category = LearningCategory.BANGLA,
            promptEnglish = "Find the Bangla letter for ${target.word} ${target.emoji}",
            promptBangla = "ইউসুফ, ${target.word} ${target.emoji} কোন বর্ণ দিয়ে হয়?",
            spokenPrompt = "ইউসুফ, ${target.word} কোন বর্ণ দিয়ে হয়?",
            spokenLocale = "bn-BD",
            displayClue = "${target.emoji} ${target.word}",
            options = all.map { it.symbol },
            correctIndex = all.indexOf(target),
            reviewKey = "BANGLA|${target.symbol}",
            isReviewBoost = isReview
        )
    }

    private fun buildArabicQuestion(target: AlphabetLessonItem, isReview: Boolean): QuizQuestionItem {
        val distractors = arabicAlphabet.filter { it.symbol != target.symbol }.shuffled().take(2)
        val all = (listOf(target) + distractors).shuffled()
        return QuizQuestionItem(
            category = LearningCategory.ARABIC,
            promptEnglish = "Tap Arabic letter ${target.secondaryLabel} ${target.emoji}",
            promptBangla = "আরবি হরফ ${target.secondaryLabel} কোনটি?",
            spokenPrompt = target.speechText,
            spokenLocale = "ar-SA",
            displayClue = "${target.emoji} ${target.secondaryLabel}",
            options = all.map { it.symbol },
            correctIndex = all.indexOf(target),
            reviewKey = "ARABIC|${target.symbol}",
            isReviewBoost = isReview
        )
    }

    private fun buildNumberQuestion(target: NumberLessonItem, isReview: Boolean): QuizQuestionItem {
        val numDistractors = numbersList.take(10).filter { it.number != target.number }.shuffled().take(2)
        val numAll = (listOf(target) + numDistractors).shuffled()
        return QuizQuestionItem(
            category = LearningCategory.NUMBERS,
            promptEnglish = "Count the ${target.countEmoji}! How many?",
            promptBangla = "গুনে বলো তো কয়টি ${target.countEmoji} আছে?",
            spokenPrompt = "Yusuf, count how many! ${target.wordEnglish}!",
            spokenLocale = "en-US",
            displayClue = target.countEmoji.repeat(target.number.coerceAtMost(8)),
            options = numAll.map { "${it.number} (${it.banglaDigit})" },
            correctIndex = numAll.indexOf(target),
            reviewKey = "NUMBERS|${target.number}",
            isReviewBoost = isReview
        )
    }

    private fun buildColorQuestion(target: ColorLessonItem, isReview: Boolean): QuizQuestionItem {
        val colorDistractors = colorLessons.take(8).filter { it.nameEnglish != target.nameEnglish }.shuffled().take(2)
        val colorAll = (listOf(target) + colorDistractors).shuffled()
        return QuizQuestionItem(
            category = LearningCategory.COLORS,
            promptEnglish = "Which color is ${target.nameBangla} (${target.nameEnglish})?",
            promptBangla = "${target.nameBangla} রঙটি কোনটি?",
            spokenPrompt = "ইউসুফ, ${target.nameBangla} রং কোনটি?",
            spokenLocale = "bn-BD",
            displayClue = "${target.objectEmoji} ${target.nameBangla}",
            options = colorAll.map { "${it.nameEnglish} • ${it.nameBangla}" },
            correctIndex = colorAll.indexOf(target),
            reviewKey = "COLORS|${target.nameEnglish}",
            isReviewBoost = isReview
        )
    }

    fun generateQuizQuestions(
        count: Int = 6,
        reviewKeys: Set<String> = emptySet()
    ): List<QuizQuestionItem> {
        val reviewPool = mutableListOf<QuizQuestionItem>()
        val usedKeys = mutableSetOf<String>()

        // 1. Spaced Repetition: Prioritize missed items first so Yusuf masters them!
        reviewKeys.take(count.coerceAtMost(4)).forEach { key ->
            val parts = key.split("|", limit = 2)
            if (parts.size == 2) {
                val mod = parts[0]
                val sym = parts[1]
                val question = when (mod) {
                    "ENGLISH" -> englishAlphabet.firstOrNull { it.symbol == sym }?.let { buildEnglishQuestion(it, true) }
                    "BANGLA" -> banglaAlphabet.firstOrNull { it.symbol == sym }?.let { buildBanglaQuestion(it, true) }
                    "ARABIC" -> arabicAlphabet.firstOrNull { it.symbol == sym }?.let { buildArabicQuestion(it, true) }
                    "NUMBERS" -> numbersList.firstOrNull { it.number.toString() == sym }?.let { buildNumberQuestion(it, true) }
                    "COLORS" -> colorLessons.firstOrNull { it.nameEnglish == sym }?.let { buildColorQuestion(it, true) }
                    else -> null
                }
                if (question != null && usedKeys.add(question.reviewKey)) {
                    reviewPool.add(question)
                }
            }
        }

        // 2. Fill remaining slots with balanced multilingual questions
        val freshPool = mutableListOf<QuizQuestionItem>()
        englishAlphabet.shuffled().take(2).forEach { target ->
            val q = buildEnglishQuestion(target, false)
            if (usedKeys.add(q.reviewKey)) freshPool.add(q)
        }
        banglaAlphabet.shuffled().take(2).forEach { target ->
            val q = buildBanglaQuestion(target, false)
            if (usedKeys.add(q.reviewKey)) freshPool.add(q)
        }
        arabicAlphabet.shuffled().take(1).forEach { target ->
            val q = buildArabicQuestion(target, false)
            if (usedKeys.add(q.reviewKey)) freshPool.add(q)
        }
        val numQ = buildNumberQuestion(numbersList.take(10).random(), false)
        if (usedKeys.add(numQ.reviewKey)) freshPool.add(numQ)

        val colorQ = buildColorQuestion(colorLessons.take(8).random(), false)
        if (usedKeys.add(colorQ.reviewKey)) freshPool.add(colorQ)

        return (reviewPool + freshPool.shuffled()).take(count)
    }

    val countryFlags: List<CountryFlagLesson> = listOf(
        CountryFlagLesson(
            id = "bd", nameEnglish = "Bangladesh", nameBangla = "বাংলাদেশ", nameArabic = "بنغلاديش",
            capital = "Dhaka • ঢাকা", emojiFlag = "🇧🇩",
            funFact = "Home of Royal Bengal Tigers, green rivers, and smiling kids!",
            pattern = FlagPattern.BANGLADESH, accentColor = Color(0xFF008F5D)
        ),
        CountryFlagLesson(
            id = "sa", nameEnglish = "Saudi Arabia", nameBangla = "সৌদি আরব", nameArabic = "السعودية",
            capital = "Riyadh • রিয়াদ", emojiFlag = "🇸🇦",
            funFact = "Famous for golden desert sands, date palms, and warm hospitality!",
            pattern = FlagPattern.SAUDI_ARABIA, accentColor = Color(0xFF006C35)
        ),
        CountryFlagLesson(
            id = "jp", nameEnglish = "Japan", nameBangla = "জাপান", nameArabic = "اليابان",
            capital = "Tokyo • টোকিও", emojiFlag = "🇯🇵",
            funFact = "The Land of the Rising Sun with pink cherry blossoms and fast trains!",
            pattern = FlagPattern.JAPAN, accentColor = Color(0xFFBC002D)
        ),
        CountryFlagLesson(
            id = "us", nameEnglish = "United States", nameBangla = "যুক্তরাষ্ট্র", nameArabic = "أمريكا",
            capital = "Washington, D.C.", emojiFlag = "🇺🇸",
            funFact = "Has 50 glowing stars on its flag and rockets launching to space!",
            pattern = FlagPattern.USA, accentColor = Color(0xFF3C3B6E)
        ),
        CountryFlagLesson(
            id = "gb", nameEnglish = "United Kingdom", nameBangla = "যুক্তরাজ্য", nameArabic = "بريطانيا",
            capital = "London • লন্ডন", emojiFlag = "🇬🇧",
            funFact = "Famous for red double-decker buses and the big Big Ben clock!",
            pattern = FlagPattern.UK, accentColor = Color(0xFF012169)
        ),
        CountryFlagLesson(
            id = "tr", nameEnglish = "Turkey", nameBangla = "তুরস্ক", nameArabic = "تركيا",
            capital = "Ankara • আঙ্কারা", emojiFlag = "🇹🇷",
            funFact = "Colorful hot air balloons float across the sky over fairy chimneys!",
            pattern = FlagPattern.TURKEY, accentColor = Color(0xFFE30A17)
        ),
        CountryFlagLesson(
            id = "br", nameEnglish = "Brazil", nameBangla = "ব্রাজিল", nameArabic = "البرازيل",
            capital = "Brasília • ব্রাসিলিয়া", emojiFlag = "🇧🇷",
            funFact = "Home to the giant Amazon rainforest, colorful parrots, and football!",
            pattern = FlagPattern.BRAZIL, accentColor = Color(0xFF009C3B)
        ),
        CountryFlagLesson(
            id = "ca", nameEnglish = "Canada", nameBangla = "কানাডা", nameArabic = "كندا",
            capital = "Ottawa • অটোয়া", emojiFlag = "🇨🇦",
            funFact = "Has a bright red maple leaf on its flag and sweet maple syrup!",
            pattern = FlagPattern.CANADA, accentColor = Color(0xFFFF0000)
        ),
        CountryFlagLesson(
            id = "fr", nameEnglish = "France", nameBangla = "ফ্রান্স", nameArabic = "فرنسا",
            capital = "Paris • প্যারিস", emojiFlag = "🇫🇷",
            funFact = "Home of the tall sparkling Eiffel Tower and yummy croissants!",
            pattern = FlagPattern.FRANCE, accentColor = Color(0xFF0055A4)
        ),
        CountryFlagLesson(
            id = "de", nameEnglish = "Germany", nameBangla = "জার্মানি", nameArabic = "ألمانيا",
            capital = "Berlin • বার্লিন", emojiFlag = "🇩🇪",
            funFact = "Famous for fairy-tale castles, speedy cars, and big green forests!",
            pattern = FlagPattern.GERMANY, accentColor = Color(0xFFDD0000)
        ),
        CountryFlagLesson(
            id = "it", nameEnglish = "Italy", nameBangla = "ইতালি", nameArabic = "إيطاليا",
            capital = "Rome • রোম", emojiFlag = "🇮🇹",
            funFact = "Shaped like a giant boot and invented yummy pizza and gelato!",
            pattern = FlagPattern.ITALY, accentColor = Color(0xFF009246)
        ),
        CountryFlagLesson(
            id = "in", nameEnglish = "India", nameBangla = "ভারত", nameArabic = "الهند",
            capital = "New Delhi • নয়াদিল্লি", emojiFlag = "🇮🇳",
            funFact = "Famous for the white marble Taj Mahal, peacocks, and sweet mangoes!",
            pattern = FlagPattern.INDIA, accentColor = Color(0xFFFF9933)
        ),
        CountryFlagLesson(
            id = "pk", nameEnglish = "Pakistan", nameBangla = "পাকিস্তান", nameArabic = "باكستان",
            capital = "Islamabad • ইসলামাবাদ", emojiFlag = "🇵🇰",
            funFact = "Home to towering snowy K2 mountains and emerald green valleys!",
            pattern = FlagPattern.PAKISTAN, accentColor = Color(0xFF01411C)
        ),
        CountryFlagLesson(
            id = "eg", nameEnglish = "Egypt", nameBangla = "মিশর", nameArabic = "مصر",
            capital = "Cairo • কায়রো", emojiFlag = "🇪🇬",
            funFact = "Home to the giant ancient Pyramids and the long Nile River!",
            pattern = FlagPattern.EGYPT, accentColor = Color(0xFFCE1126)
        ),
        CountryFlagLesson(
            id = "my", nameEnglish = "Malaysia", nameBangla = "মালয়েশিয়া", nameArabic = "ماليزيا",
            capital = "Kuala Lumpur", emojiFlag = "🇲🇾",
            funFact = "Famous for the shiny Twin Towers and tropical rainforests!",
            pattern = FlagPattern.MALAYSIA, accentColor = Color(0xFF010066)
        ),
        CountryFlagLesson(
            id = "au", nameEnglish = "Australia", nameBangla = "অস্ট্রেলিয়া", nameArabic = "أستراليا",
            capital = "Canberra • ক্যানবেরা", emojiFlag = "🇦🇺",
            funFact = "Home to hopping kangaroos, cuddly koalas, and coral reefs!",
            pattern = FlagPattern.AUSTRALIA, accentColor = Color(0xFF00008B)
        )
    )

    val fruitLessons: List<FruitLessonItem> = listOf(
        FruitLessonItem(
            id = "apple", nameEnglish = "Apple", nameBangla = "আপেল", nameArabic = "تفاحة",
            emoji = "🍎", rindColor = Color(0xFFE63946), fleshColor = Color(0xFFFFF3D6),
            juiceColor = Color(0xFFFF4D6D), funFact = "Crunchy and sweet — keeps you strong!"
        ),
        FruitLessonItem(
            id = "mango", nameEnglish = "Mango", nameBangla = "আম", nameArabic = "مانجو",
            emoji = "🥭", rindColor = Color(0xFFFF9F1C), fleshColor = Color(0xFFFFD166),
            juiceColor = Color(0xFFFFB703), funFact = "The King of Fruits in Bangladesh!"
        ),
        FruitLessonItem(
            id = "banana", nameEnglish = "Banana", nameBangla = "কলা", nameArabic = "موز",
            emoji = "🍌", rindColor = Color(0xFFFFD166), fleshColor = Color(0xFFFFF8D6),
            juiceColor = Color(0xFFFFE066), funFact = "Gives super hero energy for playtime!"
        ),
        FruitLessonItem(
            id = "watermelon", nameEnglish = "Watermelon", nameBangla = "তরমুজ", nameArabic = "بطيخ",
            emoji = "🍉", rindColor = Color(0xFF06D6A0), fleshColor = Color(0xFFFF4D6D),
            juiceColor = Color(0xFFFF5E7E), funFact = "Juicy red fruit that cools you in summer!"
        ),
        FruitLessonItem(
            id = "orange", nameEnglish = "Orange", nameBangla = "কমলা", nameArabic = "برتقال",
            emoji = "🍊", rindColor = Color(0xFFFF7B00), fleshColor = Color(0xFFFFAA33),
            juiceColor = Color(0xFFFF8C00), funFact = "Full of Vitamin C sunshine!"
        ),
        FruitLessonItem(
            id = "grapes", nameEnglish = "Grapes", nameBangla = "আঙুর", nameArabic = "عنب",
            emoji = "🍇", rindColor = Color(0xFF7B2CBF), fleshColor = Color(0xFFC77DFF),
            juiceColor = Color(0xFF9D4EDD), funFact = "Little purple jewels growing in bunches!"
        ),
        FruitLessonItem(
            id = "strawberry", nameEnglish = "Strawberry", nameBangla = "স্ট্রবেরি", nameArabic = "فراولة",
            emoji = "🍓", rindColor = Color(0xFFFF2E63), fleshColor = Color(0xFFFF8FAB),
            juiceColor = Color(0xFFFF4D8D), funFact = "The only berry with seeds on the outside!"
        ),
        FruitLessonItem(
            id = "pineapple", nameEnglish = "Pineapple", nameBangla = "আনারস", nameArabic = "أناناس",
            emoji = "🍍", rindColor = Color(0xFFE09F3E), fleshColor = Color(0xFFFFE66D),
            juiceColor = Color(0xFFFFD166), funFact = "Wears a spiky green crown like a king!"
        ),
        FruitLessonItem(
            id = "cherry", nameEnglish = "Cherry", nameBangla = "চেরি", nameArabic = "كرز",
            emoji = "🍒", rindColor = Color(0xFFD90429), fleshColor = Color(0xFFFF6B81),
            juiceColor = Color(0xFFEF233C), funFact = "Twin red berries that love to hang together!"
        ),
        FruitLessonItem(
            id = "peach", nameEnglish = "Peach", nameBangla = "পীচ", nameArabic = "خوخ",
            emoji = "🍑", rindColor = Color(0xFFFF8A5B), fleshColor = Color(0xFFFFD6BA),
            juiceColor = Color(0xFFFF9F68), funFact = "Soft fuzzy skin and super sweet inside!"
        ),
        FruitLessonItem(
            id = "coconut", nameEnglish = "Coconut", nameBangla = "নারকেল", nameArabic = "جوز الهند",
            emoji = "🥥", rindColor = Color(0xFF7F5539), fleshColor = Color(0xFFFFFFFF),
            juiceColor = Color(0xFFA8E6CF), funFact = "Holds refreshing sweet coconut water inside!"
        ),
        FruitLessonItem(
            id = "kiwi", nameEnglish = "Kiwi", nameBangla = "কিউই", nameArabic = "كيوي",
            emoji = "🥝", rindColor = Color(0xFF8D6E63), fleshColor = Color(0xFF80ED99),
            juiceColor = Color(0xFF57CC99), funFact = "Fuzzy brown outside, bright emerald green inside!"
        )
    )

    val englishPhonicsWords: List<PhonicsWordChallenge> = listOf(
        PhonicsWordChallenge(
            id = "en_cat", isBangla = false, word = "CAT", meaning = "বিড়াল • Cat", emoji = "🐱",
            tiles = listOf(PhonicsTile("C", "kuh", "en-US"), PhonicsTile("A", "ah", "en-US"), PhonicsTile("T", "tuh", "en-US")),
            fullSpokenCelebration = "C, A, T, Cat! Wonderful blending, Yusuf!", spokenLocale = "en-US", accentColor = Color(0xFFFF6B9D)
        ),
        PhonicsWordChallenge(
            id = "en_dog", isBangla = false, word = "DOG", meaning = "কুকুর • Dog", emoji = "🐶",
            tiles = listOf(PhonicsTile("D", "duh", "en-US"), PhonicsTile("O", "aw", "en-US"), PhonicsTile("G", "guh", "en-US")),
            fullSpokenCelebration = "D, O, G, Dog! Amazing job, Yusuf!", spokenLocale = "en-US", accentColor = Color(0xFFFF9F1C)
        ),
        PhonicsWordChallenge(
            id = "en_sun", isBangla = false, word = "SUN", meaning = "সূর্য • Sun", emoji = "☀️",
            tiles = listOf(PhonicsTile("S", "sss", "en-US"), PhonicsTile("U", "uh", "en-US"), PhonicsTile("N", "nnn", "en-US")),
            fullSpokenCelebration = "S, U, N, Sun! Bright like the warm sun!", spokenLocale = "en-US", accentColor = Color(0xFFFFB703)
        ),
        PhonicsWordChallenge(
            id = "en_bus", isBangla = false, word = "BUS", meaning = "বাস • Bus", emoji = "🚌",
            tiles = listOf(PhonicsTile("B", "buh", "en-US"), PhonicsTile("U", "uh", "en-US"), PhonicsTile("S", "sss", "en-US")),
            fullSpokenCelebration = "B, U, S, Bus! Beep beep, great reading!", spokenLocale = "en-US", accentColor = Color(0xFF00B4D8)
        ),
        PhonicsWordChallenge(
            id = "en_hat", isBangla = false, word = "HAT", meaning = "টুপি • Hat", emoji = "🎩",
            tiles = listOf(PhonicsTile("H", "huh", "en-US"), PhonicsTile("A", "ah", "en-US"), PhonicsTile("T", "tuh", "en-US")),
            fullSpokenCelebration = "H, A, T, Hat! Super phonics work, Yusuf!", spokenLocale = "en-US", accentColor = Color(0xFF9B5DE5)
        ),
        PhonicsWordChallenge(
            id = "en_car", isBangla = false, word = "CAR", meaning = "গাড়ি • Car", emoji = "🚗",
            tiles = listOf(PhonicsTile("C", "kuh", "en-US"), PhonicsTile("A", "ah", "en-US"), PhonicsTile("R", "rrr", "en-US")),
            fullSpokenCelebration = "C, A, R, Car! Zoom zoom, super star!", spokenLocale = "en-US", accentColor = Color(0xFFFF4D6D)
        ),
        PhonicsWordChallenge(
            id = "en_bee", isBangla = false, word = "BEE", meaning = "মৌমাছি • Bee", emoji = "🐝",
            tiles = listOf(PhonicsTile("B", "buh", "en-US"), PhonicsTile("E", "ee", "en-US"), PhonicsTile("E", "ee", "en-US")),
            fullSpokenCelebration = "B, E, E, Bee! Buzz buzz, brilliant Yusuf!", spokenLocale = "en-US", accentColor = Color(0xFFE09F3E)
        ),
        PhonicsWordChallenge(
            id = "en_cup", isBangla = false, word = "CUP", meaning = "কাপ • Cup", emoji = "☕",
            tiles = listOf(PhonicsTile("C", "kuh", "en-US"), PhonicsTile("U", "uh", "en-US"), PhonicsTile("P", "puh", "en-US")),
            fullSpokenCelebration = "C, U, P, Cup! You built the word perfectly!", spokenLocale = "en-US", accentColor = Color(0xFF06D6A0)
        ),
        PhonicsWordChallenge(
            id = "en_fish", isBangla = false, word = "FISH", meaning = "মাছ • Fish", emoji = "🐟",
            tiles = listOf(
                PhonicsTile("F", "fff", "en-US"),
                PhonicsTile("I", "ih", "en-US"),
                PhonicsTile("S", "sss", "en-US"),
                PhonicsTile("H", "huh", "en-US")
            ),
            fullSpokenCelebration = "F, I, S, H, Fish! Splish splash, awesome reading!", spokenLocale = "en-US", accentColor = Color(0xFF0096C7)
        ),
        PhonicsWordChallenge(
            id = "en_star", isBangla = false, word = "STAR", meaning = "তারা • Star", emoji = "⭐",
            tiles = listOf(
                PhonicsTile("S", "sss", "en-US"),
                PhonicsTile("T", "tuh", "en-US"),
                PhonicsTile("A", "ah", "en-US"),
                PhonicsTile("R", "rrr", "en-US")
            ),
            fullSpokenCelebration = "S, T, A, R, Star! You are a shining star, Yusuf!", spokenLocale = "en-US", accentColor = Color(0xFFFFC300)
        )
    )

    val banglaPhonicsWords: List<PhonicsWordChallenge> = listOf(
        PhonicsWordChallenge(
            id = "bn_aam", isBangla = true, word = "আম", meaning = "Mango • মিষ্টি আম", emoji = "🥭",
            tiles = listOf(PhonicsTile("আ", "আ", "bn-BD"), PhonicsTile("ম", "ম", "bn-BD")),
            fullSpokenCelebration = "আ, আর ম, মিলে হয় আম! সাবাশ ইউসুফ!", spokenLocale = "bn-BD", accentColor = Color(0xFFFF9F1C)
        ),
        PhonicsWordChallenge(
            id = "bn_boi", isBangla = true, word = "বই", meaning = "Book • গল্পের বই", emoji = "📖",
            tiles = listOf(PhonicsTile("ব", "ব", "bn-BD"), PhonicsTile("ই", "ই", "bn-BD")),
            fullSpokenCelebration = "ব, আর ই, মিলে হয় বই! দারুণ করেছো ইউসুফ!", spokenLocale = "bn-BD", accentColor = Color(0xFF9B5DE5)
        ),
        PhonicsWordChallenge(
            id = "bn_ma", isBangla = true, word = "মা", meaning = "Mother • প্রিয় মা", emoji = "❤️",
            tiles = listOf(PhonicsTile("ম", "ম", "bn-BD"), PhonicsTile("া", "আ-কার", "bn-BD")),
            fullSpokenCelebration = "ম, আর আ-কার, মিলে হয় মা! খুব সুন্দর ইউসুফ!", spokenLocale = "bn-BD", accentColor = Color(0xFFFF4D6D)
        ),
        PhonicsWordChallenge(
            id = "bn_bol", isBangla = true, word = "বল", meaning = "Ball • খেলার বল", emoji = "⚽",
            tiles = listOf(PhonicsTile("ব", "ব", "bn-BD"), PhonicsTile("ল", "ল", "bn-BD")),
            fullSpokenCelebration = "ব, আর ল, মিলে হয় বল! বাহ ইউসুফ!", spokenLocale = "bn-BD", accentColor = Color(0xFF06D6A0)
        ),
        PhonicsWordChallenge(
            id = "bn_phul", isBangla = true, word = "ফুল", meaning = "Flower • সুন্দর ফুল", emoji = "🌺",
            tiles = listOf(
                PhonicsTile("ফ", "ফ", "bn-BD"),
                PhonicsTile("ু", "উ-কার", "bn-BD"),
                PhonicsTile("ল", "ল", "bn-BD")
            ),
            fullSpokenCelebration = "ফ, উ-কার, আর ল, মিলে হয় ফুল! অসাধারণ ইউসুফ!", spokenLocale = "bn-BD", accentColor = Color(0xFFFF6B9D)
        ),
        PhonicsWordChallenge(
            id = "bn_mach", isBangla = true, word = "মাছ", meaning = "Fish • ইলিশ মাছ", emoji = "🐟",
            tiles = listOf(
                PhonicsTile("ম", "ম", "bn-BD"),
                PhonicsTile("া", "আ-কার", "bn-BD"),
                PhonicsTile("ছ", "ছ", "bn-BD")
            ),
            fullSpokenCelebration = "ম, আ-কার, আর ছ, মিলে হয় মাছ! শাবাশ ইউসুফ!", spokenLocale = "bn-BD", accentColor = Color(0xFF00B4D8)
        ),
        PhonicsWordChallenge(
            id = "bn_pakhi", isBangla = true, word = "পাখি", meaning = "Bird • ছোট্ট পাখি", emoji = "🐦",
            tiles = listOf(
                PhonicsTile("প", "প", "bn-BD"),
                PhonicsTile("া", "আ-কার", "bn-BD"),
                PhonicsTile("খ", "খ", "bn-BD"),
                PhonicsTile("ি", "ই-কার", "bn-BD")
            ),
            fullSpokenCelebration = "পাখি! পাখি আকাশে উড়ে যায়! খুব ভালো ইউসুফ!", spokenLocale = "bn-BD", accentColor = Color(0xFF3A86FF)
        ),
        PhonicsWordChallenge(
            id = "bn_tara", isBangla = true, word = "তারা", meaning = "Star • আকাশের তারা", emoji = "⭐",
            tiles = listOf(
                PhonicsTile("ত", "ত", "bn-BD"),
                PhonicsTile("া", "আ-কার", "bn-BD"),
                PhonicsTile("র", "র", "bn-BD"),
                PhonicsTile("া", "আ-কার", "bn-BD")
            ),
            fullSpokenCelebration = "তারা! তুমি আমাদের সোনালি তারা, ইউসুফ!", spokenLocale = "bn-BD", accentColor = Color(0xFFFFB703)
        )
    )

    val rewardStickers: List<RewardStickerItem> = listOf(
        // Starter Unlocked Stickers (0–10 stars) so Yusuf can decorate right away!
        RewardStickerItem("stk_lion", "🦁", "Happy Lion", "সিংহ মামা", "Roar! Happy Lion loves Yusuf's playroom!", 0, StickerCategory.ANIMALS, Color(0xFFFF9F1C)),
        RewardStickerItem("stk_rocket", "🚀", "Space Rocket", "রকেট", "Three, two, one, blast off to the stars!", 0, StickerCategory.HEROES, Color(0xFF00BBF9)),
        RewardStickerItem("stk_mango", "🥭", "Sweet Mango", "মিষ্টি আম", "Yummy sweet Mango from Bangladesh!", 0, StickerCategory.FRUITS, Color(0xFFFFB703)),
        RewardStickerItem("stk_bd", "🇧🇩", "Bangladesh Flag", "বাংলাদেশ", "Our beautiful green and red Bangladesh flag!", 0, StickerCategory.FLAGS, Color(0xFF008F5D)),
        RewardStickerItem("stk_star", "🌟", "Magic Star", "জাদুর তারা", "Twinkle twinkle magic star for Yusuf!", 0, StickerCategory.HEROES, Color(0xFFFFD166)),

        // Progressive Star-Unlocked Stickers
        RewardStickerItem("stk_butterfly", "🦋", "Rainbow Butterfly", "প্রজাপতি", "Flutter flutter, colorful butterfly!", 15, StickerCategory.ANIMALS, Color(0xFF9B5DE5)),
        RewardStickerItem("stk_watermelon", "🍉", "Juicy Watermelon", "তরমুজ", "Splashy sweet summer watermelon!", 20, StickerCategory.FRUITS, Color(0xFFFF4D6D)),
        RewardStickerItem("stk_panda", "🐼", "Cuddly Panda", "পান্ডা", "Hello little cuddly Panda friend!", 25, StickerCategory.ANIMALS, Color(0xFF4CC9F0)),
        RewardStickerItem("stk_hero", "🦸", "Super Spidey", "সুপার হিরো", "Super Hero Yusuf saves the day!", 30, StickerCategory.HEROES, Color(0xFFFF2E63)),
        RewardStickerItem("stk_saudi", "🇸🇦", "Saudi Arabia", "সৌদি আরব", "Saudi Arabia flag waving proudly!", 35, StickerCategory.FLAGS, Color(0xFF006C35)),
        RewardStickerItem("stk_elephant", "🐘", "Baby Elephant", "ছোট্ট হাতি", "Toot toot! Baby Elephant says hello!", 45, StickerCategory.ANIMALS, Color(0xFF7B2CBF)),
        RewardStickerItem("stk_strawberry", "🍓", "Berry Sweet", "স্ট্রবেরি", "Sweet red strawberry treat!", 50, StickerCategory.FRUITS, Color(0xFFFF4D8D)),
        RewardStickerItem("stk_rainbow", "🌈", "Happy Rainbow", "রংধনু", "Seven bright colors across Yusuf's room!", 60, StickerCategory.HEROES, Color(0xFF06D6A0)),
        RewardStickerItem("stk_japan", "🇯🇵", "Japan Flag", "জাপান", "Japan, the land of the rising sun!", 70, StickerCategory.FLAGS, Color(0xFFBC002D)),
        RewardStickerItem("stk_pineapple", "🍍", "King Pineapple", "আনারস", "Pineapple wears a royal spiky crown!", 80, StickerCategory.FRUITS, Color(0xFFE09F3E)),
        RewardStickerItem("stk_dino", "🦕", "Friendly Dino", "ডাইনোসর", "A gentle friendly dinosaur visits Yusuf!", 90, StickerCategory.ANIMALS, Color(0xFF00C896)),
        RewardStickerItem("stk_trophy", "🏆", "Champion Cup", "চ্যাম্পিয়ন কাপ", "Golden Champion Trophy for Yusuf Dawan!", 110, StickerCategory.HEROES, Color(0xFFFFC300)),
        RewardStickerItem("stk_brazil", "🇧🇷", "Brazil Flag", "ব্রাজিল", "Brazil, home of sunny rainforests and football!", 125, StickerCategory.FLAGS, Color(0xFF009C3B)),
        RewardStickerItem("stk_cherry", "🍒", "Twin Cherries", "চেরি", "Happy twin cherries bouncing together!", 140, StickerCategory.FRUITS, Color(0xFFD90429)),
        RewardStickerItem("stk_turkey", "🇹🇷", "Turkey Flag", "তুরস্ক", "Turkey, land of colorful hot air balloons!", 160, StickerCategory.FLAGS, Color(0xFFE30A17))
    )

    val digitalBadges: List<DigitalBadgeItem> = listOf(
        // Lessons Badges (7)
        DigitalBadgeItem(
            id = "badge_first_spark",
            emoji = "🌟",
            titleEnglish = "First Lesson Hero",
            titleBangla = "প্রথম পাঠ বীর",
            requirementText = "Complete your first lesson or collect 15 stars",
            celebrationSpeech = "Hooray Yusuf! You earned the First Lesson Hero badge!",
            category = BadgeCategory.LESSONS,
            primaryColor = Color(0xFFFFB703),
            secondaryColor = Color(0xFFFF6B9D),
            targetValue = 15
        ),
        DigitalBadgeItem(
            id = "badge_abc_explorer",
            emoji = "🅰️",
            titleEnglish = "ABC Explorer",
            titleBangla = "ইংরেজি অক্ষর বন্ধু",
            requirementText = "Master 5 English ABC letters",
            celebrationSpeech = "Amazing work Yusuf! You unlocked the A B C Explorer badge!",
            category = BadgeCategory.LESSONS,
            primaryColor = Color(0xFFFF4D6D),
            secondaryColor = Color(0xFFFF9F1C),
            targetValue = 5
        ),
        DigitalBadgeItem(
            id = "badge_abc_champion",
            emoji = "📚",
            titleEnglish = "Alphabet Champion",
            titleBangla = "বর্ণমালা চ্যাম্পিয়ন",
            requirementText = "Master 15 English ABC letters",
            celebrationSpeech = "Super star Yusuf! You are now an Alphabet Champion!",
            category = BadgeCategory.LESSONS,
            primaryColor = Color(0xFF7209B7),
            secondaryColor = Color(0xFFFF4D8D),
            targetValue = 15
        ),
        DigitalBadgeItem(
            id = "badge_bangla_star",
            emoji = "🇧🇩",
            titleEnglish = "Bangla Varnamala Star",
            titleBangla = "বাংলা বর্ণ তারা",
            requirementText = "Master 5 Bangla বর্ণমালা letters",
            celebrationSpeech = "সাবাশ ইউসুফ! তুমি বাংলা বর্ণ তারা ব্যাজ জিতে নিয়েছো!",
            category = BadgeCategory.LESSONS,
            primaryColor = Color(0xFF008F5D),
            secondaryColor = Color(0xFF06D6A0),
            targetValue = 5
        ),
        DigitalBadgeItem(
            id = "badge_arabic_moon",
            emoji = "🌙",
            titleEnglish = "Arabic Scholar",
            titleBangla = "আরবি হরফ বন্ধু",
            requirementText = "Master 5 Arabic الحروف letters",
            celebrationSpeech = "Mashallah Yusuf! You unlocked the Arabic Scholar badge!",
            category = BadgeCategory.LESSONS,
            primaryColor = Color(0xFF00B4D8),
            secondaryColor = Color(0xFF7B2CBF),
            targetValue = 5
        ),
        DigitalBadgeItem(
            id = "badge_number_whiz",
            emoji = "🔢",
            titleEnglish = "Counting Whiz",
            titleBangla = "গণনার জাদুকর",
            requirementText = "Master 5 Numbers in Counting",
            celebrationSpeech = "One two three! Yusuf earned the Counting Whiz badge!",
            category = BadgeCategory.LESSONS,
            primaryColor = Color(0xFFFF9F1C),
            secondaryColor = Color(0xFFFFD166),
            targetValue = 5
        ),
        DigitalBadgeItem(
            id = "badge_color_artist",
            emoji = "🎨",
            titleEnglish = "Rainbow Artist",
            titleBangla = "রঙধনু শিল্পী",
            requirementText = "Master 5 bright Colors",
            celebrationSpeech = "So colorful! You earned the Rainbow Artist badge, Yusuf!",
            category = BadgeCategory.LESSONS,
            primaryColor = Color(0xFF9B5DE5),
            secondaryColor = Color(0xFFF72585),
            targetValue = 5
        ),

        // Games & Creative Badges (5)
        DigitalBadgeItem(
            id = "badge_game_starter",
            emoji = "🎮",
            titleEnglish = "Arcade Rookie",
            titleBangla = "খেলার বন্ধু",
            requirementText = "Win your very first mini-game",
            celebrationSpeech = "Awesome play Yusuf! You earned the Arcade Rookie badge!",
            category = BadgeCategory.GAMES,
            primaryColor = Color(0xFF00BBF9),
            secondaryColor = Color(0xFF06D6A0),
            targetValue = 1
        ),
        DigitalBadgeItem(
            id = "badge_arcade_pro",
            emoji = "🚀",
            titleEnglish = "Turbo Arcade Master",
            titleBangla = "টার্বো খেলার রাজা",
            requirementText = "Play and win 5 Arcade games",
            celebrationSpeech = "Blast off! Yusuf won the Turbo Arcade Master badge!",
            category = BadgeCategory.GAMES,
            primaryColor = Color(0xFFFF2E63),
            secondaryColor = Color(0xFF7209B7),
            targetValue = 5
        ),
        DigitalBadgeItem(
            id = "badge_quiz_hero",
            emoji = "🏆",
            titleEnglish = "Quiz Champion",
            titleBangla = "কুইজ চ্যাম্পিয়ন",
            requirementText = "Complete 2 Hero Quizzes",
            celebrationSpeech = "Golden trophy! You unlocked the Quiz Champion badge, Yusuf!",
            category = BadgeCategory.GAMES,
            primaryColor = Color(0xFFFFC300),
            secondaryColor = Color(0xFFFF7B00),
            targetValue = 2
        ),
        DigitalBadgeItem(
            id = "badge_iq_genius",
            emoji = "🧠",
            titleEnglish = "Junior IQ Genius",
            titleBangla = "বুদ্ধিমান ইউসুফ",
            requirementText = "Reach IQ Logic Tier 3",
            celebrationSpeech = "Brilliant thinking Yusuf! You earned the Junior I Q Genius badge!",
            category = BadgeCategory.GAMES,
            primaryColor = Color(0xFF06D6A0),
            secondaryColor = Color(0xFF0077B6),
            targetValue = 3
        ),
        DigitalBadgeItem(
            id = "badge_poem_singer",
            emoji = "🎵",
            titleEnglish = "Little Poet",
            titleBangla = "ছোট্ট কবি",
            requirementText = "Listen to & finish a poem or rhyme",
            celebrationSpeech = "Sweet melody! Yusuf earned the Little Poet badge!",
            category = BadgeCategory.GAMES,
            primaryColor = Color(0xFFFF6B9D),
            secondaryColor = Color(0xFF9B5DE5),
            targetValue = 1
        ),

        // Milestones & Streaks Badges (4)
        DigitalBadgeItem(
            id = "badge_streak_3",
            emoji = "🔥",
            titleEnglish = "3-Day Streak Flame",
            titleBangla = "৩ দিনের ধারা",
            requirementText = "Learn 3 days in a row",
            celebrationSpeech = "You are on fire Yusuf! Three days in a row!",
            category = BadgeCategory.STREAKS,
            primaryColor = Color(0xFFFF595E),
            secondaryColor = Color(0xFFFFCA3A),
            targetValue = 3
        ),
        DigitalBadgeItem(
            id = "badge_stars_50",
            emoji = "✨",
            titleEnglish = "Star Collector",
            titleBangla = "তারা সংগ্রাহক",
            requirementText = "Collect 50 shining stars",
            celebrationSpeech = "Sparkling stars! You earned the Star Collector badge, Yusuf!",
            category = BadgeCategory.STREAKS,
            primaryColor = Color(0xFFFFD166),
            secondaryColor = Color(0xFF06D6A0),
            targetValue = 50
        ),
        DigitalBadgeItem(
            id = "badge_stars_150",
            emoji = "👑",
            titleEnglish = "Super Star Legend",
            titleBangla = "সুপার স্টার ইউসুফ",
            requirementText = "Collect 150 shining stars",
            celebrationSpeech = "Royal crown! Yusuf is a Super Star Legend!",
            category = BadgeCategory.STREAKS,
            primaryColor = Color(0xFFE09F3E),
            secondaryColor = Color(0xFFD90429),
            targetValue = 150
        ),
        DigitalBadgeItem(
            id = "badge_polyglot_hero",
            emoji = "🌍",
            titleEnglish = "Trilingual Explorer",
            titleBangla = "তিন ভাষার বীর",
            requirementText = "Practice English, বাংলা & Arabic",
            celebrationSpeech = "World explorer! Yusuf learns English, Bangla, and Arabic!",
            category = BadgeCategory.STREAKS,
            primaryColor = Color(0xFF0096C7),
            secondaryColor = Color(0xFF06D6A0),
            targetValue = 3
        )
    )

    fun evaluateDigitalBadges(
        profile: LearnerProfile,
        sessions: List<LearningSessionLog>
    ): List<BadgeStatus> {
        val rhymeCount = sessions.count { it.module == "RHYMES" }
        val trilingualCount = listOf(
            profile.englishMastered > 0L,
            profile.banglaMastered > 0L,
            profile.arabicMastered > 0L
        ).count { it }
        val firstSparkProgress = if (sessions.isNotEmpty()) 15 else profile.totalStars.toInt().coerceIn(0, 15)

        return digitalBadges.map { badge ->
            val rawValue = when (badge.id) {
                "badge_first_spark" -> firstSparkProgress
                "badge_abc_explorer" -> profile.englishMastered.toInt()
                "badge_abc_champion" -> profile.englishMastered.toInt()
                "badge_bangla_star" -> profile.banglaMastered.toInt()
                "badge_arabic_moon" -> profile.arabicMastered.toInt()
                "badge_number_whiz" -> profile.numbersMastered.toInt()
                "badge_color_artist" -> profile.colorsMastered.toInt()
                "badge_game_starter" -> profile.gamesPlayed.toInt()
                "badge_arcade_pro" -> profile.gamesPlayed.toInt()
                "badge_quiz_hero" -> profile.quizzesCompleted.toInt()
                "badge_iq_genius" -> profile.iqLevel.toInt()
                "badge_poem_singer" -> rhymeCount
                "badge_streak_3" -> profile.streakDays.toInt()
                "badge_stars_50" -> profile.totalStars.toInt()
                "badge_stars_150" -> profile.totalStars.toInt()
                "badge_polyglot_hero" -> trilingualCount
                else -> 0
            }.coerceAtLeast(0)
            BadgeStatus(
                badge = badge,
                currentValue = rawValue.coerceAtMost(badge.targetValue),
                isEarned = rawValue >= badge.targetValue
            )
        }
    }
}
