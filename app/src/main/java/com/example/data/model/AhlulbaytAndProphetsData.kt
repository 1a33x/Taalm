package com.example.data.model

import com.example.i18n.AppLanguage

enum class AhlulbaytSectionTab {
    AHLULBAYT,
    ULUL_AZM,
    ALL_PROPHETS
}

enum class InfallibleRole {
    PROPHET,
    SAYYIDA_FATIMA,
    IMAM,
    IMAM_MAHDI
}

data class InfallibleBiography(
    val id: Int,
    val badgeNumber: String,
    val role: InfallibleRole,
    val nameAr: String,
    val nameEn: String,
    val nameFa: String,
    val titleAr: String,
    val kunyahAr: String,
    val fatherAr: String,
    val motherAr: String,
    val birthPlaceAr: String,
    val birthYearAr: String,
    val deathDateAr: String,
    val burialPlaceAr: String,
    val bioAr: String,
    val bioEn: String,
    val bioFa: String,
    val quoteAr: String
) {
    fun displayName(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.EN -> nameEn
        AppLanguage.FA -> nameFa
    }

    fun displayBio(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> bioAr
        AppLanguage.EN -> bioEn
        AppLanguage.FA -> bioFa
    }
}

data class UlulAzmProphet(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val nameFa: String,
    val epithetAr: String,
    val scriptureAr: String,
    val eraAr: String,
    val bioAr: String,
    val bioEn: String,
    val bioFa: String,
    val lessonAr: String
) {
    fun displayName(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.EN -> nameEn
        AppLanguage.FA -> nameFa
    }

    fun displayBio(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> bioAr
        AppLanguage.EN -> bioEn
        AppLanguage.FA -> bioFa
    }
}

data class ProphetListItem(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val nameFa: String,
    val birthPlaceAr: String,
    val birthPlaceEn: String,
    val birthPlaceFa: String,
    val peopleOrRoleAr: String,
    val bioAr: String
) {
    fun displayName(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.EN -> nameEn
        AppLanguage.FA -> nameFa
    }

    fun displayBirthPlace(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> birthPlaceAr
        AppLanguage.EN -> birthPlaceEn
        AppLanguage.FA -> birthPlaceFa
    }
}

object AhlulbaytAndProphetsData {

    val ahlulbaytIntroAr =
        "أهل البيت (عليهم السلام) هم العِترة الطاهرة التي أذهب الله عنهم الرجس وطهّرهم تطهيراً في آية التطهير (الأحزاب: 33)، وهم أربعة عشر معصوماً: النبي محمد ﷺ وابنته السيدة فاطمة الزهراء (ع) والأئمة الاثنا عشر أولهم الإمام علي (ع) وآخرهم الإمام المهدي (عج)."

    val ululAzmIntroAr =
        "أولو العزم من الرسل هم أعظم خمسة أنبياء اختصّهم الله برسالات شاملة وصبر عظيم وثبات لا يتزعزع أمام الشدائد، وقد ذُكروا في القرآن الكريم في سورة الأحقاف وسورة الشورى."

    val infallibles: List<InfallibleBiography> = listOf(
        InfallibleBiography(
            id = 1,
            badgeNumber = "ﷺ",
            role = InfallibleRole.PROPHET,
            nameAr = "النبي محمد بن عبد الله (صلى الله عليه وآله وسلم)",
            nameEn = "Prophet Muhammad ibn Abdullah (s)",
            nameFa = "حضرت محمد بن عبدالله (ص)",
            titleAr = "خاتم الأنبياء والمرسلين • المصطفى • الرحمة المهداة",
            kunyahAr = "أبو القاسم",
            fatherAr = "عبد الله بن عبد المطلب",
            motherAr = "آمنة بنت وهب",
            birthPlaceAr = "مكة المكرمة",
            birthYearAr = "17 ربيع الأول (عام الفيل — 570 ميلادي)",
            deathDateAr = "28 صفر سنة 11 هجريـ",
            burialPlaceAr = "المدينة المنورة (المسجد النبوي الشريف)",
            bioAr = "سيد الخلق وخاتم النبيين، نشأ صادقاً أميناً يتيماً في كنف جده عبد المطلب ثم عمه أبي طالب (ع). نزل عليه الوحي بالقرآن الكريم وهو في الأربعين من عمره، فدعا إلى توحيد الله والعدل والرحمة ومكارم الأخلاق، وبنى دولة الإسلام في المدينة المنورة، وترك للأمة الثقلين: كتاب الله وعترته أهل بيته.",
            bioEn = "The final Messenger of Allah, known before prophethood as Al-Sadiq Al-Amin. He received the Holy Quran at age 40, spread monotheism, mercy, and justice, and left behind the Two Weighty Things: the Quran and his Ahlulbayt.",
            bioFa = "خاتم پیامبران الهی و اسوه رحمت و اخلاق. در چهل‌سالگی به پیامبری مبعوث شد و قرآن کریم را به بشریت رساند و دو امانت گرانبها یعنی قرآن و اهل بیت (ع) را به یادگار گذاشت.",
            quoteAr = "«إني تارك فيكم الثقلين: كتاب الله وعترتي أهل بيتي، ما إن تمسكتم بهما لن تضلوا بعدي أبداً»"
        ),
        InfallibleBiography(
            id = 2,
            badgeNumber = "س",
            role = InfallibleRole.SAYYIDA_FATIMA,
            nameAr = "السيدة فاطمة الزهراء (عليها السلام)",
            nameEn = "Sayyida Fatima al-Zahra (sa)",
            nameFa = "حضرت فاطمه زهرا (س)",
            titleAr = "سيدة نساء العالمين • البتول • الصدّيقة الكبرى • أم أبيها",
            kunyahAr = "أم الحسنين",
            fatherAr = "النبي محمد بن عبد الله ﷺ",
            motherAr = "السيدة خديجة بنت خويلد (ع)",
            birthPlaceAr = "مكة المكرمة",
            birthYearAr = "20 جمادى الآخرة سنة 5 بعد البعثة (615 ميلادي)",
            deathDateAr = "3 جمادى الآخرة (أو 13 جمادى الأولى) سنة 11 هجريـ",
            burialPlaceAr = "المدينة المنورة (مخفيّ القبر)",
            bioAr = "بضعة النبي ﷺ وزوجة الإمام علي (ع) وأم الحسنين وزينب وأم كلثوم، وأحد أصحاب الكساء في آية التطهير. جمعت بين العبادة الخالصة والعفة والكرم والعلم والشجاعة في الدفاع عن الحق والولاية، وخلّدت خطبتها الفدكية ومناجاتها وتسبيحها المبارك.",
            bioEn = "Daughter of Prophet Muhammad (s), wife of Imam Ali (as), mother of Imams Hasan and Husayn (as), and Leader of the Women of the Worlds. She embodied purity, devotion, generosity, and courage.",
            bioFa = "دختر پیامبر اکرم (ص)، همسر امام علی (ع) و مادر امام حسن و امام حسین (ع). بانوی برگزیده جهانیان و الگوی کمال، عبادت، بخشش و دفاع از حق و ولایت.",
            quoteAr = "«جعل الله الإيمان تطهيراً لكم من الشرك، والصلاة تنزيهاً لكم عن الكبر»"
        ),
        InfallibleBiography(
            id = 3,
            badgeNumber = "1",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام علي بن أبي طالب (عليه السلام)",
            nameEn = "Imam Ali ibn Abi Talib (as)",
            nameFa = "امام علی بن ابی‌طالب (ع)",
            titleAr = "أمير المؤمنين • المرتضى • حيدر • يعسوب الدين",
            kunyahAr = "أبو الحسن / أبو تراب",
            fatherAr = "أبو طالب بن عبد المطلب (ع)",
            motherAr = "فاطمة بنت أسد (ع)",
            birthPlaceAr = "داخل الكعبة المشرفة — مكة المكرمة",
            birthYearAr = "13 رجب قبل البعثة بعشر سنين (600 ميلادي)",
            deathDateAr = "21 رمضان سنة 40 هجريـ (استشهد بضربة عبد الرحمن بن ملجم في مسجد الكوفة)",
            burialPlaceAr = "النجف الأشرف — العراق",
            bioAr = "أول الأئمة المعصومين وابن عم النبي ﷺ وزوج الزهراء (ع) ووصي رسول الله بنصّ الغدير. وُلد داخل جوف الكعبة المشرفة، وتربّى في حجر النبي ﷺ، وكان أشجع الأبطال وأعلم الأمة وأعدل الحكّام. ترك للبشرية كنز نهج البلاغة من خطب ورسائل وحِكم خالدة.",
            bioEn = "First Imam, cousin and successor of Prophet Muhammad (s), famously born inside the Kaaba. Renowned for unmatched courage, justice, eloquence, and wisdom compiled in Nahj al-Balagha.",
            bioFa = "نخستین امام معصوم، پسرعمو و جانشین پیامبر (ص) که درون کعبه به دنیا آمد. اسوه شجاعت، عدالت، علم و عبادت و صاحب کتاب ماندگار نهج‌البلاغه.",
            quoteAr = "«الناس صنفان: إمّا أخٌ لك في الدين، أو نظيرٌ لك في الخلق»"
        ),
        InfallibleBiography(
            id = 4,
            badgeNumber = "2",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام الحسن بن علي (عليه السلام)",
            nameEn = "Imam al-Hasan al-Mujtaba (as)",
            nameFa = "امام حسن مجتبی (ع)",
            titleAr = "المجتبى • السبط الأكبر • كريم أهل البيت • سيد شباب أهل الجنة",
            kunyahAr = "أبو محمد",
            fatherAr = "الإمام علي بن أبي طالب (ع)",
            motherAr = "السيدة فاطمة الزهراء (ع)",
            birthPlaceAr = "المدينة المنورة",
            birthYearAr = "15 رمضان سنة 3 هجريـ (625 ميلادي)",
            deathDateAr = "7 صفر (أو 28 صفر) سنة 50 هجريـ (استشهد مسموماً)",
            burialPlaceAr = "البقيع الغرقد — المدينة المنورة",
            bioAr = "ثاني الأئمة الأطهار وأكبر سبطي رسول الله ﷺ، عُرف بالكرم الواسع والحلم النادر وحب المساكين حتى قاسم ماله لله مرتين. حافظ على الإسلام وحقن دماء المسلمين بحكمته البالغة في صلح الحسن، وكشف زيف الحكم الأموي.",
            bioEn = "Second Imam and elder grandson of Prophet Muhammad (s). Known as the Generous One of Ahlulbayt for his immense patience, charity, and wise peace treaty that protected the Muslim community.",
            bioFa = "دومین امام معصوم و سبط اکبر پیامبر (ص). معروف به کریم اهل بیت به سبب بخشش بی‌نظیر، حلم، صبر و تدبیر حکیمانه در حفظ دین اسلام.",
            quoteAr = "«أعظم القرب إلى الله قضاء حوائج الإخوان وإدخال السرور على قلوبهم»"
        ),
        InfallibleBiography(
            id = 5,
            badgeNumber = "3",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام الحسين بن علي (عليه السلام)",
            nameEn = "Imam al-Husayn (as)",
            nameFa = "امام حسین (ع)",
            titleAr = "سيد الشهداء • أبو عبد الله • السبط الأصغر • الثائر ضد الظلم",
            kunyahAr = "أبو عبد الله",
            fatherAr = "الإمام علي بن أبي طالب (ع)",
            motherAr = "السيدة فاطمة الزهراء (ع)",
            birthPlaceAr = "المدينة المنورة",
            birthYearAr = "3 شعبان سنة 4 هجريـ (626 ميلادي)",
            deathDateAr = "10 محرم (عاشوراء) سنة 61 هجريـ (استشهد في واقعة الطف بكربلاء)",
            burialPlaceAr = "كربلاء المقدسة — العراق",
            bioAr = "ثالث الأئمة المعصومين وريحانة رسول الله ﷺ، نهض يوم عاشوراء في كربلاء مع أهل بيته وأصحابه الأوفياء لإصلاح أمة جده ورفض الذل والطغيان. قدّم أعظم تضحية في التاريخ لتبقى كلمة الحق والكرامة والإنسانية خالدة إلى يوم القيامة.",
            bioEn = "Third Imam and Master of Martyrs. In Karbala (61 AH), he stood fearlessly against tyranny with his family and loyal companions to revive truth, dignity, and moral courage for all humanity.",
            bioFa = "سومین امام معصوم و سیدالشهدا. در عاشورای سال ۶۱ هجری در کربلا برای احیای دین جدش و ایستادگی برابر ظلم قیام کرد و جاودانه شد.",
            quoteAr = "«هيهات منّا الذلّة! إنّي لم أخرج أشِراً ولا بَطِراً وإنّما خرجتُ لطلب الإصلاح في أمة جدي»"
        ),
        InfallibleBiography(
            id = 6,
            badgeNumber = "4",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام علي بن الحسين السجاد (عليه السلام)",
            nameEn = "Imam Ali ibn al-Husayn al-Sajjad (as)",
            nameFa = "امام علی بن حسین سجاد (ع)",
            titleAr = "زين العابدين • السجاد • سيد الساجدين",
            kunyahAr = "أبو محمد / أبو الحسن",
            fatherAr = "الإمام الحسين بن علي (ع)",
            motherAr = "السيدة شهربانو (ع)",
            birthPlaceAr = "المدينة المنورة",
            birthYearAr = "5 شعبان سنة 38 هجريـ (658 ميلادي)",
            deathDateAr = "25 محرم سنة 95 هجريـ (استشهد مسموماً)",
            burialPlaceAr = "البقيع الغرقد — المدينة المنورة",
            bioAr = "رابع الأئمة الأطهار، شهد مأساة كربلاء مريضاً فحفظ الله به نسل الإمامة. أدّى دوراً رسالياً عظيماً بعد عاشوراء في حفظ رسالة الحسين عبر خطبه الشجاعة في الكوفة والشام، وخلّف تراثاً روحياً خالداً هو الصحيفة السجادية ورسالة الحقوق.",
            bioEn = "Fourth Imam who survived Karbala to carry forward its message. Revered for deep worship and spiritual mastery, he authored Al-Sahifa al-Sajjadiyya and the Treatise on Rights.",
            bioFa = "چهارمین امام معصوم و زین‌العابدین. پیام عاشورا را با خطبه‌های روشنگر و دعاهای عمیق حفظ کرد و یادگارهای بی‌نظیری چون صحیفه سجادیه و رساله حقوق به جای گذاشت.",
            quoteAr = "«أدّ حقوق الله وحقوق العباد، فكلّ ذي حقّ عليك له حق»"
        ),
        InfallibleBiography(
            id = 7,
            badgeNumber = "5",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام محمد بن علي الباقر (عليه السلام)",
            nameEn = "Imam Muhammad al-Baqir (as)",
            nameFa = "امام محمد باقر (ع)",
            titleAr = "باقر علوم الأولين والآخرين • الشاكر • الهادي",
            kunyahAr = "أبو جعفر",
            fatherAr = "الإمام علي بن الحسين السجاد (ع)",
            motherAr = "السيدة فاطمة بنت الإمام الحسن المجتبى (ع)",
            birthPlaceAr = "المدينة المنورة",
            birthYearAr = "1 رجب سنة 57 هجريـ (676 ميلادي)",
            deathDateAr = "7 ذي الحجة سنة 114 هجريـ (استشهد مسموماً)",
            burialPlaceAr = "البقيع الغرقد — المدينة المنورة",
            bioAr = "خامس الأئمة الأطهار، التقى فيه شرف السبطين فكان أبوه حسينياً وأمه حسنية. لقّبه النبي ﷺ بـ«الباقر» لأنه يبقر العلم بقراً ويكشف دقائقه. أسّس النهضة العلمية الكبرى في المدينة المنورة وربّى كبار العلماء في التفسير والفقه والعقيدة.",
            bioEn = "Fifth Imam, honored as Al-Baqir (the Splitter of Knowledge) for unlocking deep fields of Islamic theology, Quranic exegesis, and jurisprudence.",
            bioFa = "پنجمین امام معصوم که از هر دو سو به امام حسن و امام حسین (ع) می‌رسد. بنیادگذار نهضت بزرگ علمی و فقهی اهل بیت (ع).",
            quoteAr = "«ما عُبد الله بشيء أفضل من عفة بطن وفرج، والكلمة الطيبة صدقة»"
        ),
        InfallibleBiography(
            id = 8,
            badgeNumber = "6",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام جعفر بن محمد الصادق (عليه السلام)",
            nameEn = "Imam Ja'far al-Sadiq (as)",
            nameFa = "امام جعفر صادق (ع)",
            titleAr = "الصادق • الفاضل • مؤسس المدرسة الجعفرية",
            kunyahAr = "أبو عبد الله",
            fatherAr = "الإمام محمد الباقر (ع)",
            motherAr = "السيدة أم فروة بنت القاسم (ع)",
            birthPlaceAr = "المدينة المنورة",
            birthYearAr = "17 ربيع الأول سنة 83 هجريـ (702 ميلادي)",
            deathDateAr = "25 شوال سنة 148 هجريـ (استشهد مسموماً)",
            burialPlaceAr = "البقيع الغرقد — المدينة المنورة",
            bioAr = "سادس الأئمة المعصومين ومُحيي الفقه الجعفري الشيعي. بلغ عدد تلامذته نحو أربعة آلاف عالم وراوٍ في الفقه والحديث والطب والكيمياء والفلك (ومنهم جابر بن حيان). رسّخ أصول الدين ومعالم الشريعة بوضوح ومنهج علمي باهر.",
            bioEn = "Sixth Imam and founder of the great scholarly academy of Medina, teaching thousands of scholars in jurisprudence, ethics, medicine, and chemistry (including Jabir ibn Hayyan).",
            bioFa = "ششمین امام معصوم و رئیس مذهب جعفری. بیش از چهار هزار شاگرد در فقه، حدیث، کلام و علوم طبیعی مانند شیمی و طب پرورش داد.",
            quoteAr = "«كونوا دعاةً للناس بغير ألسنتكم، ليروا منكم الورع والاجتهاد والصلاة والخير»"
        ),
        InfallibleBiography(
            id = 9,
            badgeNumber = "7",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام موسى بن جعفر الكاظم (عليه السلام)",
            nameEn = "Imam Musa al-Kazim (as)",
            nameFa = "امام موسی کاظم (ع)",
            titleAr = "الكاظم • باب الحوائج • العبد الصالح",
            kunyahAr = "أبو الحسن الأول / أبو إبراهيم",
            fatherAr = "الإمام جعفر الصادق (ع)",
            motherAr = "السيدة حميدة البربرية (ع)",
            birthPlaceAr = "الأبواء (بين مكة والمدينة)",
            birthYearAr = "7 صفر سنة 128 هجريـ (745 ميلادي)",
            deathDateAr = "25 رجب سنة 183 هـ (استشهد مسموماً في سجن السندي بن شاهك ببغداد)",
            burialPlaceAr = "الكاظمية المقدسة — بغداد، العراق",
            bioAr = "سابع الأئمة الأطهار، لُقّب بالكاظم لشدة حلمه وكظمه للغيظ وإحسانه حتى إلى من يؤذيه. قضى سنوات طويلة في سجون الظلم صابراً محتسباً محافظاً على رسالته وهوية الأمة، وقُصده المؤمنون منذ قرون كـ«باب الحوائج».",
            bioEn = "Seventh Imam, honored as Al-Kazim (He Who Restrains Anger) and Bab al-Hawa'ij. He endured years of imprisonment with unshakeable patience, worship, and generosity.",
            bioFa = "هفتمین امام معصوم، ملقب به کاظم و باب‌الحوائج. با صبر، حلم و عبادت بی‌مانند سال‌های سخت زندان را پشت سر گذاشت و هدایت امت را حفظ کرد.",
            quoteAr = "«ليس منا من لم يحاسب نفسه في كل يوم»"
        ),
        InfallibleBiography(
            id = 10,
            badgeNumber = "8",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام علي بن موسى الرضا (عليه السلام)",
            nameEn = "Imam Ali al-Rida (as)",
            nameFa = "امام علی بن موسی‌الرضا (ع)",
            titleAr = "الرضا • شمس الشموس • ضامن الآهو • عالم آل محمد",
            kunyahAr = "أبو الحسن الثاني",
            fatherAr = "الإمام موسى الكاظم (ع)",
            motherAr = "السيدة نجمة (تكتم) (ع)",
            birthPlaceAr = "المدينة المنورة",
            birthYearAr = "11 ذي القعدة سنة 148 هجريـ (765 ميلادي)",
            deathDateAr = "آخر صفر (أو 17 صفر) سنة 203 هجريـ (استشهد مسموماً في طوس)",
            burialPlaceAr = "مشهد المقدسة — خراسان، إيران",
            bioAr = "ثامن الأئمة المعصومين، تميز بسعة علمه وحججه الباهرة في مناظراته مع علماء مختلف الأديان والمذاهب، وأخلاقه الرفيعة التي أذهلت القريب والبعيد. أُكره على ولاية العهد لكنه فضح الباطل وحفظ نقاء الإمامة وترك سلسلة الذهب وطب الرضا.",
            bioEn = "Eighth Imam, renowned for brilliant scholarly debates with leaders of diverse faiths, compassion for the weak, and deep spiritual wisdom. Buried in Mashhad, Iran.",
            bioFa = "هشتمین امام معصوم و ضامن آهو. با مناظره‌های علمی درخشان، اخلاق کریمانه و مهربانی با مردم دل‌ها را مجذوب حق ساخت.",
            quoteAr = "«صديق كل امرئ عقله، وعدوّه جهله»"
        ),
        InfallibleBiography(
            id = 11,
            badgeNumber = "9",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام محمد بن علي الجواد (عليه السلام)",
            nameEn = "Imam Muhammad al-Jawad (as)",
            nameFa = "امام محمد جواد (ع)",
            titleAr = "الجواد • التقي • باب المراد",
            kunyahAr = "أبو جعفر الثاني",
            fatherAr = "الإمام علي الرضا (ع)",
            motherAr = "السيدة سبيكة (خيزران) (ع)",
            birthPlaceAr = "المدينة المنورة",
            birthYearAr = "10 رجب سنة 195 هجريـ (811 ميلادي)",
            deathDateAr = "آخر ذي القعدة سنة 220 هجريـ (استشهد مسموماً في بغداد)",
            burialPlaceAr = "الكاظمية المقدسة — بغداد، العراق",
            bioAr = "تاسع الأئمة الأطهار وأصغرهم عمراً عند الاستشهاد، تولّى الإمامة وهو دون الثامنة فبرهن للعالم أن العلم اللدني الإلهي لا يرتبط بكبر السن، وأفحم كبار الفقهاء في مناظراته العلمية الدقيقة، وكان بحراً في الجود والسخاء.",
            bioEn = "Ninth Imam, who assumed leadership at a young age and amazed the greatest scholars of his era with unmatched wisdom, generosity, and eloquence. Buried in Kadhimiya, Baghdad.",
            bioFa = "نهمین امام معصوم و ملقب به جواد و باب‌المراد. در خردسالی به امامت رسید و بزرگ‌ترین فقهای عصر را با علم الهی خود شگفت‌زده کرد.",
            quoteAr = "«الثقة بالله ثمن لكل غالٍ، وسلّم إلى كل عالٍ»"
        ),
        InfallibleBiography(
            id = 12,
            badgeNumber = "10",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام علي بن محمد الهادي (عليه السلام)",
            nameEn = "Imam Ali al-Hadi (as)",
            nameFa = "امام علی نقی هادی (ع)",
            titleAr = "الهادي • النقي • العسكري",
            kunyahAr = "أبو الحسن الثالث",
            fatherAr = "الإمام محمد الجواد (ع)",
            motherAr = "السيدة سمانة المغربية (ع)",
            birthPlaceAr = "صريا (قرب المدينة المنورة)",
            birthYearAr = "15 ذي الحجة (أو 2 رجب) سنة 212 هجريـ (827 ميلادي)",
            deathDateAr = "3 رجب سنة 254 هجريـ (استشهد مسموماً في سامراء)",
            burialPlaceAr = "سامراء المقدسة — العراق",
            bioAr = "عاشر الأئمة المعصومين، قاد الأمة بحكمة فائقة وسط الرقابة الشديدة في سامراء. مهّد لمرحلة الغيبة عبر شبكة الوكلاء الأمناء، وحفظ العقيدة والزيارات المأثورة العظيمة كالزيارة الجامعة الكبرى وزيارة الغدير.",
            bioEn = "Tenth Imam, who guided believers wisely under strict surveillance in Samarra, established the trusted network of representatives, and left profound spiritual supplications including Ziyarat al-Jami'a al-Kabira.",
            bioFa = "دهمین امام معصوم که در شرایط سخت سامرا با تدبیر، شبکه وکلا را سامان داد و میراث گرانبهایی چون زیارت جامعه کبیره را به یادگار گذاشت.",
            quoteAr = "«خير من الخير فاعله، وأجمل من الجميل قائله»"
        ),
        InfallibleBiography(
            id = 13,
            badgeNumber = "11",
            role = InfallibleRole.IMAM,
            nameAr = "الإمام الحسن بن علي العسكري (عليه السلام)",
            nameEn = "Imam al-Hasan al-Askari (as)",
            nameFa = "امام حسن عسکری (ع)",
            titleAr = "العسكري • الزكي • الصامت",
            kunyahAr = "أبو محمد",
            fatherAr = "الإمام علي الهادي (ع)",
            motherAr = "السيدة سوسن (حديث) (ع)",
            birthPlaceAr = "المدينة المنورة",
            birthYearAr = "8 ربيع الثاني سنة 232 هجريـ (846 ميلادي)",
            deathDateAr = "8 ربيع الأول سنة 260 هجريـ (استشهد مسموماً في سامراء)",
            burialPlaceAr = "سامراء المقدسة — العراق",
            bioAr = "حادي عشر الأئمة الأطهار ووالد الإمام المهدي (عج). رغم صعوبة الحصار في سامراء، ربّى كبار الفقهاء والمحدثين، وأعدّ قلوب الشيعة لمرحلة الغيبة الكبرى، وبشّرهم بولادة خاتم الأوصياء وحجة الله على الأرض.",
            bioEn = "Eleventh Imam and father of Imam al-Mahdi (aj). Under intense restriction in Samarra, he trained faithful scholars and prepared the community spiritually for the occultation of the final Imam.",
            bioFa = "یازدهمین امام معصوم و پدر حضرت مهدی (عج). با وجود محدودیت شدید در سامرا، شاگردان بزرگ پرورش داد و شیعیان را برای دوران غیبت آماده کرد.",
            quoteAr = "«إنّ من الفواقر التي تقصم الظهر: إمامٌ إن أحسنتَ لم يشكر، وإن أسأتَ لم يغفر»"
        ),
        InfallibleBiography(
            id = 14,
            badgeNumber = "12",
            role = InfallibleRole.IMAM_MAHDI,
            nameAr = "الإمام محمد بن الحسن المهدي (عجل الله تعالى فرجه الشريف)",
            nameEn = "Imam Muhammad al-Mahdi (aj)",
            nameFa = "حضرت حجت بن الحسن المهدی (عج)",
            titleAr = "القائم المنتظر • صاحب الزمان • الحجة • بقية الله",
            kunyahAr = "أبو القاسم",
            fatherAr = "الإمام الحسن العسكري (ع)",
            motherAr = "السيدة نرجس (ع)",
            birthPlaceAr = "سامراء المقدسة — العراق",
            birthYearAr = "15 شعبان سنة 255 هجريـ (869 ميلادي)",
            deathDateAr = "حيّ يُرزق بإذن الله تعالى — غيبته الصغرى (260–329 هجريـ) والغيبة الكبرى مستمرة حتى يأذن الله بظهوره",
            burialPlaceAr = "حاضر بيننا بإذن الله — يظهر في مكة المكرمة ليملأ الأرض قسطاً وعدلاً",
            bioAr = "ثاني عشر الأئمة المعصومين وخاتم أوصياء رسول الله ﷺ. حيّ محفوظ بإرادة الله كما حفظ الله الخضر وعيسى (ع)، يترقبه المؤمنون في كل زمان ليملأ الأرض قسطاً وعدلاً كما مُلئت ظلماً وجوراً، ووصيتُه الدائمة لأتباعه بالإكثار من الدعاء بتعجيل الفرج والاستقامة على الخير.",
            bioEn = "Twelfth and final Imam, alive by Allah's will in the Major Occultation. He will return to fill the earth with peace, justice, and equity just as it was filled with oppression.",
            bioFa = "دوازدهمین امام معصوم و منجی موعود بشریت. به اذن خداوند زنده و حاضر است و با ظهور خود جهان را پر از عدل و داد خواهد کرد.",
            quoteAr = "«أكثروا الدعاء بتعجيل الفرج، فإن ذلك فرجكم»"
        )
    )

    val ululAzmProphets: List<UlulAzmProphet> = listOf(
        UlulAzmProphet(
            id = 1,
            nameAr = "نبي الله نوح (عليه السلام)",
            nameEn = "Prophet Nuh (Noah) (as)",
            nameFa = "حضرت نوح (ع)",
            epithetAr = "شيخ الأنبياء وأول أولي العزم",
            scriptureAr = "الصحف والشريعة الأولى",
            eraAr = "دعا قومه 950 سنة",
            bioAr = "أول أولي العزم من الرسل، صبر على دعوة قومه ألف سنة إلا خمسين عاماً دون كلل أو يأس رغم السخرية والأذى. أمره الله ببناء السفينة العظيمة، فنجى الله به المؤمنين من الطوفان الكبير، وبدأت البشرية مرحلة جديدة من التوحيد.",
            bioEn = "The first of the Ulul Azm prophets, renowned for extraordinary patience across 950 years of calling his people to Allah and saving the believers aboard the Ark.",
            bioFa = "نخستین پیامبر اولوالعزم که ۹۵۰ سال با صبر بی‌مانند قوم خود را به توحید دعوت کرد و به فرمان خدا کشتی نجات را ساخت.",
            lessonAr = "الصبر الطويل والثبات على الحق مهما قلّ الناصر."
        ),
        UlulAzmProphet(
            id = 2,
            nameAr = "نبي الله إبراهيم (عليه السلام)",
            nameEn = "Prophet Ibrahim (Abraham) (as)",
            nameFa = "حضرت ابراهیم خلیل (ع)",
            epithetAr = "خليل الله وأبو الأنبياء",
            scriptureAr = "صحف إبراهيم",
            eraAr = "القرن 19–20 قبل الميلاد تقريباً",
            bioAr = "إمام الموحّدين وأبو الأنبياء، حطّم الأصنام بالحجة والعقل، فألقي في النار فجعلها الله عليه برداً وسلاماً. بنى مع ابنه إسماعيل (ع) الكعبة المشرفة، وضرب أعظم مثال في التسليم لأمر الله والضيافة والكرم.",
            bioEn = "Friend of Allah (Khalilullah) and father of Prophets. He shattered idolatry with wisdom, survived the fire by Allah's miracle, and rebuilt the Sacred Kaaba with his son Ismail (as).",
            bioFa = "خلیل‌الله و پدر پیامبران، بت‌شکن بزرگ تاریخ که به اذن خدا از آتش نمرود سلامت بیرون آمد و کعبه را به همراه حضرت اسماعیل (ع) بنا کرد.",
            lessonAr = "التوكل الكامل على الله والشجاعة في الدفاع عن التوحيد."
        ),
        UlulAzmProphet(
            id = 3,
            nameAr = "نبي الله موسى (عليه السلام)",
            nameEn = "Prophet Musa (Moses) (as)",
            nameFa = "حضرت موسی کلیم (ع)",
            epithetAr = "كليم الله",
            scriptureAr = "التوراة",
            eraAr = "مصر وطور سيناء",
            bioAr = "كليم الله الذي كلّمه ربه تكليماً عند طور سيناء وأنزل عليه التوراة. وقف بشجاعة أمام فرعون الطاغية وأيّده الله بمعجزات باهرة كالعصا واليد البيضاء وفلق البحر لينجي بني إسرائيل من الظلم والعبودية.",
            bioEn = "The one who spoke directly with Allah (Kalimullah). Sent with the Torah and miraculous signs to confront Pharaoh and free his people from tyranny.",
            bioFa = "کلیم‌الله و صاحب کتاب تورات که با شجاعت برابر فرعون ایستاد و با معجزات الهی قوم خود را از ظلم رهایی بخشید.",
            lessonAr = "الشجاعة في مواجهة الطغيان والثقة بنصر الله."
        ),
        UlulAzmProphet(
            id = 4,
            nameAr = "نبي الله عيسى (عليه السلام)",
            nameEn = "Prophet Isa (Jesus) (as)",
            nameFa = "حضرت عیسی مسیح (ع)",
            epithetAr = "روح الله وكلمته • المسيح",
            scriptureAr = "الإنجيل",
            eraAr = "فلسطين",
            bioAr = "وُلد بمعجزة إلهية من السيدة الطاهرة مريم (ع) وتكلّم في المهد صبياً. أنزل الله عليه الإنجيل وأيّده بالمعجزات كشفاء الأكمه والأبرص وإحياء الموتى بإذن الله. بشّر بنبي الإسلام محمد ﷺ ورفعه الله إليه حيّاً.",
            bioEn = "Born miraculously to Lady Maryam (as), gifted with the Gospel (Injeel) and miracles by Allah's leave. He preached mercy, humility, and foretold Prophet Muhammad (s).",
            bioFa = "روح‌الله و فرزند حضرت مریم (س)، صاحب کتاب انجیل که با اذن خدا بیماران را شفا می‌داد و مردم را به محبت و یکتاپرستی می‌خواند.",
            lessonAr = "الرحمة والتواضع ونشر السلام وذكر الله."
        ),
        UlulAzmProphet(
            id = 5,
            nameAr = "نبينا محمد المصطفى (صلى الله عليه وآله وسلم)",
            nameEn = "Prophet Muhammad (s)",
            nameFa = "حضرت محمد مصطفی (ص)",
            epithetAr = "خاتم الأنبياء وأشرف أولي العزم",
            scriptureAr = "القرآن الكريم",
            eraAr = "مكة والمدينة — القرن السابع الميلادي",
            bioAr = "خاتم الأنبياء والمرسلين وسيد أولي العزم، بُعث رحمةً للعالمين برسالة خالدة عامة لكل زمان ومكان هي الإسلام، وأنزل الله عليه القرآن الكريم المعجزة الباقية إلى يوم القيامة. أتمّ مكارم الأخلاق وأسس حضارة العلم والعدل والإخاء.",
            bioEn = "Seal of the Prophets and greatest of the Ulul Azm. Sent as a mercy to all worlds with the eternal Holy Quran and universal message of justice, knowledge, and compassion.",
            bioFa = "خاتم پیامبران و برترین اولوالعزم که با قرآن کریم برای هدایت همه جهانیان مبعوث شد و اخلاق، علم و عدالت را گسترش داد.",
            lessonAr = "الرحمة، الصدق، الأمانة، وحب العلم ومكارم الأخلاق."
        )
    )

    val allProphetsIntroAr =
        "قائمة الأنبياء والرسل الـ 25 المذكورين في القرآن الكريم بالترتيب الزمني من آدم (عليه السلام) إلى خاتم الأنبياء محمد (صلى الله عليه وآله وسلم) مع مكان الولادة المشهور لكل نبي."

    val allProphets: List<ProphetListItem> = listOf(
        ProphetListItem(
            1, "آدم (عليه السلام)", "Adam (as)", "حضرت آدم (ع)",
            "خُلق في الجنة ثم هبط إلى الأرض (قيل: سرنديب أو مكة)", "Created in Paradise; descended to Earth", "بهشت، سپس هبوط به زمین",
            "أبو البشر وأول الأنبياء",
            "أول إنسان وأول نبي خلقه الله بقدرته وأسجد له الملائكة، ومنه بدأت ذرية البشرية على الأرض."
        ),
        ProphetListItem(
            2, "إدريس (عليه السلام)", "Idris (Enoch) (as)", "حضرت ادریس (ع)",
            "بابل — العراق (وقيل: مصر)", "Babylon, Iraq (or Egypt)", "بابل عراق (یا مصر)",
            "أول من خطّ بالقلم",
            "نبي صدّيق عظيم، رفعه الله مكاناً عليّاً، واشتُهر بالحكمة والعبادة وتعليم الناس الكتابة والخياطة."
        ),
        ProphetListItem(
            3, "نوح (عليه السلام)", "Nuh (Noah) (as)", "حضرت نوح (ع)",
            "الكوفة / أرض العراق (على المشهور)", "Iraq / Kufa region (traditional)", "عراق / منطقه کوفه",
            "أول أولي العزم • شيخ الأنبياء",
            "دعا قومه إلى التوحيد 950 سنة، وبنى السفينة بأمر الله لينجو بها المؤمنون من الطوفان العظيم."
        ),
        ProphetListItem(
            4, "هود (عليه السلام)", "Hud (as)", "حضرت هود (ع)",
            "الأحقاف (جنوب الجزيرة العربية — حضرموت، اليمن)", "Al-Ahqaf, Yemen", "احقاف، یمن",
            "نبي قوم عاد",
            "أُرسل إلى قوم عاد الذين بنوا القصور الضخمة وتكبّروا، فدعاهم إلى عبادة الله وحده."
        ),
        ProphetListItem(
            5, "صالح (عليه السلام)", "Salih (as)", "حضرت صالح (ع)",
            "الحِجر (مدائن صالح — شمال غرب السعودية)", "Al-Hijr, NW Arabia", "حجر (شمال عربستان)",
            "نبي قوم ثمود",
            "أُرسل إلى قوم ثمود وأيّده الله بمعجزة الناقة، فدعاهم إلى التوحيد وترك الطغيان."
        ),
        ProphetListItem(
            6, "إبراهيم (عليه السلام)", "Ibrahim (Abraham) (as)", "حضرت ابراهیم (ع)",
            "أور / كوثى (بابل — العراق)", "Ur / Babylon, Iraq", "اور / بابل عراق",
            "خليل الله • أبو الأنبياء",
            "إمام الموحدين الذي حطّم الأصنام وأنجاه الله من النار، وبنى مع ابنه إسماعيل الكعبة المشرفة."
        ),
        ProphetListItem(
            7, "لوط (عليه السلام)", "Lut (Lot) (as)", "حضرت لوط (ع)",
            "بابل — العراق (وهاجر إلى سدوم قرب البحر الميت)", "Babylon, Iraq (settled near Dead Sea)", "بابل عراق",
            "ابن أخ النبي إبراهيم (ع)",
            "دعا قوم سدوم إلى العفة والطهارة وترك الفاحشة، فنجّاه الله وأهله المؤمنين."
        ),
        ProphetListItem(
            8, "إسماعيل (عليه السلام)", "Ismail (Ishmael) (as)", "حضرت اسماعیل (ع)",
            "فلسطين (أرض كنعان — ثم نشأ في مكة المكرمة)", "Palestine (raised in Mecca)", "فلسطین (رشد در مکه)",
            "الذبيح • جدّ النبي محمد ﷺ",
            "ساعد أباه إبراهيم (ع) في رفع قواعد الكعبة المشرفة، وتفجّرت له عين زمزم المباركة في مكة."
        ),
        ProphetListItem(
            9, "إسحاق (عليه السلام)", "Ishaq (Isaac) (as)", "حضرت اسحاق (ع)",
            "فلسطين (أرض كنعان — الخليل)", "Hebron, Palestine", "خلیل، فلسطین",
            "ابن إبراهيم والسيدة سارة (ع)",
            "وُلد ببشارة إلهية مباركة لأبيه إبراهيم وهو شيخ كبير، وكان من ذريته أنبياء بني إسرائيل."
        ),
        ProphetListItem(
            10, "يعقوب (عليه السلام)", "Yaqub (Jacob) (as)", "حضرت یعقوب (ع)",
            "فلسطين (أرض كنعان)", "Canaan, Palestine", "کنعان، فلسطین",
            "إسرائيل • والد يوسف وإخوته",
            "صبر صبراً جميلاً على فراق ابنه يوسف (ع) حتى جمع الله شمله به في مصر."
        ),
        ProphetListItem(
            11, "يوسف (عليه السلام)", "Yusuf (Joseph) (as)", "حضرت یوسف (ع)",
            "فلسطين (أو حاران شمال الشام/العراق)", "Palestine / Harran", "فلسطین / حران",
            "الصدّيق • نبي مصر",
            "رمز العفة والصبر وحسن التوكل، أنقذ الله به مصر ومن حولها من سنوات القحط."
        ),
        ProphetListItem(
            12, "أيوب (عليه السلام)", "Ayyub (Job) (as)", "حضرت ایوب (ع)",
            "حوران (جنوب سوريا / أرض الشام)", "Hawran, Southern Syria", "حوران، سوریه",
            "ضُرب به المثل في الصبر",
            "ابتُلي بفقد المال والولد والصحة فصبر شاكراً حامداً حتى أبدله الله خيراً وأعظم."
        ),
        ProphetListItem(
            13, "شعيب (عليه السلام)", "Shu'ayb (as)", "حضرت شعیب (ع)",
            "مدين (شمال غرب السعودية / جنوب الأردن)", "Madyan (NW Arabia / S Jordan)", "مدین (شمال عربستان / اردن)",
            "خطيب الأنبياء",
            "دعا قوم مدين إلى الإيمان والعدل وإيفاء المكيال والميزان دون غش أو ظلم."
        ),
        ProphetListItem(
            14, "موسى (عليه السلام)", "Musa (Moses) (as)", "حضرت موسی (ع)",
            "مصر (على ضفاف النيل)", "Egypt", "مصر",
            "كليم الله • صاحب التوراة",
            "أحد أولي العزم الخمسة، أرسله الله إلى فرعون لينقذ بني إسرائيل بمعجزات العصا وفلق البحر."
        ),
        ProphetListItem(
            15, "هارون (عليه السلام)", "Harun (Aaron) (as)", "حضرت هارون (ع)",
            "مصر", "Egypt", "مصر",
            "أخو موسى ووزيره ووصيه",
            "نبي فصيح اللسان، جعله الله وزيراً ومساعداً لأخيه موسى (ع) في حمل الرسالة وتوجيه قومه."
        ),
        ProphetListItem(
            16, "ذو الكفل (عليه السلام)", "Dhul-Kifl (as)", "حضرت ذوالکفل (ع)",
            "العراق / أرض بابل (وقيل: الشام)", "Iraq / Syria region (traditional)", "عراق یا شام",
            "الصابر الوفي بالعهد",
            "مدحه القرآن الكريم بأنه من الصابرين الصالحين الذين أوفوا بعهدهم وقضوا بالعدل."
        ),
        ProphetListItem(
            17, "داود (عليه السلام)", "Dawud (David) (as)", "حضرت داود (ع)",
            "بيت لحم — فلسطين", "Bethlehem, Palestine", "بیت‌لحم، فلسطین",
            "صاحب الزبور • الملك النبي",
            "آتاه الله الملك والحكمة والزبور وحسن الصوت بالتسبيح، وألان له الحديد."
        ),
        ProphetListItem(
            18, "سليمان (عليه السلام)", "Sulayman (Solomon) (as)", "حضرت سلیمان (ع)",
            "القدس (أورشليم) — فلسطين", "Jerusalem, Palestine", "قدس، فلسطین",
            "ابن داود • الملك العظيم",
            "سخّر الله له الريح والجن وعلّمه منطق الطير، فبقي متواضعاً شاكراً لنعم الله."
        ),
        ProphetListItem(
            19, "إلياس (عليه السلام)", "Ilyas (Elijah) (as)", "حضرت الیاس (ع)",
            "بعلبك / أرض الشام (لبنان)", "Baalbek / Levant", "بعلبک، شام (لبنان)",
            "دعا قومه لترك عبادة بعل",
            "وقف بقوة وحجة لإصلاح قومه وإرجاعهم إلى عبادة الله الواحد الأحد."
        ),
        ProphetListItem(
            20, "اليسع (عليه السلام)", "Al-Yasa (Elisha) (as)", "حضرت یسع (ع)",
            "فلسطين / أرض الشام (بانياس)", "Palestine / Levant", "فلسطین / شام",
            "خليفة النبي إلياس (ع)",
            "تابع مسيرة الدعوة إلى التوحيد بعد إلياس (ع) وفضّله الله على العالمين."
        ),
        ProphetListItem(
            21, "يونس (عليه السلام)", "Yunus (Jonah) (as)", "حضرت یونس (ع)",
            "نينوى (الموصل) — العراق", "Nineveh (Mosul), Iraq", "نینوا (موصل)، عراق",
            "ذو النون • صاحب الحوت",
            "سبّح الله في بطن الحوت بـ«لا إله إلا أنت سبحانك إني كنت من الظالمين» فنجّاه الله وآمن قومه."
        ),
        ProphetListItem(
            22, "زكريا (عليه السلام)", "Zakariya (Zechariah) (as)", "حضرت زکریا (ع)",
            "القدس — فلسطين", "Jerusalem, Palestine", "قدس، فلسطین",
            "كافل السيدة مريم (ع)",
            "دعا ربه بخشوع أن يرزقه ولداً صالحاً بعد الكبر، فبشّره الله بابنه يحيى (ع)."
        ),
        ProphetListItem(
            23, "يحيى (عليه السلام)", "Yahya (John) (as)", "حضرت یحیی (ع)",
            "القدس / عين كارم — فلسطين", "Jerusalem, Palestine", "قدس، فلسطین",
            "سيد وحصور ونبي من الصالحين",
            "آتاه الله الحكم صبياً، وعاش زاهداً باراً بوالديه ومدافعاً عن الحق."
        ),
        ProphetListItem(
            24, "عيسى (عليه السلام)", "Isa (Jesus) (as)", "حضرت عیسی (ع)",
            "بيت لحم — فلسطين", "Bethlehem, Palestine", "بیت‌لحم، فلسطین",
            "المسيح • روح الله • صاحب الإنجيل",
            "وُلد بمعجزة من السيدة مريم (ع)، وأيّده الله بالمعجزات وبشّر بخاتم الأنبياء محمد ﷺ."
        ),
        ProphetListItem(
            25, "محمد المصطفى (صلى الله عليه وآله وسلم)", "Muhammad (s)", "حضرت محمد (ص)",
            "مكة المكرمة — الحجاز", "Mecca", "مکه مکرمه",
            "خاتم الأنبياء والمرسلين • صاحب القرآن",
            "سيد الخلق وآخر الأنبياء، بُعث رحمةً للعالمين برسالة الإسلام الخالدة والقرآن الكريم."
        )
    )
}
