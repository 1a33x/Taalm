package com.example.data.model

import com.example.i18n.AppLanguage

enum class WuduAnimType {
    INTENTION, WASH_FACE, WASH_RIGHT_ARM, WASH_LEFT_ARM, WIPE_HEAD, WIPE_RIGHT_FOOT, WIPE_LEFT_FOOT
}

enum class PrayerAnimType {
    QIBLA_TURBAH, TAKBIR_IHRAM, QIYAM_SADL, RUKU, QIYAM_AFTER_RUKU, SUJOOD_TURBAH, SITTING_BETWEEN, QUNOOT, TASHAHHUD, TASLEEM_TAKBIRS
}

data class WorshipStep(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFa: String,
    val descAr: String,
    val descEn: String,
    val descFa: String,
    val dhikrText: String,
    val dhikrTranslationEn: String,
    val tipAr: String,
    val tipEn: String,
    val tipFa: String,
    val isObligatory: Boolean = true,
    val wuduAnim: WuduAnimType? = null,
    val prayerAnim: PrayerAnimType? = null,
    val realAudioUrl: String? = null
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.EN -> titleEn
        AppLanguage.FA -> titleFa
    }

    fun desc(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> descAr
        AppLanguage.EN -> descEn
        AppLanguage.FA -> descFa
    }

    fun tip(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> tipAr
        AppLanguage.EN -> tipEn
        AppLanguage.FA -> tipFa
    }
}

object ShiaWorshipContent {
    val wuduSteps = listOf(
        WorshipStep(
            id = 1,
            titleAr = "النية",
            titleEn = "1. Niyyah (Intention)",
            titleFa = "۱. نیت",
            descAr = "أنوي في قلبي أن أتوضأ قربةً إلى الله تعالى لكي أستعد للصلاة الطاهرة، ولا يُشترط التلفظ بها باللسان.",
            descEn = "In your heart, intend to perform Wudu solely to draw closer to Allah (Qurbatan Ilallah) in preparation for prayer.",
            descFa = "در قلب خود نیت می‌کنم وضو بگیرم قربتاً الی الله تا برای نماز پاک و آماده شوم.",
            dhikrText = "أتوضأ قربةً إلى الله تعالى",
            dhikrTranslationEn = "I perform Wudu to draw closer to Allah Almighty",
            tipAr = "النية مكانها القلب! ابتسم وأقبل على الماء النظيف بحب.",
            tipEn = "Intention lives in the heart! Begin calmly with clean water.",
            tipFa = "جای نیت در قلب است! با آرامش و شادی وضو را شروع کن.",
            wuduAnim = WuduAnimType.INTENTION
        ),
        WorshipStep(
            id = 2,
            titleAr = "غسل الوجه",
            titleEn = "2. Washing the Face",
            titleFa = "۲. شستن صورت",
            descAr = "أغسل وجهي بالماء الطاهر من الأعلى إلى الأسفل (من منبت شعر الرأس إلى طرف الذقن)، ومن جانب الأذن إلى الجانب الآخر باليد اليمنى.",
            descEn = "Wash the face from top to bottom — from the hairline down to the tip of the chin, and across what the thumb and middle finger span.",
            descFa = "صورت را از بالا به پایین (از محل رویش موی سر تا نوک چانه) و پهنایی که بین انگشت شست و میانی قرار می‌گیرد با آب پاک می‌شویم.",
            dhikrText = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيمِ",
            dhikrTranslationEn = "In the Name of Allah, the Most Merciful",
            tipAr = "تذكّر دائماً: الغسل في الوضوء الشيعي يكون من الأعلى إلى الأسفل!",
            tipEn = "Remember: wash strictly from top to bottom!",
            tipFa = "همیشه یادت باشد: شستن حتماً باید از بالا به پایین باشد!",
            wuduAnim = WuduAnimType.WASH_FACE,
            realAudioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3"
        ),
        WorshipStep(
            id = 3,
            titleAr = "غسل اليد اليمنى",
            titleEn = "3. Washing the Right Arm",
            titleFa = "۳. شستن دست راست",
            descAr = "أصب الماء بيدي اليسرى فوق مرفق يدي اليمنى وأغسلها من المرفق نازلاً إلى أطراف الأصابع.",
            descEn = "Pour water with your left hand above the right elbow and wash smoothly downward from the elbow to the fingertips.",
            descFa = "با دست چپ آب را روی آرنج دست راست می‌ریزم و از آرنج به سمت پایین تا نوک انگشتان می‌شویم.",
            dhikrText = "اللَّهُمَّ أَعْطِنِي كِتَابِي بِيَمِينِي",
            dhikrTranslationEn = "O Allah, give me my book of deeds in my right hand (recommended)",
            tipAr = "لا تنسَ غسل المرفق كاملاً والبدء دائماً من الأعلى إلى الأسفل.",
            tipEn = "Make sure the elbow itself is washed and water flows downward.",
            tipFa = "مراقب باش آرنج کاملاً خیس و شسته شود و از بالا به پایین بشویی.",
            wuduAnim = WuduAnimType.WASH_RIGHT_ARM
        ),
        WorshipStep(
            id = 4,
            titleAr = "غسل اليد اليسرى",
            titleEn = "4. Washing the Left Arm",
            titleFa = "۴. شستن دست چپ",
            descAr = "الآن أصب الماء بيدي اليمنى فوق مرفق يدي اليسرى وأغسلها من المرفق نزولاً إلى أطراف الأصابع.",
            descEn = "Now pour water with your right hand above the left elbow and wash downward to the fingertips.",
            descFa = "اکنون با دست راست آب را روی آرنج دست چپ می‌ریزم و از آرنج به پایین تا نوک انگشتان می‌شویم.",
            dhikrText = "اللَّهُمَّ لَا تُعْطِنِي كِتَابِي بِشِمَالِي",
            dhikrTranslationEn = "O Allah, do not give me my book in my left hand (recommended)",
            tipAr = "بعد الانتهاء من اليد اليسرى لا تأخذ ماءً جديداً للمسح!",
            tipEn = "After finishing the left arm, do NOT take new water for wiping!",
            tipFa = "بعد از شستن دست چپ، دیگر آب جدید برنمی‌داریم!",
            wuduAnim = WuduAnimType.WASH_LEFT_ARM
        ),
        WorshipStep(
            id = 5,
            titleAr = "مسح مقدم الرأس",
            titleEn = "5. Wiping the Head (Masah)",
            titleFa = "۵. مسح سر",
            descAr = "ببلل يدي اليمنى المتبقي من الوضوء، أمسح به الجزء الأمامي من الرأس من الأعلى إلى الأسفل باتجاه الجبهة.",
            descEn = "Using only the remaining wetness on your right hand (no fresh water!), gently wipe the front part of your head downward toward the forehead.",
            descFa = "با رطوبت باقی‌مانده در دست راست (بدون آب جدید)، جلوی سر را از بالا به سمت پیشانی مسح می‌کشم.",
            dhikrText = "اللَّهُمَّ غَشِّنِي بِرَحْمَتِكَ",
            dhikrTranslationEn = "O Allah, cover me with Your mercy (recommended)",
            tipAr = "في الوضوء الجعفري نمسح ببلل اليد المتبقي فقط دون فتح الصنبور.",
            tipEn = "Keep the hair dry beforehand so the hand's wetness touches it cleanly.",
            tipFa = "مسح با همان رطوبت دست انجام می‌شود، پس آب جدید نگیر.",
            wuduAnim = WuduAnimType.WIPE_HEAD
        ),
        WorshipStep(
            id = 6,
            titleAr = "مسح القدم اليمنى",
            titleEn = "6. Wiping the Right Foot",
            titleFa = "۶. مسح پای راست",
            descAr = "بنفس بلل يدي اليمنى، أمسح ظاهر قدمي اليمنى من أطراف الأصابع صعوداً حتى الكعب (قبة القدم/المفصل).",
            descEn = "With the remaining wetness on your right hand, wipe the top of your right foot from the tips of the toes up to the ankle joint.",
            descFa = "با رطوبت دست راست، روی پای راست را از سر انگشتان تا برآمدگی (مفصل) پا مسح می‌کشم.",
            dhikrText = "اللَّهُمَّ ثَبِّتْنِي عَلَى الصِّرَاطِ",
            dhikrTranslationEn = "O Allah, keep my feet firm on the straight path (recommended)",
            tipAr = "امسح من أطراف الأصابع حتى المفصل برفق وهدوء.",
            tipEn = "Remember: wipe the right foot with your right hand while the foot is dry.",
            tipFa = "از نوک انگشتان تا برآمدگی روی پا را با آرامش مسح کن.",
            wuduAnim = WuduAnimType.WIPE_RIGHT_FOOT
        ),
        WorshipStep(
            id = 7,
            titleAr = "مسح القدم اليسرى",
            titleEn = "7. Wiping the Left Foot",
            titleFa = "۷. مسح پای چپ",
            descAr = "ببلل يدي اليسرى المتبقي، أمسح ظاهر قدمي اليسرى من أطراف الأصابع حتى المفصل. وهكذا يكتمل وضوؤك الصحيح!",
            descEn = "With the remaining wetness on your left hand, wipe the top of your left foot from the toes up to the ankle joint. Your Wudu is complete!",
            descFa = "با رطوبت دست چپ، روی پای چپ را از سر انگشتان تا مفصل مسح می‌کشم. وضوی شما کامل شد!",
            dhikrText = "الْحَمْدُ لِلَّهِ الَّذِي جَعَلَ الْمَاءَ طَهُورًا",
            dhikrTranslationEn = "Praise be to Allah Who made water purifying",
            tipAr = "حافظ على الترتيب والموالاة (أي دون فاصل طويل يجف معه الأعضاء). أحسنت!",
            tipEn = "Maintain order (Tartib) and continuity (Muwalat) without letting parts dry.",
            tipFa = "ترتیب و پیوستگی (موالات) را رعایت کن. آفرین!",
            wuduAnim = WuduAnimType.WIPE_LEFT_FOOT
        )
    )

    val prayerSteps = listOf(
        WorshipStep(
            id = 1,
            titleAr = "القبلة والتربة الحسينية",
            titleEn = "1. Qibla & Turbah",
            titleFa = "۱. رو به قبله و تربت",
            descAr = "أقف بطهارة وملابس نظيفة متجهاً إلى القبلة (الكعبة المشرفة)، وأضع أمامي التربة الحسينية الطاهرة أو حصيراً طاهراً للسجود عليه.",
            descEn = "Stand cleanly facing the Qibla (Kaaba) and place a natural clay Turbah (such as from Karbala) or pure earth/mat where your forehead will prostrate.",
            descFa = "با لباس پاک و وضو رو به قبله می‌ایستم و مهر (تربت حسینی) یا چیز پاک از زمین را جلوی خود برای سجده می‌گذارم.",
            dhikrText = "وَجَّهْتُ وَجْهِيَ لِلَّذِي فَطَرَ السَّمَاوَاتِ وَالأَرْضَ",
            dhikrTranslationEn = "I turn my face to Him Who created the heavens and earth",
            tipAr = "يستحب أن نسجد على التربة الحسينية لأن السجود على الأرض من أحب العبادات.",
            tipEn = "In the Shia tradition, prostration is performed on natural earth, stone, wood, or a Turbah.",
            tipFa = "سجده بر تربت امام حسین (ع) پاداش و ثواب بزرگی دارد.",
            prayerAnim = PrayerAnimType.QIBLA_TURBAH
        ),
        WorshipStep(
            id = 2,
            titleAr = "النية وتكبيرة الإحرام",
            titleEn = "2. Intention & Takbirat al-Ihram",
            titleFa = "۲. نیت و تکبیرة الاحرام",
            descAr = "أنوي في قلبي الصلاة قربةً إلى الله تعالى، ثم أرفع يديّ بمحاذات شحمتي الأذنين وأقول: الله أكبر، وبعدها تدخل الصلاة.",
            descEn = "Intend the specific prayer in your heart (Qurbatan Ilallah), raise both hands gently to your earlobes, and recite Allahu Akbar.",
            descFa = "در قلبم نیت نماز قربتاً الی الله می‌کنم، سپس دو دست را تا کنار گوش‌ها بالا می‌آورم و می‌گویم: الله اکبر.",
            dhikrText = "اللَّهُ أَكْبَرُ",
            dhikrTranslationEn = "Allah is the Greatest",
            tipAr = "حافظ على خشوعك ولا تلتفت بعد تكبيرة الإحرام، لأنك الآن تناجي الله!",
            tipEn = "Keep your eyes calmly on the place of prostration (Turbah).",
            tipFa = "نگاهت آرام روی مهر باشد چون الان با خدای مهربان حرف می‌زنی!",
            prayerAnim = PrayerAnimType.TAKBIR_IHRAM
        ),
        WorshipStep(
            id = 3,
            titleAr = "القيام والقراءة (إرسال اليدين)",
            titleEn = "3. Qiyam & Recitation (Hands at Sides)",
            titleFa = "۳. قیام و قرائت (دست‌ها کنار بدن)",
            descAr = "أقف معتدلاً ويديّ مرسلتان على جانبيّ (السدل)، ثم أقرأ سورة الفاتحة مبتدئاً بالبسملة بوضوح، ثم سورة كاملة مثل سورة الإخلاص.",
            descEn = "Stand straight with your hands relaxed at your sides (Sadl). Recite Surah Al-Fatiha beginning with Bismillah, followed by a complete Surah such as Al-Ikhlas.",
            descFa = "صاف می‌ایستم و دست‌هایم کنار بدنم آزاد است. سوره حمد را با بسم‌الله می‌خوانم و بعد یک سوره کامل مانند توحید.",
            dhikrText = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ ٱلۡحَمۡدُ لِلَّهِ رَبِّ ٱلۡعَٰلَمِينَ...",
            dhikrTranslationEn = "In the name of Allah... All praise is due to Allah, Lord of the worlds...",
            tipAr = "في الصلاة الشيعية نسدل اليدين بجانبي الجسم ولا نقول «آمين» بعد الفاتحة.",
            tipEn = "Keep hands relaxed at your sides and recite Bismillah aloud in Fajr, Maghrib, and Isha.",
            tipFa = "در نماز شیعه دست‌ها را نمی‌بندیم و بعد از حمد آمین نمی‌گوییم.",
            prayerAnim = PrayerAnimType.QIYAM_SADL,
            realAudioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3"
        ),
        WorshipStep(
            id = 4,
            titleAr = "الركوع",
            titleEn = "4. Ruku (Bowing)",
            titleFa = "۴. رکوع",
            descAr = "أقول الله أكبر ثم أنحني وأضع كفّيّ على ركبتيّ مع استقامة ظهري وأقول الذكر الواجب، ويستحب الصلاة على محمد وآل محمد.",
            descEn = "Say Allahu Akbar, bow so your hands rest firmly on your knees with a flat back, and recite the remembrance of Ruku.",
            descFa = "الله اکبر می‌گویم، خم می‌شوم و دست‌ها را روی زانو می‌گذارم در حالی که پشتم صاف است و ذکر رکوع را می‌خوانم.",
            dhikrText = "سُبْحَانَ رَبِّيَ الْعَظِيمِ وَبِحَمْدِهِ — اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَآلِ مُحَمَّدٍ",
            dhikrTranslationEn = "Glory be to my Great Lord and praise Him (plus Salawat)",
            tipAr = "اجعل نظرك بين قدميك وتأنَّ في الركوع بهدوء تام (الطمأنينة).",
            tipEn = "Look gently between your feet and stay completely still while reciting.",
            tipFa = "هنگام ذکر کاملاً آرام باش و نگاهت بین دو پا باشد.",
            prayerAnim = PrayerAnimType.RUKU
        ),
        WorshipStep(
            id = 5,
            titleAr = "القيام بعد الركوع",
            titleEn = "5. Standing After Ruku",
            titleFa = "۵. ایستادن بعد از رکوع",
            descAr = "أرفع رأسي حتى أستقيم واقفاً وأنا أقول: سمع الله لمن حمده، ثم أستقر لحظة قبل النزول للسجود.",
            descEn = "Rise fully straight after Ruku while saying Sami'Allahu liman hamidah, pausing steadily before going down into prostration.",
            descFa = "سر خود را بالا می‌آورم و کاملاً صاف می‌ایستم و می‌گویم سمع الله لمن حمده، سپس به سجده می‌روم.",
            dhikrText = "سَمِعَ اللهُ لِمَنْ حَمِدَهُ — اللهُ أَكْبَرُ",
            dhikrTranslationEn = "Allah hears the one who praises Him — Allahu Akbar",
            tipAr = "تأكد أن يطمئن جسمك واقفاً تماماً قبل أن تنحني للسجود.",
            tipEn = "Pause completely upright for a moment before descending.",
            tipFa = "قبل از رفتن به سجده یک لحظه کاملاً صاف و آرام بایست.",
            prayerAnim = PrayerAnimType.QIYAM_AFTER_RUKU
        ),
        WorshipStep(
            id = 6,
            titleAr = "السجود على التربة (7 مواضع)",
            titleEn = "6. Sujood on the Turbah (7 Points)",
            titleFa = "۶. سجده بر تربت (۷ موضع)",
            descAr = "أسجد بخضوع فتلامس التربة جبهتي، وعلى الأرض كفّاي وركبتاي وإبهاما قدميّ (سبعة أعضاء) وأقول ذكر السجود.",
            descEn = "Prostrate with seven body parts touching earth: forehead on the Turbah, both palms, both knees, and both big toes.",
            descFa = "پیشانی را روی تربت، و دو کف دست، دو زانو و دو انگشت شست پا را روی زمین می‌گذارم و ذکر سجده را می‌خوانم.",
            dhikrText = "سُبْحَانَ رَبِّيَ الْأَعْلَىٰ وَبِحَمْدِهِ — اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَآلِ مُحَمَّدٍ",
            dhikrTranslationEn = "Glory be to my Most High Lord and praise Him (plus Salawat)",
            tipAr = "أقرب ما يكون العبد إلى الله وهو ساجد! ضع جبهتك كاملة على التربة.",
            tipEn = "Place the forehead firmly on the Turbah without moving during the Dhikr.",
            tipFa = "انسان در سجده نزدیک‌ترین حالت به خدا را دارد!",
            prayerAnim = PrayerAnimType.SUJOOD_TURBAH
        ),
        WorshipStep(
            id = 7,
            titleAr = "الجلوس بين السجدتين ثم السجدة الثانية",
            titleEn = "7. Sitting & Second Sujood",
            titleFa = "۷. نشستن بین دو سجده و سجده دوم",
            descAr = "أرفع رأسي وأجلس مطمئناً وأقول: الله أكبر، أستغفر الله ربي وأتوب إليه، الله أكبر، ثم أسجد السجدة الثانية بنفس الذكر.",
            descEn = "Sit up calmly saying Allahu Akbar, Astaghfirullaha rabbi wa atubu ilayh, Allahu Akbar, then perform the second Sujood identically.",
            descFa = "سر برمی‌دارم و آرام می‌نشینم، می‌گویم الله اکبر، استغفر الله ربی و اتوب الیه، الله اکبر و سجده دوم را انجام می‌دهم.",
            dhikrText = "أَسْتَغْفِرُ اللهَ رَبِّي وَأَتُوبُ إِلَيْهِ",
            dhikrTranslationEn = "I seek forgiveness from Allah my Lord and repent to Him",
            tipAr = "اجلس ويداك على فخذيك برفق قبل العودة للسجدة الثانية.",
            tipEn = "Rest your palms comfortably on your thighs while sitting briefly.",
            tipFa = "دست‌ها را آرام روی ران‌ها بگذار و سپس سجده دوم را انجام بده.",
            prayerAnim = PrayerAnimType.SITTING_BETWEEN
        ),
        WorshipStep(
            id = 8,
            titleAr = "القنوت (مستحب في الركعة الثانية)",
            titleEn = "8. Qunoot (2nd Rak'ah)",
            titleFa = "۸. قنوت (در رکعت دوم)",
            descAr = "في الركعة الثانية قبل الركوع يُستحب أن أرفع كفّيّ أمام وجهي باتجاه السماء وأدعو الله بهذا الدعاء المبارك.",
            descEn = "Before bowing in the 2nd Rak'ah, it is highly recommended to raise both palms before your face toward the sky and make du'a.",
            descFa = "در رکعت دوم پیش از رکوع، مستحب است دو کف دست را رو به آسمان جلوی صورت بگیرم و دعا بخوانم.",
            dhikrText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            dhikrTranslationEn = "Our Lord, grant us good in this world and in the Hereafter, and protect us from the Fire",
            tipAr = "يمكنك أن تدعو في القنوت لوالديك وللمؤمنين، أو تصلّي على محمد وآل محمد.",
            tipEn = "You can make any heartfelt du'a for your family and loved ones here!",
            tipFa = "در قنوت می‌توانی برای پدر و مادرت و همه خوبان دعا کنی!",
            isObligatory = false,
            prayerAnim = PrayerAnimType.QUNOOT
        ),
        WorshipStep(
            id = 9,
            titleAr = "التشهد",
            titleEn = "9. Tashahhud",
            titleFa = "۹. تشهد",
            descAr = "بعد السجدتين في الركعة الثانية والأخيرة أجلس وأقرأ التشهد بشهادة التوحيد والرسالة والصلاة على النبي وآله.",
            descEn = "After the two prostrations in the second and final Rak'ah, remain seated and recite the Tashahhud bearing witness to Allah and Prophet Muhammad.",
            descFa = "پس از دو سجده در رکعت دوم و رکعت آخر می‌نشینم و تشهد را آرام و درست می‌خوانم.",
            dhikrText = "أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَآلِ مُحَمَّدٍ",
            dhikrTranslationEn = "I bear witness there is no god but Allah alone... Muhammad is His servant and messenger. O Allah bless Muhammad and his family.",
            tipAr = "اجعل جلوسك متزناً وصوتك هادئاً واضحاً في التشهد.",
            tipEn = "Recite every word clearly with calm devotion.",
            tipFa = "با آرامش و حضور قلب همه کلمات تشهد را بخوان.",
            prayerAnim = PrayerAnimType.TASHAHHUD
        ),
        WorshipStep(
            id = 10,
            titleAr = "التسليم والتكبيرات الثلاث",
            titleEn = "10. Tasleem & Three Takbirs",
            titleFa = "۱۰. سلام و سه تکبیر",
            descAr = "في الركعة الأخيرة أقرأ التسليم لإنهاء الصلاة، ويستحب بعدها رفع اليدين وتكبير الله ثلاث مرات: الله أكبر، الله أكبر، الله أكبر.",
            descEn = "In the final Rak'ah, recite the Tasleem to conclude the prayer. Afterward, raise both hands and say Allahu Akbar three times (recommended).",
            descFa = "در رکعت آخر سلام نماز را می‌خوانم و سپس مستحب است سه بار با بالا آوردن دست‌ها بگویم: الله اکبر، الله اکبر، الله اکبر.",
            dhikrText = "السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَىٰ عِبَادِ اللهِ الصَّالِحِينَ، السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللهِ وَبَرَكَاتُهُ",
            dhikrTranslationEn = "Peace be upon you O Prophet... Peace be upon us and righteous servants... Peace be upon you all and Allah's mercy and blessings.",
            tipAr = "تقبّل الله طاعتك! يُستحب بعدها قراءة تسبيحة السيدة فاطمة الزهراء عليها السلام.",
            tipEn = "Afterward, Tasbih of Sayyida Fatima (sa) — 34 Allahu Akbar, 33 Alhamdulillah, 33 Subhanallah — is warmly recommended!",
            tipFa = "قبول باشد! بعد از نماز تسبیحات حضرت زهرا (س) بسیار مستحب است.",
            prayerAnim = PrayerAnimType.TASLEEM_TAKBIRS
        )
    )

    val adhanLines = listOf(
        "اللَّهُ أَكْبَرُ" to "4×",
        "أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللَّهُ" to "2×",
        "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ" to "2×",
        "أَشْهَدُ أَنَّ عَلِيًّا وَلِيُّ اللَّهِ (مستحب)" to "2×",
        "حَيَّ عَلَى الصَّلَاةِ" to "2×",
        "حَيَّ عَلَى الْفَلَاحِ" to "2×",
        "حَيَّ عَلَى خَيْرِ الْعَمَلِ" to "2×",
        "اللَّهُ أَكْبَرُ" to "2×",
        "لَا إِلٰهَ إِلَّا اللَّهُ" to "2×"
    )

    val iqamahLines = listOf(
        "اللَّهُ أَكْبَرُ" to "2×",
        "أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللَّهُ" to "2×",
        "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ" to "2×",
        "أَشْهَدُ أَنَّ عَلِيًّا وَلِيُّ اللَّهِ (مستحب)" to "2×",
        "حَيَّ عَلَى الصَّلَاةِ" to "2×",
        "حَيَّ عَلَى الْفَلَاحِ" to "2×",
        "حَيَّ عَلَى خَيْرِ الْعَمَلِ" to "2×",
        "قَدْ قَامَتِ الصَّلَاةُ" to "2×",
        "اللَّهُ أَكْبَرُ" to "2×",
        "لَا إِلٰهَ إِلَّا اللَّهُ" to "1×"
    )
}

data class ArabicLetter(
    val letter: String,
    val nameAr: String,
    val transliteration: String,
    val initial: String,
    val medial: String,
    val finalForm: String,
    val exampleAr: String,
    val exampleMeaningEn: String,
    val exampleMeaningFa: String,
    val emoji: String,
    val colorHex: Long
) {
    val fatha: String get() = "$letterَ"
    val damma: String get() = "$letterُ"
    val kasra: String get() = "$letterِ"
    val sukun: String get() = "$letterْ"
}

data class ReadingWord(
    val word: String,
    val syllables: List<String>,
    val meaningAr: String,
    val meaningEn: String,
    val emoji: String
)

object ArabicKidsData {
    val letters = listOf(
        ArabicLetter("أ", "أَلِف", "Alif", "أ", "ـأ", "ـأ", "أَسَدٌ", "Lion", "شیر", "🦁", 0xFF0A7A5F),
        ArabicLetter("ب", "بَاء", "Ba", "بـ", "ـبـ", "ـب", "بَطَّةٌ", "Duck", "اردک", "🦆", 0xFF248EB4),
        ArabicLetter("ت", "تَاء", "Ta", "تـ", "ـتـ", "ـت", "تُفَّاحَةٌ", "Apple", "سیب", "🍎", 0xFFD65E53),
        ArabicLetter("ث", "ثَاء", "Tha", "ثـ", "ـثـ", "ـث", "ثَعْلَبٌ", "Fox", "روباه", "🦊", 0xFFD47B3A),
        ArabicLetter("ج", "جِيم", "Jeem", "جـ", "ـجـ", "ـج", "جَمَلٌ", "Camel", "شتر", "🐪", 0xFFB88725),
        ArabicLetter("ح", "حَاء", "Ha", "حـ", "ـحـ", "ـح", "حِصَانٌ", "Horse", "اسب", "🐴", 0xFF6B65C7),
        ArabicLetter("خ", "خَاء", "Kha", "خـ", "ـخـ", "ـخ", "خَرُوفٌ", "Sheep", "گوسفند", "🐑", 0xFF2AA882),
        ArabicLetter("د", "دَال", "Dal", "د", "ـد", "ـد", "دِيكٌ", "Rooster", "خروس", "🐓", 0xFFD65E53),
        ArabicLetter("ذ", "ذَال", "Dhal", "ذ", "ـذ", "ـذ", "ذُرَةٌ", "Corn", "ذرت", "🌽", 0xFFC89B3C),
        ArabicLetter("ر", "رَاء", "Ra", "ر", "ـر", "ـر", "رُمَّانٌ", "Pomegranate", "انار", "🫐", 0xFFA63D67),
        ArabicLetter("ز", "زَاي", "Zay", "ز", "ـز", "ـز", "زَرَافَةٌ", "Giraffe", "زرافه", "🦒", 0xFFD47B3A),
        ArabicLetter("س", "سِين", "Seen", "سـ", "ـسـ", "ـس", "سَمَكَةٌ", "Fish", "ماهی", "🐟", 0xFF248EB4),
        ArabicLetter("ش", "شِين", "Sheen", "شـ", "ـشـ", "ـش", "شَمْسٌ", "Sun", "خورشید", "☀️", 0xFFC89B3C),
        ArabicLetter("ص", "صَاد", "Sad", "صـ", "ـصـ", "ـص", "صَقْرٌ", "Falcon", "شاهین", "🦅", 0xFF0A5C48),
        ArabicLetter("ض", "ضَاد", "Dad", "ضـ", "ـضـ", "ـض", "ضِفْدَعٌ", "Frog", "قورباغه", "🐸", 0xFF2AA882),
        ArabicLetter("ط", "طَاء", "Ta'", "طـ", "ـطـ", "ـط", "طَائِرٌ", "Bird", "پرنده", "🐦", 0xFF248EB4),
        ArabicLetter("ظ", "ظَاء", "Dha'", "ظـ", "ـظـ", "ـظ", "ظَرْفٌ", "Envelope", "پاکت", "✉️", 0xFF6B65C7),
        ArabicLetter("ع", "عَيْن", "Ayn", "عـ", "ـعـ", "ـع", "عَسَلٌ", "Honey", "عسل", "🍯", 0xFFD47B3A),
        ArabicLetter("غ", "غَيْن", "Ghayn", "غـ", "ـغـ", "ـغ", "غَزَالٌ", "Gazelle", "آهو", "🦌", 0xFF8C6818),
        ArabicLetter("ف", "فَاء", "Fa", "فـ", "ـفـ", "ـف", "فَرَاشَةٌ", "Butterfly", "پروانه", "🦋", 0xFF6B65C7),
        ArabicLetter("ق", "قَاف", "Qaf", "قـ", "ـقـ", "ـق", "قَمَرٌ", "Moon", "ماه", "🌙", 0xFF0A5C48),
        ArabicLetter("ك", "كَاف", "Kaf", "كـ", "ـكـ", "ـك", "كِتَابٌ", "Book", "کتاب", "📖", 0xFFA63D67),
        ArabicLetter("ل", "لَام", "Lam", "لـ", "ـلـ", "ـل", "لَيْمُونٌ", "Lemon", "لیمو", "🍋", 0xFFC89B3C),
        ArabicLetter("م", "مِيم", "Meem", "مـ", "ـمـ", "ـم", "مَسْجِدٌ", "Mosque", "مسجد", "🕌", 0xFF0A7A5F),
        ArabicLetter("ن", "نُون", "Noon", "نـ", "ـنـ", "ـن", "نَجْمَةٌ", "Star", "ستاره", "⭐", 0xFFD47B3A),
        ArabicLetter("ه", "هَاء", "Ha'", "هـ", "ـهـ", "ـه", "هِلَالٌ", "Crescent", "هلال", "🌙", 0xFF248EB4),
        ArabicLetter("و", "وَاو", "Waw", "و", "ـو", "ـو", "وَرْدَةٌ", "Flower", "گل", "🌹", 0xFFD65E53),
        ArabicLetter("ي", "يَاء", "Ya", "يـ", "ـيـ", "ـي", "يَدٌ", "Hand", "دست", "✋", 0xFF2AA882)
    )

    val readingWords = listOf(
        ReadingWord("قَرَأَ", listOf("قَ", "رَ", "أَ"), "قرأ (فعل)", "He read", "📖"),
        ReadingWord("كَتَبَ", listOf("كَ", "تَ", "بَ"), "كتب", "He wrote", "✍️"),
        ReadingWord("سَجَدَ", listOf("سَ", "جَ", "دَ"), "سجد لله", "He prostrated", "🕌"),
        ReadingWord("حَمِدَ", listOf("حَ", "مِ", "دَ"), "حمد الله", "He praised", "🤲"),
        ReadingWord("عَلِمَ", listOf("عَ", "لِ", "مَ"), "تعلم", "He knew / learned", "✨"),
        ReadingWord("شَكَرَ", listOf("شَ", "كَ", "رَ"), "شكر الله", "He gave thanks", "💛"),
        ReadingWord("قَلَمٌ", listOf("قَ", "لَ", "مٌ"), "قلم", "Pen", "🖊️"),
        ReadingWord("وَلَدٌ", listOf("وَ", "لَ", "دٌ"), "طفل / ولد", "Child / Boy", "👦"),
        ReadingWord("نُورٌ", listOf("نُو", "رٌ"), "نور", "Light", "🌟"),
        ReadingWord("مَاءٌ", listOf("مَا", "ءٌ"), "ماء طاهر", "Pure Water", "💧")
    )
}
