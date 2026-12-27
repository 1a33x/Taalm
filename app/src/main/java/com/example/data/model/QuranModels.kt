package com.example.data.model

import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity

data class ReciterOption(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val styleAr: String
)

val AvailableReciters = listOf(
    ReciterOption("ar.alafasy", "مشاري راشد العفاسي", "Mishary Rashid Alafasy", "مرتل"),
    ReciterOption("ar.husary", "محمود خليل الحصري", "Mahmoud Khalil Al-Husary", "مرتل معلم"),
    ReciterOption("ar.minshawi", "محمد صديق المنشاوي", "Mohamed Siddiq Al-Minshawi", "مرتل خاشع"),
    ReciterOption("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "Abdul Basit Abdus Samad", "مرتل")
)

/**
 * Complete 114 Surah directory bundled locally so browsing and searching
 * work instantaneously even before the first network request.
 */
object BundledQuranData {

    fun allSurahMetas(): List<SurahEntity> = listOf(
        SurahEntity(1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Faatiha", "The Opening", "Meccan", 7, true),
        SurahEntity(2, "سُورَةُ البَقَرَةِ", "Al-Baqara", "The Cow", "Medinan", 286),
        SurahEntity(3, "سُورَةُ آلِ عِمۡرَانَ", "Aal-i-Imraan", "The Family of Imraan", "Medinan", 200),
        SurahEntity(4, "سُورَةُ النِّسَاءِ", "An-Nisaa", "The Women", "Medinan", 176),
        SurahEntity(5, "سُورَةُ المَائـِدَةِ", "Al-Maaida", "The Table", "Medinan", 120),
        SurahEntity(6, "سُورَةُ الأَنۡعَامِ", "Al-An'aam", "The Cattle", "Meccan", 165),
        SurahEntity(7, "سُورَةُ الأَعۡرَافِ", "Al-A'raaf", "The Heights", "Meccan", 206),
        SurahEntity(8, "سُورَةُ الأَنفَالِ", "Al-Anfaal", "The Spoils of War", "Medinan", 75),
        SurahEntity(9, "سُورَةُ التَّوۡبَةِ", "At-Tawba", "The Repentance", "Medinan", 129),
        SurahEntity(10, "سُورَةُ يُونُسَ", "Yunus", "Jonas", "Meccan", 109),
        SurahEntity(11, "سُورَةُ هُودٍ", "Hud", "Hud", "Meccan", 123),
        SurahEntity(12, "سُورَةُ يُوسُفَ", "Yusuf", "Joseph", "Meccan", 111),
        SurahEntity(13, "سُورَةُ الرَّعۡدِ", "Ar-Ra'd", "The Thunder", "Medinan", 43),
        SurahEntity(14, "سُورَةُ إِبۡرَاهِيمَ", "Ibrahim", "Abraham", "Meccan", 52),
        SurahEntity(15, "سُورَةُ الحِجۡرِ", "Al-Hijr", "The Rock", "Meccan", 99),
        SurahEntity(16, "سُورَةُ النَّحۡلِ", "An-Nahl", "The Bee", "Meccan", 128),
        SurahEntity(17, "سُورَةُ الإِسۡرَاءِ", "Al-Israa", "The Night Journey", "Meccan", 111),
        SurahEntity(18, "سُورَةُ الكَهۡفِ", "Al-Kahf", "The Cave", "Meccan", 110),
        SurahEntity(19, "سُورَةُ مَرۡيَمَ", "Maryam", "Mary", "Meccan", 98),
        SurahEntity(20, "سُورَةُ طه", "Taa-Haa", "Taa-Haa", "Meccan", 135),
        SurahEntity(21, "سُورَةُ الأَنبِيَاءِ", "Al-Anbiyaa", "The Prophets", "Meccan", 112),
        SurahEntity(22, "سُورَةُ الحَجِّ", "Al-Hajj", "The Pilgrimage", "Medinan", 78),
        SurahEntity(23, "سُورَةُ المُؤۡمِنُونَ", "Al-Muminoon", "The Believers", "Meccan", 118),
        SurahEntity(24, "سُورَةُ النُّورِ", "An-Noor", "The Light", "Medinan", 64),
        SurahEntity(25, "سُورَةُ الفُرۡقَانِ", "Al-Furqaan", "The Criterion", "Meccan", 77),
        SurahEntity(26, "سُورَةُ الشُّعَرَاءِ", "Ash-Shu'araa", "The Poets", "Meccan", 227),
        SurahEntity(27, "سُورَةُ النَّمۡلِ", "An-Naml", "The Ant", "Meccan", 93),
        SurahEntity(28, "سُورَةُ القَصَصِ", "Al-Qasas", "The Stories", "Meccan", 88),
        SurahEntity(29, "سُورَةُ العَنكَبُوتِ", "Al-Ankaboot", "The Spider", "Meccan", 69),
        SurahEntity(30, "سُورَةُ الرُّومِ", "Ar-Room", "The Romans", "Meccan", 60),
        SurahEntity(31, "سُورَةُ لُقۡمَانَ", "Luqman", "Luqman", "Meccan", 34),
        SurahEntity(32, "سُورَةُ السَّجۡدَةِ", "As-Sajda", "The Prostration", "Meccan", 30),
        SurahEntity(33, "سُورَةُ الأَحۡزَابِ", "Al-Ahzaab", "The Clans", "Medinan", 73),
        SurahEntity(34, "سُورَةُ سَبَإٍ", "Saba", "Sheba", "Meccan", 54),
        SurahEntity(35, "سُورَةُ فَاطِرٍ", "Faatir", "The Originator", "Meccan", 45),
        SurahEntity(36, "سُورَةُ يسٓ", "Yaseen", "Yaseen", "Meccan", 83),
        SurahEntity(37, "سُورَةُ الصَّافَّاتِ", "As-Saaffaat", "Those drawn up in Ranks", "Meccan", 182),
        SurahEntity(38, "سُورَةُ صٓ", "Saad", "The letter Saad", "Meccan", 88),
        SurahEntity(39, "سُورَةُ الزُّمَرِ", "Az-Zumar", "The Groups", "Meccan", 75),
        SurahEntity(40, "سُورَةُ غَافِرٍ", "Ghafir", "The Forgiver", "Meccan", 85),
        SurahEntity(41, "سُورَةُ فُصِّلَتۡ", "Fussilat", "Explained in detail", "Meccan", 54),
        SurahEntity(42, "سُورَةُ الشُّورَىٰ", "Ash-Shura", "Consultation", "Meccan", 53),
        SurahEntity(43, "سُورَةُ الزُّخۡرُفِ", "Az-Zukhruf", "Ornaments of gold", "Meccan", 89),
        SurahEntity(44, "سُورَةُ الدُّخَانِ", "Ad-Dukhaan", "The Smoke", "Meccan", 59),
        SurahEntity(45, "سُورَةُ الجَاثِيَةِ", "Al-Jaathiya", "Crouching", "Meccan", 37),
        SurahEntity(46, "سُورَةُ الأَحۡقَافِ", "Al-Ahqaf", "The Dunes", "Meccan", 35),
        SurahEntity(47, "سُورَةُ مُحَمَّدٍ", "Muhammad", "Muhammad", "Medinan", 38),
        SurahEntity(48, "سُورَةُ الفَتۡحِ", "Al-Fath", "The Victory", "Medinan", 29),
        SurahEntity(49, "سُورَةُ الحُجُرَاتِ", "Al-Hujuraat", "The Inner Apartments", "Medinan", 18),
        SurahEntity(50, "سُورَةُ قٓ", "Qaaf", "The letter Qaaf", "Meccan", 45),
        SurahEntity(51, "سُورَةُ الذَّارِيَاتِ", "Adh-Dhaariyat", "The Winnowing Winds", "Meccan", 60),
        SurahEntity(52, "سُورَةُ الطُّورِ", "At-Tur", "The Mount", "Meccan", 49),
        SurahEntity(53, "سُورَةُ النَّجۡمِ", "An-Najm", "The Star", "Meccan", 62),
        SurahEntity(54, "سُورَةُ القَمَرِ", "Al-Qamar", "The Moon", "Meccan", 55),
        SurahEntity(55, "سُورَةُ الرَّحۡمَٰن", "Ar-Rahmaan", "The Beneficent", "Medinan", 78),
        SurahEntity(56, "سُورَةُ الوَاقِعَةِ", "Al-Waaqia", "The Inevitable", "Meccan", 96),
        SurahEntity(57, "سُورَةُ الحَدِيدِ", "Al-Hadid", "The Iron", "Medinan", 29),
        SurahEntity(58, "سُورَةُ المُجَادَلَةِ", "Al-Mujaadila", "The Pleading Woman", "Medinan", 22),
        SurahEntity(59, "سُورَةُ الحَشۡرِ", "Al-Hashr", "The Exile", "Medinan", 24),
        SurahEntity(60, "سُورَةُ المُمۡتَحَنَةِ", "Al-Mumtahana", "She that is to be examined", "Medinan", 13),
        SurahEntity(61, "سُورَةُ الصَّفِّ", "As-Saff", "The Ranks", "Medinan", 14),
        SurahEntity(62, "سُورَةُ الجُمُعَةِ", "Al-Jumu'a", "Friday", "Medinan", 11),
        SurahEntity(63, "سُورَةُ المُنَافِقُونَ", "Al-Munaafiqoon", "The Hypocrites", "Medinan", 11),
        SurahEntity(64, "سُورَةُ التَّغَابُنِ", "At-Taghaabun", "Mutual Disillusion", "Medinan", 18),
        SurahEntity(65, "سُورَةُ الطَّلَاقِ", "At-Talaaq", "Divorce", "Medinan", 12),
        SurahEntity(66, "سُورَةُ التَّحۡرِيمِ", "At-Tahrim", "The Prohibition", "Medinan", 12),
        SurahEntity(67, "سُورَةُ المُلۡكِ", "Al-Mulk", "The Sovereignty", "Meccan", 30),
        SurahEntity(68, "سُورَةُ القَلَمِ", "Al-Qalam", "The Pen", "Meccan", 52),
        SurahEntity(69, "سُورَةُ الحَاقَّةِ", "Al-Haaqqa", "The Reality", "Meccan", 52),
        SurahEntity(70, "سُورَةُ المَعَارِجِ", "Al-Ma'aarij", "The Ascending Stairways", "Meccan", 44),
        SurahEntity(71, "سُورَةُ نُوحٍ", "Nooh", "Noah", "Meccan", 28),
        SurahEntity(72, "سُورَةُ الجِنِّ", "Al-Jinn", "The Jinn", "Meccan", 28),
        SurahEntity(73, "سُورَةُ المُزَّمِّلِ", "Al-Muzzammil", "The Enshrouded One", "Meccan", 20),
        SurahEntity(74, "سُورَةُ المُدَّثِّرِ", "Al-Muddaththir", "The Cloaked One", "Meccan", 56),
        SurahEntity(75, "سُورَةُ القِيَامَةِ", "Al-Qiyaama", "The Resurrection", "Meccan", 40),
        SurahEntity(76, "سُورَةُ الإِنسَانِ", "Al-Insaan", "Man", "Medinan", 31),
        SurahEntity(77, "سُورَةُ المُرۡسَلَاتِ", "Al-Mursalaat", "The Emissaries", "Meccan", 50),
        SurahEntity(78, "سُورَةُ النَّبَإِ", "An-Naba", "The Announcement", "Meccan", 40),
        SurahEntity(79, "سُورَةُ النَّازِعَاتِ", "An-Naazi'aat", "Those who drag forth", "Meccan", 46),
        SurahEntity(80, "سُورَةُ عَبَسَ", "Abasa", "He frowned", "Meccan", 42),
        SurahEntity(81, "سُورَةُ التَّكۡوِيرِ", "At-Takwir", "The Overthrowing", "Meccan", 29),
        SurahEntity(82, "سُورَةُ الانفِطَارِ", "Al-Infitaar", "The Cleaving", "Meccan", 19),
        SurahEntity(83, "سُورَةُ المُطَفِّفِينَ", "Al-Mutaffifin", "Defrauding", "Meccan", 36),
        SurahEntity(84, "سُورَةُ الانشِقَاقِ", "Al-Inshiqaaq", "The Splitting Open", "Meccan", 25),
        SurahEntity(85, "سُورَةُ البُرُوجِ", "Al-Burooj", "The Constellations", "Meccan", 22),
        SurahEntity(86, "سُورَةُ الطَّارِقِ", "At-Taariq", "The Morning Star", "Meccan", 17),
        SurahEntity(87, "سُورَةُ الأَعۡلَىٰ", "Al-A'laa", "The Most High", "Meccan", 19),
        SurahEntity(88, "سُورَةُ الغَاشِيَةِ", "Al-Ghaashiya", "The Overwhelming", "Meccan", 26),
        SurahEntity(89, "سُورَةُ الفَجۡرِ", "Al-Fajr", "The Dawn", "Meccan", 30),
        SurahEntity(90, "سُورَةُ البَلَدِ", "Al-Balad", "The City", "Meccan", 20),
        SurahEntity(91, "سُورَةُ الشَّمۡسِ", "Ash-Shams", "The Sun", "Meccan", 15),
        SurahEntity(92, "سُورَةُ اللَّيۡلِ", "Al-Lail", "The Night", "Meccan", 21),
        SurahEntity(93, "سُورَةُ الضُّحَىٰ", "Ad-Dhuhaa", "The Morning Hours", "Meccan", 11),
        SurahEntity(94, "سُورَةُ الشَّرۡحِ", "Ash-Sharh", "The Consolation", "Meccan", 8),
        SurahEntity(95, "سُورَةُ التِّينِ", "At-Tin", "The Fig", "Meccan", 8),
        SurahEntity(96, "سُورَةُ العَلَقِ", "Al-Alaq", "The Clot", "Meccan", 19),
        SurahEntity(97, "سُورَةُ القَدۡرِ", "Al-Qadr", "The Power", "Meccan", 5),
        SurahEntity(98, "سُورَةُ البَيِّنَةِ", "Al-Bayyina", "The Evidence", "Medinan", 8),
        SurahEntity(99, "سُورَةُ الزَّلۡزَلَةِ", "Az-Zalzala", "The Earthquake", "Medinan", 8),
        SurahEntity(100, "سُورَةُ العَادِيَاتِ", "Al-Aadiyaat", "The Chargers", "Meccan", 11),
        SurahEntity(101, "سُورَةُ القَارِعَةِ", "Al-Qaari'a", "The Calamity", "Meccan", 11),
        SurahEntity(102, "سُورَةُ التَّكَاثُرِ", "At-Takaathur", "Competition", "Meccan", 8),
        SurahEntity(103, "سُورَةُ العَصۡرِ", "Al-Asr", "The Declining Day", "Meccan", 3, true),
        SurahEntity(104, "سُورَةُ الهُمَزَةِ", "Al-Humaza", "The Traducer", "Meccan", 9),
        SurahEntity(105, "سُورَةُ الفِيلِ", "Al-Fil", "The Elephant", "Meccan", 5),
        SurahEntity(106, "سُورَةُ قُرَيۡشٍ", "Quraish", "Quraysh", "Meccan", 4),
        SurahEntity(107, "سُورَةُ المَاعُونِ", "Al-Maa'un", "Almsgiving", "Meccan", 7),
        SurahEntity(108, "سُورَةُ الكَوۡثَرِ", "Al-Kawthar", "Abundance", "Meccan", 3, true),
        SurahEntity(109, "سُورَةُ الكَافِرُونَ", "Al-Kaafiroon", "The Disbelievers", "Meccan", 6),
        SurahEntity(110, "سُورَةُ النَّصۡرِ", "An-Nasr", "Divine Support", "Medinan", 3, true),
        SurahEntity(111, "سُورَةُ المَسَدِ", "Al-Masad", "The Palm Fibre", "Meccan", 5),
        SurahEntity(112, "سُورَةُ الإِخۡلَاصِ", "Al-Ikhlaas", "Sincerity", "Meccan", 4, true),
        SurahEntity(113, "سُورَةُ الفَلَقِ", "Al-Falaq", "The Dawn", "Meccan", 5, true),
        SurahEntity(114, "سُورَةُ النَّاسِ", "An-Naas", "Mankind", "Meccan", 6, true)
    )

    fun starterAyahs(): List<AyahEntity> = listOf(
        // Al-Fatiha (1) - global 1..7
        AyahEntity(1, 1, 1, "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ", "أبدأ قراءتي مستعيناً بالله الرحمن ذي الرحمة الواسعة، الرحيم بعباده المؤمنين.", "In the name of Allah, the Entirely Merciful, the Especially Merciful."),
        AyahEntity(1, 2, 2, "ٱلۡحَمۡدُ لِلَّهِ رَبِّ ٱلۡعَٰلَمِينَ", "الثناء الكامل والشكر لله وحده خالق جميع المخلوقات ومدبر شؤونها.", "[All] praise is [due] to Allah, Lord of the worlds."),
        AyahEntity(1, 3, 3, "ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ", "ذي الرحمة الشاملة لجميع خلقه في الدنيا، والخاصة بالمؤمنين في الآخرة.", "The Entirely Merciful, the Especially Merciful,"),
        AyahEntity(1, 4, 4, "مَٰلِكِ يَوۡمِ ٱلدِّينِ", "المتصرف وحده في يوم الجزاء والحساب يوم القيامة.", "Sovereign of the Day of Recompense."),
        AyahEntity(1, 5, 5, "إِيَّاكَ نَعۡبُدُ وَإِيَّاكَ نَسۡتَعِينُ", "نخصك وحدك بالعبادة والطاعة، ومنك وحدك نطلب العون والتوفيق في كل أمر.", "It is You we worship and You we ask for help."),
        AyahEntity(1, 6, 6, "ٱهۡدِنَا ٱلصِّرَٰطَ ٱلۡمُسۡتَقِيمَ", "دلّنا وأرشدنا وثبّتنا على الطريق الواضح الموصل إليك وإلى رضوانك.", "Guide us to the straight path."),
        AyahEntity(1, 7, 7, "صِرَٰطَ ٱلَّذِينَ أَنۡعَمۡتَ عَلَيۡهِمۡ غَيۡرِ ٱلۡمَغۡضُوبِ عَلَيۡهِمۡ وَلَا ٱلضَّآلِّينَ", "طريق الصالحين الذين أنعمت عليهم بالهداية، لا طريق من غضبت عليهم ولا من تاهوا عن الحق.", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray."),

        // Al-Asr (103) - global 6177..6179
        AyahEntity(103, 1, 6177, "وَٱلۡعَصۡرِ", "أقسم الله تعالى بالزمان والوقت لعظم قيمته في حياة الإنسان.", "By time,"),
        AyahEntity(103, 2, 6178, "إِنَّ ٱلۡإِنسَٰنَ لَفِي خُسۡرٍ", "إن الإنسان في نقصان وخسارة إن ضيّع عمره بعيداً عن طاعة الله.", "Indeed, mankind is in loss,"),
        AyahEntity(103, 3, 6179, "إِلَّا ٱلَّذِينَ ءَامَنُواْ وَعَمِلُواْ ٱلصَّٰلِحَٰتِ وَتَوَاصَوۡاْ بِٱلۡحَقِّ وَتَوَاصَوۡاْ بِٱلصَّبۡرِ", "إلا المؤمنين الذين يعملون الخير ويتناصحون بالحق والصبر.", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience."),

        // Al-Kawthar (108) - global 6205..6207
        AyahEntity(108, 1, 6205, "إِنَّآ أَعۡطَيۡنَٰكَ ٱلۡكَوۡثَرَ", "إنا وهبناك أيها النبي الخير الكثير في الدنيا والآخرة ونهر الكوثر في الجنة.", "Indeed, We have granted you Al-Kawthar."),
        AyahEntity(108, 2, 6206, "فَصَلِّ لِرَبِّكَ وَٱنۡحَرۡ", "فداوم على الصلاة شكراً لربك وأخلص له في عبادتك.", "So pray to your Lord and sacrifice."),
        AyahEntity(108, 3, 6207, "إِنَّ شَانِئَكَ هُوَ ٱلۡأَبۡتَرُ", "إن مبغضك هو المقطوع عن كل خير وذكر حسن.", "Indeed, your enemy is the one cut off."),

        // An-Nasr (110) - global 6214..6216
        AyahEntity(110, 1, 6214, "إِذَا جَآءَ نَصۡرُ ٱللَّهِ وَٱلۡفَتۡحُ", "إذا تمّ لك نصر الله تعالى وفتح لك طريق الحق.", "When the victory of Allah has come and the conquest,"),
        AyahEntity(110, 2, 6215, "وَرَأَيۡتَ ٱلنَّاسَ يَدۡخُلُونَ فِي دِينِ ٱللَّهِ أَفۡوَاجٗا", "ورأيت الناس يقبلون على الإسلام جماعات كثيرة.", "And you see the people entering into the religion of Allah in multitudes,"),
        AyahEntity(110, 3, 6216, "فَسَبِّحۡ بِحَمۡدِ رَبِّكَ وَٱسۡتَغۡفِرۡهُۚ إِنَّهُۥ كَانَ تَوَّابَۢا", "فنزّه الله واشكره على نعمه واستغفره إنه كثير القبول للتوبة.", "Then exalt [Him] with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance."),

        // Al-Ikhlas (112) - global 6222..6225
        AyahEntity(112, 1, 6222, "قُلۡ هُوَ ٱللَّهُ أَحَدٌ", "قل أيها النبي: هو الله الواحد المتفرد بالكمال والألوهية.", "Say, He is Allah, [who is] One,"),
        AyahEntity(112, 2, 6223, "ٱللَّهُ ٱلصَّمَدُ", "الله السيد الذي يقصد في جميع الحوائج ولا يحتاج لأحد.", "Allah, the Eternal Refuge."),
        AyahEntity(112, 3, 6224, "لَمۡ يَلِدۡ وَلَمۡ يُولَدۡ", "ليس له ولد ولم يولد من أب أو أم.", "He neither begets nor is born,"),
        AyahEntity(112, 4, 6225, "وَلَمۡ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ", "وليس له مثيل ولا شبيه ولا مساوٍ في عظمته.", "Nor is there to Him any equivalent."),

        // Al-Falaq (113) - global 6226..6230
        AyahEntity(113, 1, 6226, "قُلۡ أَعُوذُ بِرَبِّ ٱلۡفَلَقِ", "قل: أعتصم وأحتمي برب الصبح الذي يفلق الظلام بالنور.", "Say, I seek refuge in the Lord of daybreak"),
        AyahEntity(113, 2, 6227, "مِن شَرِّ مَا خَلَقَ", "من شر جميع المخلوقات المؤذية.", "From the evil of that which He created"),
        AyahEntity(113, 3, 6228, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "ومن شر الليل المظلم إذا اشتد ظلامه.", "And from the evil of darkness when it settles"),
        AyahEntity(113, 4, 6229, "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِي ٱلۡعُقَدِ", "ومن شر الأذى والسحر وأهله.", "And from the evil of the blowers in knots"),
        AyahEntity(113, 5, 6230, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "ومن شر الحاسد الذي يتمنى زوال النعمة عن غيره.", "And from the evil of an envier when he envies."),

        // An-Nas (114) - global 6231..6236
        AyahEntity(114, 1, 6231, "قُلۡ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "قل: أحتمي وألجأ إلى رب الناس وخالقهم ومربيهم.", "Say, I seek refuge in the Lord of mankind,"),
        AyahEntity(114, 2, 6232, "مَلِكِ ٱلنَّاسِ", "ملك الناس الحاكم بأمره عليهم جميعاً.", "The Sovereign of mankind."),
        AyahEntity(114, 3, 6233, "إِلَٰهِ ٱلنَّاسِ", "معبود الناس بحق لا معبود سواه.", "The God of mankind,"),
        AyahEntity(114, 4, 6234, "مِن شَرِّ ٱلۡوَسۡوَاسِ ٱلۡخَنَّاسِ", "من شر الشيطان الذي يوسوس ثم يختفي عند ذكر الله.", "From the evil of the retreating whisperer -"),
        AyahEntity(114, 5, 6235, "ٱلَّذِي يُوَسۡوِسُ فِي صُدُورِ ٱلنَّاسِ", "الذي يلقي الخواطر السيئة في قلوب البشر.", "Who whispers [evil] into the breasts of mankind -"),
        AyahEntity(114, 6, 6236, "مِنَ ٱلۡجِنَّةِ وَٱلنَّاسِ", "سواء كان هذا الوسواس من شياطين الجن أو الإنس.", "From among the jinn and mankind.")
    )
}
