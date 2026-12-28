package com.example.data.model

import com.example.i18n.AppLanguage

enum class AdhkarSectionTab {
    MORNING_EVENING,
    ENTER_EXIT,
    WAKE_SLEEP,
    GHUSL,
    TAYAMMUM,
    INVALIDATORS,
    PILLARS
}

enum class AdhkarAnimKind { MORNING_EVENING, ENTER_EXIT, WAKE_SLEEP }

enum class GhuslAnimType { INTENTION, HEAD_NECK, RIGHT_SIDE, LEFT_SIDE }

enum class TayammumAnimType { INTENTION, STRIKE_EARTH, WIPE_FOREHEAD, WIPE_RIGHT_HAND, WIPE_LEFT_HAND }

enum class InvalidatorAnimType {
    URINE_STOOL,
    WIND,
    SLEEP,
    UNCONSCIOUS,
    ISTIHADHA,
    GHUSL_REQUIRED
}

enum class PillarAnimType {
    // Islam pillars (Shia Ja'fari 5)
    SALAH, ZAKAH, SAWM, HAJJ, WILAYAH,
    // Faith pillars (Usool al-Deen 5)
    TAWHEED, ADL, NUBUWWAH, IMAMAH, MAAD
}

data class DhikrItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val titleFa: String,
    val textAr: String,
    val meaningAr: String,
    val meaningEn: String,
    val meaningFa: String,
    val repeatCount: Int = 1,
    val periodTagAr: String? = null
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.EN -> titleEn
        AppLanguage.FA -> titleFa
    }

    fun meaning(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> meaningAr
        AppLanguage.EN -> meaningEn
        AppLanguage.FA -> meaningFa
    }
}

data class GhuslStep(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFa: String,
    val descAr: String,
    val descEn: String,
    val descFa: String,
    val tipAr: String,
    val tipEn: String,
    val tipFa: String,
    val anim: GhuslAnimType
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> titleAr; AppLanguage.EN -> titleEn; AppLanguage.FA -> titleFa
    }
    fun desc(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> descAr; AppLanguage.EN -> descEn; AppLanguage.FA -> descFa
    }
    fun tip(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> tipAr; AppLanguage.EN -> tipEn; AppLanguage.FA -> tipFa
    }
}

data class TayammumStep(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFa: String,
    val descAr: String,
    val descEn: String,
    val descFa: String,
    val tipAr: String,
    val tipEn: String,
    val tipFa: String,
    val anim: TayammumAnimType
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> titleAr; AppLanguage.EN -> titleEn; AppLanguage.FA -> titleFa
    }
    fun desc(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> descAr; AppLanguage.EN -> descEn; AppLanguage.FA -> descFa
    }
    fun tip(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> tipAr; AppLanguage.EN -> tipEn; AppLanguage.FA -> tipFa
    }
}

data class WuduInvalidatorItem(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFa: String,
    val descAr: String,
    val descEn: String,
    val descFa: String,
    val anim: InvalidatorAnimType
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> titleAr; AppLanguage.EN -> titleEn; AppLanguage.FA -> titleFa
    }
    fun desc(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> descAr; AppLanguage.EN -> descEn; AppLanguage.FA -> descFa
    }
}

data class PillarItem(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFa: String,
    val subtitleAr: String,
    val descAr: String,
    val descEn: String,
    val descFa: String,
    val anim: PillarAnimType
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> titleAr; AppLanguage.EN -> titleEn; AppLanguage.FA -> titleFa
    }
    fun desc(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> descAr; AppLanguage.EN -> descEn; AppLanguage.FA -> descFa
    }
}

data class FuruItem(val number: Int, val nameAr: String, val nameEn: String, val nameFa: String)

object AdhkarAndFiqhData {

    val morningEveningAdhkar = listOf(
        DhikrItem(
            id = "me_1",
            titleAr = "آية الكرسي المباركة",
            titleEn = "Ayat al-Kursi",
            titleFa = "آیةالکرسی",
            textAr = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ",
            meaningAr = "حرز عظيم وحفظ من الله تعالى في الصباح والمساء.",
            meaningEn = "A great shield of protection in morning and evening.",
            meaningFa = "حرز و پناه بزرگ الهی در صبح و شام.",
            repeatCount = 1,
            periodTagAr = "صباحاً ومساءً"
        ),
        DhikrItem(
            id = "me_2",
            titleAr = "تسبيحة السيدة فاطمة الزهراء (عليها السلام)",
            titleEn = "Tasbih of Sayyida Fatima (sa)",
            titleFa = "تسبیحات حضرت فاطمه زهرا (س)",
            textAr = "اللَّهُ أَكْبَرُ (34 مرة) — الْحَمْدُ لِلَّهِ (33 مرة) — سُبْحَانَ اللَّهِ (33 مرة)",
            meaningAr = "من أعظم الأذكار المستحبة صباحاً ومساءً وبعد كل صلاة وعند النوم.",
            meaningEn = "Recite 34 Allahu Akbar, 33 Alhamdulillah, 33 Subhanallah.",
            meaningFa = "۳۴ بار الله اکبر، ۳۳ بار الحمد لله، ۳۳ بار سبحان الله.",
            repeatCount = 3,
            periodTagAr = "صباحاً ومساءً"
        ),
        DhikrItem(
            id = "me_3",
            titleAr = "دعاء الصباح",
            titleEn = "Morning Remembrance",
            titleFa = "ذکر صبحگاه",
            textAr = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ رَبِّ الْعَالَمِينَ، اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ هَٰذَا الْيَوْمِ فَتْحَهُ وَنَصْرَهُ وَنُورَهُ وَبَرَكَتَهُ وَهُدَاهُ",
            meaningAr = "يُقال مع بداية الصباح طلباً للخير والبركة والهداية طوال اليوم.",
            meaningEn = "Seeking goodness, light, victory, and guidance for the new day.",
            meaningFa = "طلب خیر، نور، برکت و هدایت در آغاز روز.",
            repeatCount = 1,
            periodTagAr = "صباحاً"
        ),
        DhikrItem(
            id = "me_4",
            titleAr = "دعاء المساء",
            titleEn = "Evening Remembrance",
            titleFa = "ذکر شامگاه",
            textAr = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            meaningAr = "يُقال عند المساء شكراً لله وحفظاً للنفس والأهل.",
            meaningEn = "Evening gratitude and trust in Allah alone.",
            meaningFa = "شکر و توکل به خدای یکتا در هنگام شام.",
            repeatCount = 1,
            periodTagAr = "مساءً"
        ),
        DhikrItem(
            id = "me_5",
            titleAr = "الصلاة على محمد وآل محمد",
            titleEn = "Salawat on the Prophet & His Family",
            titleFa = "صلوات بر محمد و آل محمد",
            textAr = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَآلِ مُحَمَّدٍ وَعَجِّلْ فَرَجَهُمْ",
            meaningAr = "نور وبركة وتوسعة في الرزق واستجابة للدعاء.",
            meaningEn = "Blessings, light, and mercy upon Prophet Muhammad and his purified household.",
            meaningFa = "نور، برکت و موجب اجابت دعا.",
            repeatCount = 10,
            periodTagAr = "صباحاً ومساءً"
        ),
        DhikrItem(
            id = "me_6",
            titleAr = "الاستغفار والتسبيح",
            titleEn = "Seeking Forgiveness",
            titleFa = "استغفار و تسبیح",
            textAr = "أَسْتَغْفِرُ اللَّهَ رَبِّي وَأَتُوبُ إِلَيْهِ — سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            meaningAr = "لتنقية القلب وزيادة الطمأنينة والرحمة في الصباح والمساء.",
            meaningEn = "Purifies the heart and brings calm and mercy.",
            meaningFa = "برای پاکی دل و آرامش روح در صبح و شام.",
            repeatCount = 7,
            periodTagAr = "صباحاً ومساءً"
        )
    )

    val enterExitAdhkar = listOf(
        DhikrItem(
            id = "ee_1",
            titleAr = "دعاء الخروج من المنزل",
            titleEn = "Leaving Home",
            titleFa = "دعای خروج از منزل",
            textAr = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ، تَوَكَّلْتُ عَلَى اللَّهِ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
            meaningAr = "توكّل على الله لحفظك وتوفيقك في كل خطوة خارج المنزل.",
            meaningEn = "Putting your full trust in Allah when stepping outside.",
            meaningFa = "توکل به خدا هنگام خارج شدن از خانه.",
            repeatCount = 1,
            periodTagAr = "خروج"
        ),
        DhikrItem(
            id = "ee_2",
            titleAr = "دعاء الدخول إلى المنزل",
            titleEn = "Entering Home",
            titleFa = "دعای ورود به منزل",
            textAr = "بِسْمِ اللَّهِ وَلَجْنَا وَبِسْمِ اللَّهِ خَرَجْنَا وَعَلَىٰ رَبِّنَا تَوَكَّلْنَا — السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ",
            meaningAr = "ابدأ دخولك بذكر الله والسلام على أهلك لتنزل البركة والسكينة.",
            meaningEn = "Enter in Allah's name and greet your family with peace.",
            meaningFa = "با نام خدا و سلام به خانواده وارد شو تا برکت نازل شود.",
            repeatCount = 1,
            periodTagAr = "دخول"
        ),
        DhikrItem(
            id = "ee_3",
            titleAr = "دعاء دخول المسجد",
            titleEn = "Entering the Mosque",
            titleFa = "دعای ورود به مسجد",
            textAr = "بِسْمِ اللَّهِ وَبِاللَّهِ وَمِنَ اللَّهِ وَإِلَى اللَّهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            meaningAr = "يُستحب تقديم القدم اليمنى عند الدخول وسؤال الله أبواب الرحمة.",
            meaningEn = "Step in with your right foot asking Allah to open His doors of mercy.",
            meaningFa = "با پای راست وارد شو و درهای رحمت خدا را بطلب.",
            repeatCount = 1,
            periodTagAr = "دخول المسجد"
        ),
        DhikrItem(
            id = "ee_4",
            titleAr = "دعاء الخروج من المسجد",
            titleEn = "Leaving the Mosque",
            titleFa = "دعای خروج از مسجد",
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ، اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَآلِ مُحَمَّدٍ",
            meaningAr = "يُستحب تقديم القدم اليسرى عند الخروج وطلب فضل الله ورزقه.",
            meaningEn = "Step out gently with your left foot asking for Allah's bounty.",
            meaningFa = "با پای چپ خارج شو و فضل و روزی خدا را بطلب.",
            repeatCount = 1,
            periodTagAr = "خروج المسجد"
        ),
        DhikrItem(
            id = "ee_5",
            titleAr = "دعاء ركوب السيارة أو السفر",
            titleEn = "Entering a Vehicle / Travel",
            titleFa = "دعای سوار شدن و سفر",
            textAr = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنْقَلِبُونَ",
            meaningAr = "شكر لله على نعمة المركب وطلب السلامة في الطريق.",
            meaningEn = "Gratitude to Allah for safe travel and ease on the road.",
            meaningFa = "شکر خدا برای نعمت سفر و درخواست سلامتی در راه.",
            repeatCount = 1,
            periodTagAr = "سفر"
        )
    )

    val wakeSleepAdhkar = listOf(
        DhikrItem(
            id = "ws_1",
            titleAr = "دعاء الاستيقاظ من النوم",
            titleEn = "Waking Up",
            titleFa = "دعای بیدار شدن از خواب",
            textAr = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            meaningAr = "أول كلمة تشكر بها الله على نعمة الحياة والصباح الجديد.",
            meaningEn = "Praise be to Allah Who gave us life after sleep.",
            meaningFa = "سپاس خدایی را که پس از خواب دوباره به ما حیات بخشید.",
            repeatCount = 1,
            periodTagAr = "استيقاظ"
        ),
        DhikrItem(
            id = "ws_2",
            titleAr = "ذكر ما بعد الاستيقاظ",
            titleEn = "Gratitude Upon Waking",
            titleFa = "شکر هنگام بیداری",
            textAr = "الْحَمْدُ لِلَّهِ الَّذِي رَدَّ عَلَيَّ رُوحِي وَعَافَانِي فِي جَسَدِي وَأَذِنَ لِي بِذِكْرِهِ",
            meaningAr = "شكر على نعمة الصحة والعافية والقدرة على ذكر الله.",
            meaningEn = "Thanking Allah for health, restored spirit, and remembering Him.",
            meaningFa = "سپاس برای سلامتی بدن و توفیق یاد خدا.",
            repeatCount = 1,
            periodTagAr = "استيقاظ"
        ),
        DhikrItem(
            id = "ws_3",
            titleAr = "دعاء قبل النوم",
            titleEn = "Before Going to Sleep",
            titleFa = "دعای قبل از خواب",
            textAr = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا — يَا رَبِّ إِنَّكَ أَنْتَ الْحَافِظُ الْأَمِينُ",
            meaningAr = "يُستحب الوضوء والنوم على الجانب الأيمن وتوجيه الوجه نحو القبلة.",
            meaningEn = "Sleep with Wudu on your right side, trusting Allah to guard you.",
            meaningFa = "با وضو به پهلوی راست بخواب و به خدا توکل کن.",
            repeatCount = 1,
            periodTagAr = "نوم"
        ),
        DhikrItem(
            id = "ws_4",
            titleAr = "تسبيحة الزهراء (عليها السلام) عند النوم",
            titleEn = "Tasbih of Fatima (sa) Before Sleep",
            titleFa = "تسبیحات حضرت زهرا (س) قبل از خواب",
            textAr = "اللَّهُ أَكْبَرُ (34) — الْحَمْدُ لِلَّهِ (33) — سُبْحَانَ اللَّهِ (33)",
            meaningAr = "وصية النبي الأكرم ﷺ لابنته السيدة فاطمة الزهراء عليها السلام لراحة القلب والقوة.",
            meaningEn = "Taught by the Prophet (s) for serenity, strength, and blessed rest.",
            meaningFa = "سفارش پیامبر (ص) به حضرت زهرا (س) برای آرامش و برکت خواب.",
            repeatCount = 1,
            periodTagAr = "نوم"
        ),
        DhikrItem(
            id = "ws_5",
            titleAr = "قراءة سورة الإخلاص والمعوذتين",
            titleEn = "Surah Al-Ikhlas & Protection Surahs",
            titleFa = "سوره توحید و معوذتین",
            textAr = "قُلْ هُوَ اللَّهُ أَحَدٌ... قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ... قُلْ أَعُوذُ بِرَبِّ النَّاسِ...",
            meaningAr = "حفظ من كل سوء وكوابيس بإذن الله تعالى حتى الصباح.",
            meaningEn = "Seeking Allah's protection through the night until morning.",
            meaningFa = "پناه بردن به خدا از هر بدی تا صبح.",
            repeatCount = 3,
            periodTagAr = "نوم"
        )
    )

    val ghuslSteps = listOf(
        GhuslStep(
            id = 1,
            titleAr = "النية وإزالة الحاجب",
            titleEn = "1. Niyyah & Removing Barriers",
            titleFa = "۱. نیت و برطرف کردن مانع",
            descAr = "أنوي في قلبي: أغتسل غسل الجنابة قربةً إلى الله تعالى، وأتأكد من إزالة أي نجاسة أو حاجب يمنع وصول الماء للبشرة.",
            descEn = "Intend in your heart to perform Ghusl al-Janabah purely for Allah, and remove anything blocking water from touching the skin.",
            descFa = "در قلب نیت می‌کنم غسل جنابت انجام دهم قربتاً الی الله و هر مانع رسیدن آب به پوست را برطرف می‌کنم.",
            tipAr = "النية محلها القلب ولا يُشترط التلفظ بها، ويُغني غسل الجنابة عن الوضوء للصلاة!",
            tipEn = "Ghusl al-Janabah suffices for prayer — you do NOT need a separate Wudu afterward!",
            tipFa = "غسل جنابت جایگزین وضو است و بعد از آن برای نماز نیاز به وضو نیست!",
            anim = GhuslAnimType.INTENTION
        ),
        GhuslStep(
            id = 2,
            titleAr = "غسل الرأس والرقبة",
            titleEn = "2. Wash Head & Neck",
            titleFa = "۲. شستن سر و گردن",
            descAr = "في الغسل الترتيبي نبدأ بغسل تمام الرأس والشعر والأذنين والوجه والرقبة بالماء الطاهر من الأعلى إلى الأسفل.",
            descEn = "In sequential (Tarteebi) Ghusl, wash the entire head, hair, face, ears, and neck thoroughly with pure water.",
            descFa = "در غسل ترتیبی ابتدا تمام سر، موها، صورت، گوش‌ها و گردن را با آب پاک می‌شوییم.",
            tipAr = "احرص على وصول الماء إلى جذور الشعر وبشرة الرأس بالكامل.",
            tipEn = "Ensure water reaches all the way to the roots of the hair and scalp.",
            tipFa = "مطمئن شو آب به تمام پوست سر و ریشه موها می‌رسد.",
            anim = GhuslAnimType.HEAD_NECK
        ),
        GhuslStep(
            id = 3,
            titleAr = "غسل الجانب الأيمن",
            titleEn = "3. Wash the Right Side",
            titleFa = "۳. شستن طرف راست بدن",
            descAr = "ثم أغسل الجانب الأيمن من الجسم كاملاً من الكتف والذراع اليمنى نزولاً إلى أخمص القدم اليمنى (مع غسل نصف السرة والعورة على الأحوط).",
            descEn = "Wash the entire right half of the body from the shoulder and right arm down to the sole of the right foot.",
            descFa = "سپس طرف راست بدن را از شانه و دست راست تا کف پای راست کامل می‌شوییم.",
            tipAr = "يُستحب البدء بالجانب الأيمن قبل الأيسر، ويكتمل الترتيب بإيصال الماء لكل جزء.",
            tipEn = "Make sure the whole right side is covered smoothly with water.",
            tipFa = "سعی کن تمام بخش راست بدن بدون جا ماندن نقطه‌ای شسته شود.",
            anim = GhuslAnimType.RIGHT_SIDE
        ),
        GhuslStep(
            id = 4,
            titleAr = "غسل الجانب الأيسر",
            titleEn = "4. Wash the Left Side",
            titleFa = "۴. شستن طرف چپ بدن",
            descAr = "أخيراً أغسل الجانب الأيسر من الجسم كاملاً من الكتف والذراع اليسرى نزولاً إلى أخمص القدم اليسرى. وهكذا يكتمل غسل الجنابة الصحيح!",
            descEn = "Finally, wash the entire left half from the shoulder and left arm down to the sole of the left foot. Your Ghusl is complete!",
            descFa = "در پایان طرف چپ بدن را از شانه و دست چپ تا کف پای چپ کامل می‌شوییم. غسل شما کامل شد!",
            tipAr = "يمكن أيضاً أداء الغسل الارتماسي برمس تمام البدن بالماء الكثير دفعة واحدة بنية الغسل.",
            tipEn = "Note: Immersion (Irtimasi) Ghusl is also valid by submerging the whole body at once.",
            tipFa = "همچنین غسل ارتماسی (فرو بردن یکجای بدن در آب) نیز صحیح است.",
            anim = GhuslAnimType.LEFT_SIDE
        )
    )

    val tayammumSteps = listOf(
        TayammumStep(
            id = 1,
            titleAr = "النية",
            titleEn = "1. Niyyah (Intention)",
            titleFa = "۱. نیت",
            descAr = "عند فقدان الماء أو عدم التمكن من استعماله (كالمرض أو البرد الشديد)، أنوي في قلبي التيمم بدلاً من الوضوء أو الغسل قربةً إلى الله تعالى.",
            descEn = "When water is unavailable or harmful to use, intend Tayammum in place of Wudu or Ghusl purely for Allah.",
            descFa = "هنگام نبودن آب یا عذر شرعی، در قلب نیت می‌کنم تیمم بدل از وضو یا غسل انجام دهم قربتاً الی الله.",
            tipAr = "يجوز التيمم بالتراب الطاهر أو الحجر أو الرمل أو التربة الحسينية الطاهرة.",
            tipEn = "Tayammum is performed on pure earth, stone, sand, or a clean Turbah.",
            tipFa = "تیمم بر خاک پاک، سنگ، شن یا تربت حسینی صحیح است.",
            anim = TayammumAnimType.INTENTION
        ),
        TayammumStep(
            id = 2,
            titleAr = "ضرب الكفين على الأرض الطاهرة",
            titleEn = "2. Strike Both Palms on Earth",
            titleFa = "۲. زدن دو کف دست به زمین پاک",
            descAr = "أضرب بباطن كفّيّ معاً مرةً واحدة على التراب الطاهر أو الحجر أو التربة الحسينية.",
            descEn = "Strike both open palms together once onto pure dry earth, stone, or a Turbah.",
            descFa = "هر دو کف دست را هم‌زمان یک‌بار بر خاک پاک یا سنگ یا مهر می‌زنیم.",
            tipAr = "انفض يديك برفق إن علق بهما تراب كثير ثم ابدأ المسح.",
            tipEn = "Lightly shake off excess dust if needed before wiping.",
            tipFa = "اگر خاک زیادی چسبید، به آرامی دست‌ها را بتکان.",
            anim = TayammumAnimType.STRIKE_EARTH
        ),
        TayammumStep(
            id = 3,
            titleAr = "مسح الجبهة والجبينين",
            titleEn = "3. Wipe the Forehead",
            titleFa = "۳. مسح پیشانی",
            descAr = "أمسح بكلتا الكفين جبهتي وجبينيّ معاً من منبت شعر الرأس نزولاً إلى طرف الأنف الأعلى (مع الحاجبين على الأحوط).",
            descEn = "With both palms, wipe the forehead and sides from the hairline down to the bridge of the nose.",
            descFa = "با هر دو کف دست، پیشانی را از محل رویش مو تا بالای بینی و دو طرف پیشانی مسح می‌کشیم.",
            tipAr = "يكون المسح دائماً من الأعلى إلى الأسفل وبمساحة واضحة.",
            tipEn = "Always wipe smoothly from top to bottom.",
            tipFa = "مسح پیشانی همیشه از بالا به پایین انجام می‌شود.",
            anim = TayammumAnimType.WIPE_FOREHEAD
        ),
        TayammumStep(
            id = 4,
            titleAr = "مسح ظاهر الكف اليمنى",
            titleEn = "4. Wipe Back of Right Hand",
            titleFa = "۴. مسح پشت دست راست",
            descAr = "أضع باطن كفي اليسرى على ظاهر كفي اليمنى وأمسحها من الزند (الرسغ) نزولاً حتى أطراف الأصابع.",
            descEn = "Using the palm of the left hand, wipe the back of the right hand from the wrist to the fingertips.",
            descFa = "با کف دست چپ، پشت دست راست را از مچ تا نوک انگشتان مسح می‌کشیم.",
            tipAr = "تأكد أن يغطي المسح جميع ظاهر الكف والأصابع.",
            tipEn = "Cover the entire back of the hand and fingers.",
            tipFa = "تمام پشت دست تا سر انگشتان باید مسح شود.",
            anim = TayammumAnimType.WIPE_RIGHT_HAND
        ),
        TayammumStep(
            id = 5,
            titleAr = "مسح ظاهر الكف اليسرى",
            titleEn = "5. Wipe Back of Left Hand",
            titleFa = "۵. مسح پشت دست چپ",
            descAr = "أضع باطن كفي اليمنى على ظاهر كفي اليسرى وأمسحها من الزند حتى أطراف الأصابع. وهكذا يكتمل التيمم!",
            descEn = "Using the palm of the right hand, wipe the back of the left hand from the wrist to the fingertips. Tayammum is complete!",
            descFa = "با کف دست راست، پشت دست چپ را از مچ تا نوک انگشتان مسح می‌کشیم. تیمم کامل شد!",
            tipAr = "إذا كان التيمم بدلاً من الغسل يُستحب (على الأحوط) ضربة ثانية لليدين.",
            tipEn = "For Tayammum replacing Ghusl, a second strike for the hands is done as a precaution.",
            tipFa = "در تیمم بدل از غسل، بنابر احتیاط یک‌بار دیگر برای مسح دست‌ها به زمین می‌زنیم.",
            anim = TayammumAnimType.WIPE_LEFT_HAND
        )
    )

    val wuduInvalidators = listOf(
        WuduInvalidatorItem(
            1, "خروج البول أو الغائط", "Urine or Stool", "بول و مدفوع",
            "خروج البول أو الغائط من موضعيهما المعتادين يُبطل الوضوء ويجب تجديده.",
            "Passing urine or stool invalidates Wudu.",
            "خارج شدن بول یا مدفوع وضو را باطل می‌کند.",
            InvalidatorAnimType.URINE_STOOL
        ),
        WuduInvalidatorItem(
            2, "خروج الريح", "Passing Wind", "خارج شدن باد",
            "خروج الريح من الدبر (ولو بصوت خفيف أو بدونه) يُبطل الوضوء.",
            "Passing wind from the rear invalidates Wudu.",
            "خارج شدن باد از معده و روده وضو را باطل می‌کند.",
            InvalidatorAnimType.WIND
        ),
        WuduInvalidatorItem(
            3, "النوم العميق", "Deep Sleep", "خواب عمیق",
            "النوم الذي يغلب على السمع والبصر معاً بحيث لا ترى ولا تسمع ما حولك.",
            "Sleep that overpowers both hearing and sight invalidates Wudu.",
            "خوابی که هم چشم نبیند و هم گوش نشنود وضو را باطل می‌کند.",
            InvalidatorAnimType.SLEEP
        ),
        WuduInvalidatorItem(
            4, "زوال العقل", "Loss of Consciousness", "بیهوشی و زوال عقل",
            "كل ما يُزيل العقل مثل الإغماء أو الجنون أو السُكر يُبطل الوضوء.",
            "Anything causing loss of awareness such as fainting or intoxication.",
            "هر چیزی که عقل را زائل کند مانند بیهوشی یا مستی.",
            InvalidatorAnimType.UNCONSCIOUS
        ),
        WuduInvalidatorItem(
            5, "الاستحاضة", "Istihadha (Irregular Bleeding)", "استحاضه",
            "الاستحاضة عند النساء تُبطل الوضوء وتحتاج إلى طهارة خاصة بحسب مرتبتها.",
            "Irregular bleeding (for women) requires renewed purification per its rule.",
            "استحاضه در بانوان وضو را باطل می‌کند.",
            InvalidatorAnimType.ISTIHADHA
        ),
        WuduInvalidatorItem(
            6, "ما يوجب الغسل", "States Requiring Ghusl", "موجبات غسل",
            "الجنابة والحيض والنفاس ومسّ الميت تُبطل الوضوء وتوجب الغسل الشرعي.",
            "Janabah, Haydh, Nifas, and similar states require Ghusl.",
            "جنابت، حیض، نفاس و مس میت علاوه بر باطل کردن وضو موجب غسل می‌شوند.",
            InvalidatorAnimType.GHUSL_REQUIRED
        )
    )

    // أركان الإسلام الخمسة عند الشيعة (حديث الإمام الباقر عليه السلام)
    val shiaIslamPillars = listOf(
        PillarItem(
            1, "الصلاة", "Salah (Prayer)", "نماز",
            "عمود الدين",
            "أداء الصلوات الخمس اليومية (الصبح، الظهر، العصر، المغرب، العشاء) بخشوع وفي أوقاتها.",
            "The five daily prayers connecting the heart directly to Allah.",
            "اقامه نمازهای پنج‌گانه یومیه با حضور قلب و در وقت خودش.",
            PillarAnimType.SALAH
        ),
        PillarItem(
            2, "الزكاة", "Zakah (Charity)", "زکات",
            "تطهير المال وإعانة المحتاج",
            "إنفاق الحق الواجب في المال لمساعدة الفقراء والمساكين ونشر التكافل.",
            "Obligatory sharing of wealth to support those in need.",
            "پرداخت حق واجب مالی برای یاری نیازمندان و جامعه.",
            PillarAnimType.ZAKAH
        ),
        PillarItem(
            3, "الصوم", "Sawm (Fasting)", "روزه",
            "شهر رمضان المبارك",
            "صيام شهر رمضان من الفجر إلى غروب الشمس (الشرعي) تهذيباً للنفس وتقرباً إلى الله.",
            "Fasting the blessed month of Ramadan with patience and devotion.",
            "روزه گرفتن در ماه مبارک رمضان برای تقوا و نزدیکی به خدا.",
            PillarAnimType.SAWM
        ),
        PillarItem(
            4, "الحج", "Hajj (Pilgrimage)", "حج",
            "زيارة بيت الله الحرام",
            "حج بيت الله الحرام في مكة المكرمة لمن استطاع إليه سبيلاً مرةً في العمر.",
            "Pilgrimage to the Sacred House in Mecca once in a lifetime for those able.",
            "زیارت خانه خدا در مکه مکرمه برای کسی که استطاعت دارد.",
            PillarAnimType.HAJJ
        ),
        PillarItem(
            5, "الولاية", "Wilayah (Allegiance)", "ولایت",
            "مودّة وطاعة أهل البيت (ع)",
            "الإيمان بولاية ومحبة وطاعة النبي محمد ﷺ وأهل بيته الطاهرين عليهم السلام، وهي أعظم ما نودي به.",
            "Love, loyalty, and following the guidance of the Prophet (s) and his purified Ahlulbayt (as).",
            "محبت، پیروی و اعتقاد به ولایت پیامبر (ص) و اهل بیت طاهرین (ع).",
            PillarAnimType.WILAYAH
        )
    )

    // أصول الدين الخمسة — أركان الإيمان الشيعية
    val shiaFaithPillars = listOf(
        PillarItem(
            1, "التوحيد", "Tawheed (Oneness of God)", "توحید",
            "الله واحد لا شريك له",
            "الاعتقاد بأن الله تعالى واحد أحد، خالق الكون، ليس له شريك ولا شبيه ولا مثيل.",
            "Belief that Allah is One, Unique, and without partner or equal.",
            "اعتقاد به یگانگی خداوند متعال که هیچ شریک و مانندی ندارد.",
            PillarAnimType.TAWHEED
        ),
        PillarItem(
            2, "العدل", "Adl (Divine Justice)", "عدالت",
            "الله عادل حكيم",
            "الاعتقاد بأن الله تعالى عادل في أفعاله وحكمته، لا يظلم أحداً ولا يفعل إلا الخير والحق.",
            "Belief that Allah is perfectly Just and Wise and never wrongs anyone.",
            "اعتقاد به عدالت و حکمت مطلق خداوند که به هیچ‌کس ظلم نمی‌کند.",
            PillarAnimType.ADL
        ),
        PillarItem(
            3, "النبوة", "Nubuwwah (Prophethood)", "نبوت",
            "هداية الله للبشر",
            "الاعتقاد بأن الله بعث الأنبياء لهداية الناس، وخاتمهم وسيدهم محمد بن عبد الله ﷺ.",
            "Belief in Allah's Prophets, sealed by Prophet Muhammad (s).",
            "اعتقاد به پیامبران الهی و خاتمیت پیامبر اکرم حضرت محمد (ص).",
            PillarAnimType.NUBUWWAH
        ),
        PillarItem(
            4, "الإمامة", "Imamah (Leadership)", "امامت",
            "الأئمة الاثنا عشر (ع)",
            "الاعتقاد بأن الله نصّب بعد النبي ﷺ اثني عشر إماماً معصوماً لحفظ الدين وهداية الأمة، أولهم الإمام علي (ع) وآخرهم الإمام المهدي (عج).",
            "Belief in the twelve divinely appointed Imams of Ahlulbayt (as) beginning with Imam Ali (as) and culminating in Imam al-Mahdi (aj).",
            "اعتقاد به دوازده امام معصوم (ع) از امام علی (ع) تا حضرت مهدی (عج).",
            PillarAnimType.IMAMAH
        ),
        PillarItem(
            5, "المعاد", "Ma'ad (Resurrection)", "معاد",
            "اليوم الآخر والحساب",
            "الاعتقاد بالبعث بعد الموت واليوم الآخر والحساب والعدل الإلهي والجنة والنار.",
            "Belief in the Day of Judgment, resurrection, accountability, Paradise, and justice.",
            "اعتقاد به زنده شدن پس از مرگ، روز قیامت، حساب و جزا.",
            PillarAnimType.MAAD
        )
    )

    // فروع الدين العشرة عند الشيعة الإمامية
    val furuAlDeen = listOf(
        FuruItem(1, "الصلاة", "Prayer", "نماز"),
        FuruItem(2, "الصوم", "Fasting", "روزه"),
        FuruItem(3, "الزكاة", "Zakah", "زکات"),
        FuruItem(4, "الخمس", "Khums", "خمس"),
        FuruItem(5, "الحج", "Hajj", "حج"),
        FuruItem(6, "الجهاد", "Jihad", "جهاد"),
        FuruItem(7, "الأمر بالمعروف", "Enjoining Good", "امر به معروف"),
        FuruItem(8, "النهي عن المنكر", "Forbidding Evil", "نهی از منکر"),
        FuruItem(9, "التولي", "Tawalli", "تولی"),
        FuruItem(10, "التبري", "Tabarri", "تبری")
    )
}
