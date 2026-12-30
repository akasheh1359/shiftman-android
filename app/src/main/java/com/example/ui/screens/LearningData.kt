package com.example.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Step inside an individual educational lesson.
 */
data class LessonStep(
    val stepNumber: Int,
    val title: String,
    val description: String
)

/**
 * Single educational lesson inside the Learning Center.
 */
data class Lesson(
    val id: String,
    val categoryId: String,
    val categoryTitle: String,
    val title: String,
    val shortDescription: String,
    val icon: ImageVector,
    val iconTint: Color,
    val estimatedReadMinutes: Int = 2,
    val steps: List<LessonStep>,
    val proTip: String? = null
)

/**
 * Learning Category grouping lessons together.
 */
data class LearningCategory(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val gradientColors: List<Color>,
    val lessons: List<Lesson>
)

/**
 * Comprehensive learning catalog containing all real app tutorials.
 */
object LearningCatalog {

    val categories: List<LearningCategory> = listOf(
        // 1. شروع سریع
        LearningCategory(
            id = "quick_start",
            title = "شروع سریع",
            description = "در چند قدم با برنامه آشنا شوید",
            icon = Icons.Default.RocketLaunch,
            color = Color(0xFF0284C7),
            gradientColors = listOf(Color(0xFF0284C7), Color(0xFF0369A1)),
            lessons = listOf(
                Lesson(
                    id = "quick-01",
                    categoryId = "quick_start",
                    categoryTitle = "شروع سریع",
                    title = "آشنایی با صفحه اصلی",
                    shortDescription = "شناخت داشبورد، وضعیت شیفت امروز و خلاصه کارکرد ماهانه",
                    icon = Icons.Default.Dashboard,
                    iconTint = Color(0xFF0284C7),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "مشاهده کارت شیفت امروز",
                            description = "در بالاترین بخش داشبورد، وضعیت شیفت امروز با ساعت شروع، پایان، نام شیفت و زمان باقی‌مانده تا شروع نوبت نمایش داده می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "بررسی خلاصه کارکرد ماه",
                            description = "در کارت آمار ماهانه می‌توانید تعداد کل شیفت‌های انجام‌شده، ساعات کارکرد موظفی و روزهای استراحت ماه جاری را در یک نگاه بررسی کنید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "دسترسی به اقدامات سریع",
                            description = "با دکمه‌های سریع داشبورد می‌توانید در لحظه مرخصی، اضافه‌کاری، یادداشت روزانه یا وظیفه جدید ثبت نمایید."
                        )
                    ),
                    proTip = "با کشیدن صفحه به پایین در داشبورد، اطلاعات کارکرد و وضعیت شیفت امروز فوراً به‌روزرسانی می‌شوند."
                ),
                Lesson(
                    id = "quick-02",
                    categoryId = "quick_start",
                    categoryTitle = "شروع سریع",
                    title = "آشنایی با منوهای برنامه",
                    shortDescription = "معرفی بخش‌های داشبورد، تقویم، شیفت‌ها، گزارش‌ها و تنظیمات",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    iconTint = Color(0xFF0284C7),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "نوار ناوبری اصلی (Bottom Bar)",
                            description = "در پایین صفحه ۵ تب اصلی قرار دارد: داشبورد (نمای کلی)، تقویم (برنامه ماهانه)، شیفت‌ها (تنظیم و چرخش الگو)، گزارش‌ها (آمار و حقوق) و تنظیمات (شخصی‌سازی)."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "نمای افقی در تبلت‌ها (Navigation Rail)",
                            description = "در تبلت‌ها یا صفحات عریض، نوار ناوبری به صورت ستون کناری شیک و ارگونومیک نمایش داده می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "دسترسی سریع به تنظیمات",
                            description = "در صفحه تنظیمات می‌توانید تم روز/شب، فونت فارسی، الگوهای نوبت‌کاری، بکاپ و امنیت را سفارشی کنید."
                        )
                    ),
                    proTip = "با ضربه زدن مجدد روی تب فعال، به بالای همان صفحه اسکرول خواهید کرد."
                ),
                Lesson(
                    id = "quick-03",
                    categoryId = "quick_start",
                    categoryTitle = "شروع سریع",
                    title = "ثبت اولین شیفت",
                    shortDescription = "تنظیم و راه‌اندازی اولین الگوی کاری در برنامه",
                    icon = Icons.Default.Work,
                    iconTint = Color(0xFF0284C7),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ورود به بخش شیفت‌ها",
                            description = "از نوار پایین وارد منوی «شیفت‌ها» شوید و روی «تنظیم الگوی نوبت‌کاری» ضربه بزنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "انتخاب الگوی متناسب",
                            description = "از میان الگوهای آماده (مانند روزکار دائم، ۲-۲-۲-۲، ۱۲-۲۴-۴۸ و...) یا ایجاد الگوی اختصاصی، نوبت‌کاری خود را برگزینید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "تعیین تاریخ مبدا و گروه",
                            description = "گروه کاری خود (الف، ب، ج، د) و تاریخ شروع یک شیفت مشخص را وارد کنید تا برنامه تمام روزهای سال را خودکار محاسبه نماید."
                        )
                    ),
                    proTip = "اگر گروه کاری همکاران خود را بدانید، با تغییر گروه می‌توانید برنامه کاری آن‌ها را نیز در چند ثانیه بررسی کنید."
                ),
                Lesson(
                    id = "quick-04",
                    categoryId = "quick_start",
                    categoryTitle = "شروع سریع",
                    title = "مشاهده کاردکس",
                    shortDescription = "بررسی تقویمی و خطی وضعیت حضور، مرخصی و کارکرد",
                    icon = Icons.Default.ViewAgenda,
                    iconTint = Color(0xFF0284C7),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "باز کردن نمای کاردکس",
                            description = "در صفحه داشبورد یا تقویم، با لمس نمای کاردکس می‌توانید لیست روزهای ماه را به صورت نواری و پیوسته مشاهده کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "بررسی رنگ‌ها و وضعیت‌ها",
                            description = "هر نوبت کاری با رنگ اختصاصی مشخص است: صبح (آبی/فیروزه‌ای)، عصر (نارنجی/کهربایی)، شب (بنفش/نیلی) و استراحت (خاکستری/سبز روشن)."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "مشاهده رویدادهای ثبت‌شده",
                            description = "آیکون‌های کوچک در کنار هر روز نشان‌دهنده مرخصی، اضافه‌کاری تاییدشده یا یادداشت هستند."
                        )
                    ),
                    proTip = "با لمس هر سطر در کاردکس، جزئیات کامل شیفت همان روز همراه با امکان ویرایش باز می‌شود."
                ),
                Lesson(
                    id = "quick-05",
                    categoryId = "quick_start",
                    categoryTitle = "شروع سریع",
                    title = "جابه‌جایی بین روزها",
                    shortDescription = "رفتن به روزهای مختلف، روز قبل، بعد و بازگشت به امروز",
                    icon = Icons.Default.SwapHoriz,
                    iconTint = Color(0xFF0284C7),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "استفاده از دکمه‌های روز قبل و بعد",
                            description = "در کارت شیفت داشبورد با دکمه‌های فلش چپ و راست می‌توانید به سادگی بین روزهای قبل و بعد حرکت کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "کلیک روی تاریخ در تقویم",
                            description = "در تقویم با لمس هر خانه تاریخ، اطلاعات و رویدادهای همان روز انتخاب و نمایش داده می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "دکمه «برو به امروز»",
                            description = "در صورتی که به ماه‌ها یا روزهای دیگر رفته باشید، با لمس دکمه «امروز» فوراً به تاریخ جاری برمی‌گردید."
                        )
                    )
                ),
                Lesson(
                    id = "quick-06",
                    categoryId = "quick_start",
                    categoryTitle = "شروع سریع",
                    title = "مشاهده شیفت‌های آینده و گذشته",
                    shortDescription = "بررسی برنامه کاری ماه‌های آینده و سوابق ماه‌های گذشته",
                    icon = Icons.Default.DateRange,
                    iconTint = Color(0xFF0284C7),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "انتخاب ماه در تقویم",
                            description = "با فلش‌های بالای تقویم یا لمس نام ماه، می‌توانید هر ماه از سال‌های آینده یا گذشته را انتخاب کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "محاسبه خودکار و بی‌نهایت",
                            description = "موتور محاسباتی شیفت‌نگار بدون محدودیت زمانی، تمام نوبت‌های سال‌های آینده را با دقت صد در صد محاسبه می‌کند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "برنامه‌ریزی مرخصی و سفر",
                            description = "با بررسی روزهای تعطیل و نوبت‌های شب، برای سفرهای شخصی یا روزهای استراحت خود از ماه‌ها قبل برنامه‌ریزی کنید."
                        )
                    )
                )
            )
        ),

        // 2. آموزش نوبت کاری
        LearningCategory(
            id = "shift_scheduling",
            title = "نوبت کاری",
            description = "شیفت‌های کاری خود را به‌درستی تنظیم و مدیریت کنید",
            icon = Icons.Default.Schedule,
            color = Color(0xFF6366F1),
            gradientColors = listOf(Color(0xFF6366F1), Color(0xFF4F46E5)),
            lessons = listOf(
                Lesson(
                    id = "shifts-01",
                    categoryId = "shift_scheduling",
                    categoryTitle = "نوبت کاری",
                    title = "آشنایی با نوبت کاری",
                    shortDescription = "مفهوم چرخش نوبت‌ها، ساعات کارکرد و گروه‌بندی شیفت‌ها",
                    icon = Icons.Default.Work,
                    iconTint = Color(0xFF6366F1),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "تعریف الگوی چرخشی",
                            description = "الگوی نوبت‌کاری توالی منظمی از شیفت‌های کاری (صبح، عصر، شب) و استراحت (آف) است که در بازه‌های چند روزه تکرار می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "گروه‌های کاری (تیم‌ها)",
                            description = "معمولاً پرسنل در گروه‌های الف، ب، ج و د تقسیم می‌شوند تا پوشش ۲۴ ساعته خطوط تولید یا خدمات فراهم گردد."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "تنظیم مبدا تاریخی",
                            description = "با مشخص کردن شیفت گروه شما در یک تاریخ مشخص، الگوریتم هوشمند چرخه شیفت‌ها را در تمام طول سال محاسبه می‌کند."
                        )
                    ),
                    proTip = "مبدا تاریخی را روزی انتخاب کنید که مطمئن هستید شیفت اول آن دوره را شروع کرده‌اید."
                ),
                Lesson(
                    id = "shifts-02",
                    categoryId = "shift_scheduling",
                    categoryTitle = "نوبت کاری",
                    title = "روزکار دائم",
                    shortDescription = "تنظیم شیفت ثابت برای مشاغل اداری و روزمزدی",
                    icon = Icons.Default.Today,
                    iconTint = Color(0xFF6366F1),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "انتخاب الگوی روزکار",
                            description = "در صفحه تنظیم الگو، گزینه «روزکار دائم» را انتخاب کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "تعیین ساعت شروع و پایان",
                            description = "ساعات کار اداری (مثلاً ۷:۳۰ تا ۱۵:۳۰) و روزهای کاری هفته (شنبه تا چهارشنبه یا پنج‌شنبه) را مشخص کنید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "تعطیلات رسمی و جمعه‌ها",
                            description = "روزهای جمعه و تعطیلات رسمی کشوری به صورت خودکار به عنوان تعطیل و استراحت علامت‌گذاری می‌شوند."
                        )
                    )
                ),
                Lesson(
                    id = "shifts-03",
                    categoryId = "shift_scheduling",
                    categoryTitle = "نوبت کاری",
                    title = "نوبت‌کاری ۲-۲-۲-۲",
                    shortDescription = "الگوی ۲ روز صبح، ۲ روز عصر، ۲ روز شب و ۲ روز استراحت",
                    icon = Icons.Default.SwapHoriz,
                    iconTint = Color(0xFF6366F1),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ساختار الگوی ۸ روزه",
                            description = "این چرخه شامل ۲ روز نوبت صبح (معمولاً ۶ تا ۱۴)، ۲ روز عصر (۱۴ تا ۲۲)، ۲ روز شب (۲۲ تا ۶) و در نهایت ۲ روز استراحت است."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "انتخاب گروه کاری",
                            description = "با انتخاب گروه (A, B, C, D)، شیفت شما دقیقاً با چرخه ۳ شیفت دیگر هماهنگ و تنظیم می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "مشاهده چرخه در تقویم",
                            description = "تقویم هوشمند شیفت‌نگار، توالی ۸ روزه را به شکل رنگی و تفکیک‌شده در تمام ماه‌های سال نمایش می‌دهد."
                        )
                    )
                ),
                Lesson(
                    id = "shifts-04",
                    categoryId = "shift_scheduling",
                    categoryTitle = "نوبت کاری",
                    title = "نوبت‌کاری ۱۲-۲۴-۴۸",
                    shortDescription = "الگوی ۱۲ ساعت کار روز، ۲۴ استراحت، ۱۲ شب و ۴۸ استراحت",
                    icon = Icons.Default.Schedule,
                    iconTint = Color(0xFF6366F1),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "چرخه شیفت‌های ۱۲ ساعته",
                            description = "این الگو در حراست، آتش‌نشانی، بیمارستان‌ها و پالایشگاه‌ها کاربرد دارد و شامل شیفت روز (۷ تا ۱۹) و شیفت شب (۱۹ تا ۷) است."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "تنظیم استراحت‌های بین نوبت",
                            description = "پس از ۱۲ ساعت روزکاری، ۲۴ ساعت استراحت و پس از ۱۲ ساعت شب‌کاری، ۴۸ ساعت استراحت کامل لحاظ می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "محاسبه دقیق ساعات موظفی",
                            description = "ساعات کارکرد واقعی این شیفت با قانون کار مقایسه شده و میزان اضافه‌کاری حاصله در تب گزارش‌ها قابل مشاهده است."
                        )
                    )
                ),
                Lesson(
                    id = "shifts-05",
                    categoryId = "shift_scheduling",
                    categoryTitle = "نوبت کاری",
                    title = "نحوه انتخاب نوع نوبت کاری",
                    shortDescription = "تغییر الگوی شیفت فعال و انتخاب گروه کاری الف، ب، ج، د",
                    icon = Icons.Default.Task,
                    iconTint = Color(0xFF6366F1),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "رفتن به صفحه شیفت‌ها",
                            description = "روی تب «شیفت‌ها» در نوار پایین ضربه زده و گزینه «الگوهای نوبت‌کاری» را باز کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "مشاهده لیست الگوها",
                            description = "الگوی موردنظر خود را از میان الگوهای پیش‌فرض یا الگوهای سفارشی ساخته‌شده لمس نمایید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "تایید و فعال‌سازی",
                            description = "با لمس دکمه «فعال‌سازی الگو»، تقویم و داشبورد بلافاصله بر اساس الگوی جدید بازنشانی خواهند شد."
                        )
                    )
                ),
                Lesson(
                    id = "shifts-06",
                    categoryId = "shift_scheduling",
                    categoryTitle = "نوبت کاری",
                    title = "نحوه مشاهده شیفت‌های تولیدشده",
                    shortDescription = "بررسی گردش نوبت‌ها در تقویم، داشبورد و ابزارک‌ها",
                    icon = Icons.Default.CalendarMonth,
                    iconTint = Color(0xFF6366F1),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "بررسی تقویم ماهانه",
                            description = "در تقویم، تمام خانه‌های ماه با برچسب‌های صبح، عصر، شب یا استراحت مشخص شده‌اند."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "مشاهده در ویجت صفحه اصلی",
                            description = "با اضافه کردن ویجت شیفت‌نگار به صفحه اصلی گوشی، همیشه نوبت امروز و فردا را بدون نیاز به باز کردن برنامه مشاهده کنید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "بررسی اعلان نوار وضعیت",
                            description = "اعلان دائمی نیز شیفت در حال حاضر و ساعت شروع را روی صفحه قفل گوشی نمایش می‌دهد."
                        )
                    )
                ),
                Lesson(
                    id = "shifts-07",
                    categoryId = "shift_scheduling",
                    categoryTitle = "نوبت کاری",
                    title = "نحوه بررسی شیفت یک تاریخ خاص",
                    shortDescription = "یافتن شیفت در روزهای تعطیل، ایام خاص و برنامه‌ریزی سفر",
                    icon = Icons.Default.DateRange,
                    iconTint = Color(0xFF6366F1),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "رفتن به ماه یا سال مقصد",
                            description = "در تقویم با لمس فلش‌های تغییر ماه یا انتخابگر سال، به تاریخ مورد نظر خود بروید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "لمس روز مورد نظر",
                            description = "روی روز انتخابی ضربه بزنید تا کارت جزئیات شیفت، نام نوبت و ساعات کاری آن روز را مشاهده نمایید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "ثبت رویداد یا مرخصی",
                            description = "در صورت تمایل، می‌توانید همان‌جا برای آن تاریخ درخواست مرخصی یا یادداشت ثبت کنید."
                        )
                    )
                )
            )
        ),

        // 3. آموزش حقوق و دستمزد
        LearningCategory(
            id = "salary_calculation",
            title = "حقوق و دستمزد",
            description = "محاسبه دقیق‌تر درآمد بر اساس اطلاعات کاری",
            icon = Icons.Default.Payments,
            color = Color(0xFF10B981),
            gradientColors = listOf(Color(0xFF10B981), Color(0xFF059669)),
            lessons = listOf(
                Lesson(
                    id = "salary-01",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "آشنایی با محاسبه‌گر",
                    shortDescription = "ثبت حقوق پایه، مزایا، اضافه کار و مشاهده خالص دریافتی",
                    icon = Icons.Default.Calculate,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ورود به بخش گزارش‌ها و حقوق",
                            description = "از نوار پایین وارد صفحه «گزارش‌ها» شده و تب «محاسبه حقوق» یا «محاسبه‌گر» را انتخاب کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "تنظیم پارامترهای شغلی",
                            description = "اطلاعات پایه مانند دستمزد روزانه، وضعیت تاهل، تعداد فرزندان و حق مسکن را وارد کنید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "مشاهده فیش حقوقی تخمینی",
                            description = "برنامه با ترکیب کارکرد واقعی شیفت‌های ماه، مبالغ ناخالص، بیمه، مالیات و خالص دریافتی را برآورد می‌کند."
                        )
                    )
                ),
                Lesson(
                    id = "salary-02",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "ثبت اطلاعات حقوق",
                    shortDescription = "وارد کردن دستمزد پایه روزانه، حق بن، حق مسکن و حق اولاد",
                    icon = Icons.Default.MonetizationOn,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "دستمزد پایه روزانه",
                            description = "مبلغ دستمزد روزانه طبق قرارداد کاری را در فیلد مربوطه به ریال یا تومان وارد کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "مزایای ثابت ماهانه",
                            description = "حق مسکن، بن کارگری (خواروبار) و حق اولاد (بر اساس تعداد فرزندان) را فعال یا تکمیل نمایید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "ذخیره تنظیمات",
                            description = "اطلاعات حقوق به صورت امن در حافظه دستگاه ذخیره شده و در محاسبات ماه‌های مختلف اعمال می‌گردد."
                        )
                    )
                ),
                Lesson(
                    id = "salary-03",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "محاسبات مربوط به ساعات کاری",
                    shortDescription = "محاسبه ساعات موظفی قانون کار، کارکرد واقعی و کسر کار",
                    icon = Icons.Default.Schedule,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "محاسبه موظفی ماهانه",
                            description = "ساعات موظفی هر ماه بر اساس تعداد روزهای کاری غیرتعطیل ضرب‌در ۷ ساعت و ۲۰ دقیقه (۷.۳۳ ساعت) محاسبه می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "مجموع ساعات حضور",
                            description = "ساعات شیفت‌های انجام‌شده در طول ماه با هم جمع شده و کارکرد واقعی شما را تشکیل می‌دهد."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "مقایسه موظفی و کارکرد",
                            description = "در صورتی که کارکرد بیش از موظفی باشد، اضافه‌کاری و اگر کمتر باشد، کسر کار محاسبه خواهد شد."
                        )
                    )
                ),
                Lesson(
                    id = "salary-04",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "اضافه‌کاری",
                    shortDescription = "نحوه محاسبه نرخ ساعتی اضافه کار با ضریب ۱.۴ قانونی",
                    icon = Icons.Default.Speed,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "فرمول نرخ ساعتی",
                            description = "نرخ یک ساعت کار عادی از تقسیم دستمزد روزانه بر ۷.۳۳ به‌دست می‌آید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "اعمال فوق‌العاده ۴۰ درصدی",
                            description = "طبق ماده ۵۹ قانون کار، هر ساعت اضافه کار با ضریب ۱.۴ (۴۰٪ مازاد بر مزد ساعتی) محاسبه می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "ثبت ساعات اضافه کار",
                            description = "می‌توانید ساعات اضافه کار را روزانه در تقویم یا به صورت سرجمع در صفحه حقوق ثبت کنید."
                        )
                    )
                ),
                Lesson(
                    id = "salary-05",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "شب‌کاری",
                    shortDescription = "نحوه محاسبه فوق‌العاده شب‌کاری با ضریب ۱.۳۵ برای ساعات ۲۲ تا ۶",
                    icon = Icons.Default.Schedule,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "بازه شب‌کاری قانونی",
                            description = "ساعاتی از شیفت که بین ساعت ۲۲:۰۰ شب تا ۰۶:۰۰ صبح قرار دارد، مشمول شب‌کاری است."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "فوق‌العاده ۳۵ درصدی",
                            description = "طبق ماده ۵۸ قانون کار، برای هر ساعت کار در شب، ۳۵٪ اضافه بر مزد عادی پرداخت می‌گردد."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "محاسبه خودکار شیفت شب",
                            description = "برنامه به صورت خودکار ساعات شب‌کاری شیفت‌های شب شما را تفکیک و در مبلغ حقوق لحاظ می‌کند."
                        )
                    )
                ),
                Lesson(
                    id = "salary-06",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "تعطیل‌کاری",
                    shortDescription = "محاسبه کارکرد در روزهای جمعه و تعطیلات رسمی با ضریب فوق‌العاده",
                    icon = Icons.Default.CalendarMonth,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "شناسایی تعطیلات رسمی",
                            description = "تقویم خورشیدی برنامه تعطیلات رسمی کشور را به صورت پیش‌فرض شناسایی می‌کند."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "فوق‌العاده جمعه‌کاری و تعطیل‌کاری",
                            description = "کار در روز جمعه مشمول ۴۰٪ فوق‌العاده جمعه‌کاری بوده و علاوه بر آن اضافه کار تعطیل محاسبه می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "گزارش روزهای تعطیل کاری",
                            description = "در جدول کارکرد، تعداد روزها و ساعات تعطیل‌کاری ماه به صورت مجزا لیست می‌شوند."
                        )
                    )
                ),
                Lesson(
                    id = "salary-07",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "سایر آیتم‌های قابل محاسبه در پروژه",
                    shortDescription = "حق شیفت ۱۰٪، ۱۵٪، ۲۲.۵٪ و ۳۵٪، حق اولاد، بن کارگری و سنوات",
                    icon = Icons.Default.Payments,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "درصدهای قانونی نوبت‌کاری (ماده ۵۶)",
                            description = "نوبت صبح و عصر: ۱۰٪ - نوبت صبح، عصر و شب: ۱۵٪ - نوبت صبح و شب یا عصر و شب: ۲۲.۵٪ - نوبت‌های غیرگردشی شب: ۳۵٪."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "حق اولاد و عائله‌مندی",
                            description = "به ازای هر فرزند، معادل ۳ برابر حداقل مزد روزانه به حقوق ماهانه اضافه می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "پایه سنوات و پاداش",
                            description = "در صورت داشتن بیش از یک سال سابقه در همان کارگاه، پایه سنوات روزانه در محاسبات درج می‌گردد."
                        )
                    )
                ),
                Lesson(
                    id = "salary-08",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "مشاهده نتیجه محاسبات",
                    shortDescription = "بررسی فیش کارکرد ماهانه و خالص دریافتی",
                    icon = Icons.Default.QueryStats,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "جدول جمع‌بندی مالی",
                            description = "در انتهای بخش حقوق، تمام آیتم‌های ناخالص، حق بیمه سهم کارگر (۷٪) و مالیات نمایش داده می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "مبلغ خالص واریزی",
                            description = "رقم نهایی قابل دریافت در کارت برجسته سبز رنگ با امکان کپی یا اشتراک‌گذاری مشخص است."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "تغییر ماه و مقایسه",
                            description = "با تغییر ماه در بالای صفحه می‌توانید حقوق ماه‌های مختلف را با یکدیگر مقایسه کنید."
                        )
                    )
                ),
                Lesson(
                    id = "salary-09",
                    categoryId = "salary_calculation",
                    categoryTitle = "حقوق و دستمزد",
                    title = "تفاوت تب «حقوق و دستمزد» با تب «محاسبات شیفت»",
                    shortDescription = "تفکیک محاسبه ریالی حقوق از محاسبه ساعتی و آماری شیفت‌ها",
                    icon = Icons.Default.HelpOutline,
                    iconTint = Color(0xFF10B981),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "تب محاسبات شیفت (ساعتی و تعدادی)",
                            description = "این بخش فقط روی آمار زمان تمرکز دارد: تعداد شیفت‌های صبح، عصر، شب، روزهای مرخصی، آف‌ها و مجموع ساعات کارکرد."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "تب حقوق و دستمزد (مالی و ریالی)",
                            description = "این بخش آمار ساعات را با نرخ دستمزد، ضرایب قانونی، مزایا و کسورات ادغام کرده و رقم نهایی پول دریافتی را تولید می‌کند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "هم‌افزایی دو تب",
                            description = "هر تغییری در ثبت شیفت‌ها فوراً بر آمار تب اول و در نتیجه بر ارقام مالی تب دوم اثر می‌گذارد."
                        )
                    )
                )
            )
        ),

        // 4. آموزش تقویم
        LearningCategory(
            id = "calendar_guide",
            title = "تقویم",
            description = "شیفت‌ها و برنامه کاری خود را در تقویم ببینید",
            icon = Icons.Default.CalendarMonth,
            color = Color(0xFFF59E0B),
            gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
            lessons = listOf(
                Lesson(
                    id = "calendar-01",
                    categoryId = "calendar_guide",
                    categoryTitle = "تقویم",
                    title = "آشنایی با تقویم",
                    shortDescription = "ساختار تقویم خورشیدی هوشمند با رنگ‌بندی تفکیک‌شده شیفت‌ها",
                    icon = Icons.Default.CalendarMonth,
                    iconTint = Color(0xFFF59E0B),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "طراحی تقویم بر مبنای ماه‌های شمسی",
                            description = "تقویم شیفت‌نگار از فروردین تا اسفند با شروع هفته از شنبه و پایان در جمعه طراحی شده است."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "تفکیک رنگی روزها",
                            description = "هر روز بر اساس شیفت مربوط به آن با نقطه‌ها یا پس‌زمینه رنگی متمایز می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "حالت نمایش متراکم یا عریض",
                            description = "چیدمان تقویم به صورت خودکار بر اساس ابعاد نمایشگر گوشی یا تبلت بهترین تراکم را ارائه می‌دهد."
                        )
                    )
                ),
                Lesson(
                    id = "calendar-02",
                    categoryId = "calendar_guide",
                    categoryTitle = "تقویم",
                    title = "مشاهده تاریخ شمسی",
                    shortDescription = "نمایش روز، ماه، سال و روزهای هفته به همراه مناسبت‌ها",
                    icon = Icons.Default.Today,
                    iconTint = Color(0xFFF59E0B),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "هدر تاریخ در بالای تقویم",
                            description = "نام ماه جاری (مثلاً اردیبهشت) و سال شمسی در بالای تقویم با تایپوگرافی فارسی خوانا درج شده است."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "برجسته بودن روز جاری",
                            description = "امروز با حلقه رنگی دور شماره روز مشخص است تا در یک نگاه متوجه تاریخ امروز شوید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "ستون ایام هفته",
                            description = "سرستون‌ها شامل: ش (شنبه)، ی (یک‌شنبه)، د (دوشنبه)، س (سه‌شنبه)، چ (چهارشنبه)، پ (پنج‌شنبه) و ج (جمعه) هستند."
                        )
                    )
                ),
                Lesson(
                    id = "calendar-03",
                    categoryId = "calendar_guide",
                    categoryTitle = "تقویم",
                    title = "مشاهده شیفت هر روز",
                    shortDescription = "مشاهده نام، ساعت شروع و پایان و نوع شیفت در هر خانه تقویم",
                    icon = Icons.Default.Schedule,
                    iconTint = Color(0xFFF59E0B),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "نشانگر روی هر خانه تقویم",
                            description = "زیر شماره هر روز، نام اختصاری شیفت (ص، ع، ش یا استراحت) درج شده است."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "ضربه روی روز برای جزئیات کامل",
                            description = "با لمس هر خانه، پنجره جزئیات شامل ساعات کارکرد، ساعت ورود و خروج و یادداشت‌های روز باز می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "ویرایش سریع شیفت همان روز",
                            description = "می‌توانید شیفت پیش‌فرض آن روز را در صورت جابه‌جایی با همکار تغییر دهید."
                        )
                    )
                ),
                Lesson(
                    id = "calendar-04",
                    categoryId = "calendar_guide",
                    categoryTitle = "تقویم",
                    title = "حرکت بین ماه‌ها",
                    shortDescription = "ورق زدن ماه‌ها به جلو و عقب و انتخاب سریع سال و ماه",
                    icon = Icons.Default.DateRange,
                    iconTint = Color(0xFFF59E0B),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "کشیدن انگشت (Swipe)",
                            description = "با کشیدن انگشت به چپ یا راست روی تقویم می‌توانید بین ماه‌های متوالی جابه‌جا شوید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "دکمه‌های پیکان ماه قبل و بعد",
                            description = "پیکان‌های چپ و راست در نوار بالای تقویم نیز برای جابه‌جایی تک‌ماهی در دسترس هستند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "دکمه بازگشت به ماه جاری",
                            description = "با لمس آیکون «امروز» در بالای تقویم، بلافاصله به ماه و روز کنونی بازمی‌گردید."
                        )
                    )
                ),
                Lesson(
                    id = "calendar-05",
                    categoryId = "calendar_guide",
                    categoryTitle = "تقویم",
                    title = "مشاهده مناسبت‌ها",
                    shortDescription = "تعطیلات رسمی، مذهبی و ملی ایران در تقویم",
                    icon = Icons.Default.EventNote,
                    iconTint = Color(0xFFF59E0B),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "علامت قرمز رنگ تعطیلات",
                            description = "روزهای تعطیل رسمی تقویم ایران با رنگ قرمز متمایز شده‌اند."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "عنوان مناسبت در کارت پایین",
                            description = "هنگام لمس هر روز تعطیل یا مناسبتی، عنوان دقیق مناسبت در پایین تقویم نوشته می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "تاثیر مناسبت در محاسبه اضافه‌کاری",
                            description = "در صورت کار در این روزها، برنامه به صورت خودکار نرخ تعطیل‌کاری را برای شما در نظر می‌گیرد."
                        )
                    )
                ),
                Lesson(
                    id = "calendar-06",
                    categoryId = "calendar_guide",
                    categoryTitle = "تقویم",
                    title = "استفاده از تقویم برای برنامه‌ریزی",
                    shortDescription = "ثبت مرخصی استحقاقی، استعلاجی، تعویض شیفت و یادداشت روزانه",
                    icon = Icons.Default.CheckCircle,
                    iconTint = Color(0xFFF59E0B),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ثبت مرخصی",
                            description = "با لمس روز و انتخاب گزینه «ثبت مرخصی»، نوع مرخصی (استحقاقی، استعلاجی یا بدون حقوق) را مشخص کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "تعویض شیفت (جابه‌جایی با همکار)",
                            description = "اگر با همکار خود شیفتی را جابه‌جا کرده‌اید، گزینه «تعویض شیفت» را بزنید تا برنامه شما دقیق بماند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "افزودن یادداشت اختصاصی",
                            description = "هرگونه توضیح یا وظیفه مربوط به آن روز را به عنوان یادداشت ثبت کنید تا همیشه در تقویم ذخیره باشد."
                        )
                    )
                )
            )
        ),

        // 5. آموزش گزارش‌ها
        LearningCategory(
            id = "reports_analytics",
            title = "گزارش‌ها",
            description = "اطلاعات کاری خود را بهتر بررسی کنید",
            icon = Icons.Default.QueryStats,
            color = Color(0xFF8B5CF6),
            gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
            lessons = listOf(
                Lesson(
                    id = "reports-01",
                    categoryId = "reports_analytics",
                    categoryTitle = "گزارش‌ها",
                    title = "آشنایی با صفحه گزارش‌ها",
                    shortDescription = "بررسی نمودارها، آمار تفکیکی شیفت‌ها و کارکرد ماهانه",
                    icon = Icons.Default.QueryStats,
                    iconTint = Color(0xFF8B5CF6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ورود به تب گزارش‌ها",
                            description = "تب «گزارش‌ها» را در نوار ناوبری انتخاب کنید تا داشبورد آماری و نمودارهای تحلیلی ظاهر شوند."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "کارت‌های شاخص عملکرد",
                            description = "تعداد روزهای حضور، مرخصی‌ها، غیبت‌ها و ساعات اضافه‌کاری به صورت کارت‌های عددی شکیل قرار دارند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "نمودار سهم شیفت‌ها",
                            description = "نمودار دایره‌ای و میله‌ای، درصد تفکیکی صبح، عصر و شب‌کاری ماه را به وضوح نمایش می‌دهد."
                        )
                    )
                ),
                Lesson(
                    id = "reports-02",
                    categoryId = "reports_analytics",
                    categoryTitle = "گزارش‌ها",
                    title = "گزارش شیفت‌ها",
                    shortDescription = "تعداد روزهای صبح‌کاری، عصرکاری، شب‌کاری، آف و استراحت",
                    icon = Icons.Default.Work,
                    iconTint = Color(0xFF8B5CF6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "شمارش دقیق نوبت‌ها",
                            description = "برنامه بر اساس الگوی فعال، تعداد دقیق هر شیفت انجام‌شده در ماه انتخابی را محاسبه می‌کند."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "محاسبه روزهای آف (استراحت)",
                            description = "تعداد روزهای استراحت میان‌شیفتی و روزهای جمعه در جدول به صورت مجزا شمرده می‌شوند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "بررسی تعادل شیفت‌ها",
                            description = "با این گزارش مطمئن می‌شوید که چرخش شیفت‌های شما عادلانه و طبق استاندارد انجام شده است."
                        )
                    )
                ),
                Lesson(
                    id = "reports-03",
                    categoryId = "reports_analytics",
                    categoryTitle = "گزارش‌ها",
                    title = "گزارش ساعات کاری",
                    shortDescription = "مجموع ساعات کاری انجام‌شده، ساعات اضافه کار و کسری کار",
                    icon = Icons.Default.Schedule,
                    iconTint = Color(0xFF8B5CF6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ساعات موظفی اداری",
                            description = "ساعات الزامی قانونی برای ماه بر حسب روزهای کاری نمایش داده می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "ساعات کارکرد واقعی",
                            description = "جمع واقعی ساعات حضوری که بر اساس ساعات شروع و پایان شیفت‌ها به دست آمده است."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "ساعات مازاد (اضافه کار)",
                            description = "مابه‌التفاوت کارکرد با موظفی به عنوان ساعت اضافه‌کاری تاییدشده علامت‌گذاری می‌گردد."
                        )
                    )
                ),
                Lesson(
                    id = "reports-04",
                    categoryId = "reports_analytics",
                    categoryTitle = "گزارش‌ها",
                    title = "انتخاب بازه زمانی",
                    shortDescription = "فیلتر کردن گزارش‌ها بر اساس ماه جاری، ماه‌های گذشته یا بازه سفارشی",
                    icon = Icons.Default.DateRange,
                    iconTint = Color(0xFF8B5CF6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "انتخابگر ماه در بالای صفحه",
                            description = "با لمس نام ماه می‌توانید هر کدام از ۱۲ ماه سال را برگزینید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "بررسی عملکرد ماه‌های پیشین",
                            description = "سوابق شیفت‌ها و گزارش‌های ماه‌های گذشته به صورت خودکار بایگانی شده و قابل بازخوانی هستند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "به‌روزرسانی آنی نمودارها",
                            description = "به محض تغییر ماه، تمام آمارها، جداول و نمودارهای صفحه بدون تاخیر آپدیت می‌شوند."
                        )
                    )
                ),
                Lesson(
                    id = "reports-05",
                    categoryId = "reports_analytics",
                    categoryTitle = "گزارش‌ها",
                    title = "فیلتر کردن اطلاعات",
                    shortDescription = "تفکیک گزارش بر اساس نوع شیفت، اضافه کار یا مرخصی‌ها",
                    icon = Icons.Default.Task,
                    iconTint = Color(0xFF8B5CF6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "فیلتر بر اساس شیفت خاص",
                            description = "می‌توانید لیست روزها را فقط بر اساس شیفت‌های شب یا فقط روزهای مرخصی فیلتر کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "مشاهده روزهای استعلاجی",
                            description = "بررسی تعداد روزهای بیماری و مرخصی استعلاجی جهت ارائه به تامین اجتماعی یا امور اداری."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "بررسی روزهای جابه‌جایی شیفت",
                            description = "فهرست روزهایی که با همکاران تعویض شیفت داشته‌اید را در یک لیست مشاهده کنید."
                        )
                    )
                ),
                Lesson(
                    id = "reports-06",
                    categoryId = "reports_analytics",
                    categoryTitle = "گزارش‌ها",
                    title = "مشاهده نتایج گزارش",
                    shortDescription = "خروجی متنی، نمودارهای گرافیکی و تحلیل وضعیت کاری",
                    icon = Icons.Default.Speed,
                    iconTint = Color(0xFF8B5CF6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "بررسی جدول تفصیلی",
                            description = "جدول جامع کارکرد تمام روزهای ماه را با نام شیفت، ساعت و وضعیت لیست می‌کند."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "اشتراک‌گذاری خلاصه گزارش",
                            description = "امکان کپی کردن متن خلاصه کارکرد ماه برای ارسال به سرپرست یا همکاران در پیام‌رسان‌ها."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "خروجی مطمئن جهت بررسی فیش حقوقی",
                            description = "نتایج این گزارش بهترین مرجع برای تطبیق با فیش حقوقی صادرشده از سوی شرکت است."
                        )
                    )
                )
            )
        ),

        // 6. آموزش اعلان‌ها و یادآوری
        LearningCategory(
            id = "notifications_reminders",
            title = "اعلان‌ها و یادآوری",
            description = "هیچ شیفت مهمی را فراموش نکنید",
            icon = Icons.Default.NotificationsActive,
            color = Color(0xFFEC4899),
            gradientColors = listOf(Color(0xFFEC4899), Color(0xFFBE185D)),
            lessons = listOf(
                Lesson(
                    id = "notif-01",
                    categoryId = "notifications_reminders",
                    categoryTitle = "اعلان‌ها و یادآوری",
                    title = "فعال‌سازی اعلان‌ها",
                    shortDescription = "روشن کردن سیستم هوشمند هشدار نوبت‌کاری در تنظیمات",
                    icon = Icons.Default.NotificationsActive,
                    iconTint = Color(0xFFEC4899),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ورود به بخش اعلان و هشدار در تنظیمات",
                            description = "در منوی تنظیمات، گزینه «اعلان و هشدار» را انتخاب کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "فعال کردن سوئیچ «یادآوری شیفت»",
                            description = "سوئیچ اصلی اعلان را روشن کنید تا سیستم هشدار هوشمند برنامه فعال شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "ارسال اعلان تستی",
                            description = "با لمس گزینه «ارسال اعلان تستی»، یک اعلان آزمایشی دریافت کرده و از عملکرد صحیح آن اطمینان یابید."
                        )
                    ),
                    proTip = "در گوشی‌های اندروید ۱۳ و بالاتر، هنگام فعال‌سازی حتماً دکمه «Allow / اجازه دادن» به دسترسی اعلان را لمس کنید."
                ),
                Lesson(
                    id = "notif-02",
                    categoryId = "notifications_reminders",
                    categoryTitle = "اعلان‌ها و یادآوری",
                    title = "تنظیم یادآوری شیفت",
                    shortDescription = "تعیین فاصله زمانی هشدار: ۳۰ دقیقه، ۱ ساعت، ۲ ساعت یا شب قبل",
                    icon = Icons.Default.Alarm,
                    iconTint = Color(0xFFEC4899),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "انتخاب فاصله زمانی هشدار",
                            description = "مشخص کنید اعلان چند ساعت قبل از شروع نوبت کاری برای شما ارسال شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "گزینه‌های زمان‌بندی",
                            description = "می‌توانید ۳۰ دقیقه قبل، ۱ ساعت قبل، ۲ ساعت قبل یا ساعت ۲۱:۰۰ شب قبل را انتخاب کنید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "مناسب برای مسیر رفت‌وآمد",
                            description = "اگر فاصله محل کار شما دور است، گزینه ۲ ساعت قبل به شما زمان کافی برای آماده شدن می‌دهد."
                        )
                    )
                ),
                Lesson(
                    id = "notif-03",
                    categoryId = "notifications_reminders",
                    categoryTitle = "اعلان‌ها و یادآوری",
                    title = "زمان‌بندی اعلان‌ها",
                    shortDescription = "تنظیم خودکار اعلان‌ها بر اساس ساعت شروع شیفت‌های چرخشی",
                    icon = Icons.Default.Schedule,
                    iconTint = Color(0xFFEC4899),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "تطبیق خودکار با نوع شیفت",
                            description = "ساعت اعلان برای شیفت صبح، عصر و شب به طور خودکار و جداگانه محاسبه می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "عدم ارسال در روزهای استراحت",
                            description = "در روزهای آف و تعطیل، اعلانی فرستاده نمی‌شود تا آرامش استراحت شما حفظ گردد."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "اجرا با سیستم استاندارد WorkManager",
                            description = "حتی اگر برنامه بسته باشد، سیستم زمان‌بند اندروید در زمان مقرر هشدار را نمایش می‌دهد."
                        )
                    )
                ),
                Lesson(
                    id = "notif-04",
                    categoryId = "notifications_reminders",
                    categoryTitle = "اعلان‌ها و یادآوری",
                    title = "مدیریت اعلان‌ها",
                    shortDescription = "اعلان دائمی نوار وضعیت و مشاهده وضعیت شیفت امروز در قفل صفحه",
                    icon = Icons.Default.Today,
                    iconTint = Color(0xFFEC4899),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "اعلان دائمی (Persistent Notification)",
                            description = "با فعال‌سازی این قابلیت، همیشه یک کارت جمع‌وجور از شیفت امروز در نوار نوتیفیکیشن گوشی وجود خواهد داشت."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "مشاهده بدون باز کردن قفل گوشی",
                            description = "در صفحه قفل گوشی نیز نام شیفت و ساعت شروع/پایان نمایش داده می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "یادآوری وظایف کاری (Tasks)",
                            description = "علاوه بر شیفت، می‌توانید اعلان کارهای ثبت‌شده در بخش مدیریت وظایف را نیز فعال کنید."
                        )
                    )
                ),
                Lesson(
                    id = "notif-05",
                    categoryId = "notifications_reminders",
                    categoryTitle = "اعلان‌ها و یادآوری",
                    title = "بررسی مجوزهای اعلان اندروید",
                    shortDescription = "رفع مشکل عدم دریافت اعلان در برخی گوشی‌ها و مدیریت باتری",
                    icon = Icons.Default.Security,
                    iconTint = Color(0xFFEC4899),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "بررسی دسترسی Notifications",
                            description = "در تنظیمات گوشی > برنامه‌ها > شیفت‌نگار > مجوزها، گزینه اعلان‌ها را روی مجاز (Allow) بگذارید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "بهینه‌سازی باتری (Battery Optimization)",
                            description = "در برخی برندها (شیائومی، هواوی، سامسونگ)، بهینه‌سازی باتری برنامه شیفت‌نگار را روی «نامحدود / Don't optimize» بگذارید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "روشن بودن Autostart",
                            description = "در رابط‌های کاربری خاص (مثل MIUI)، دسترسی شروع خودکار (Autostart) را برای برنامه فعال نمایید."
                        )
                    )
                )
            )
        ),

        // 7. ابزارهای کاربردی
        LearningCategory(
            id = "useful_tools",
            title = "ابزارهای کاربردی",
            description = "ابزارهای کمکی برای استفاده روزمره",
            icon = Icons.Default.Build,
            color = Color(0xFF0D9488),
            gradientColors = listOf(Color(0xFF0D9488), Color(0xFF0F766E)),
            lessons = listOf(
                Lesson(
                    id = "tools-01",
                    categoryId = "useful_tools",
                    categoryTitle = "ابزارهای کاربردی",
                    title = "ماشین‌حساب شیفت و کارکرد",
                    shortDescription = "محاسبه سریع ساعات کاری بین دو ساعت، شیفت‌های ترکیبی و اختلاف ساعات",
                    icon = Icons.Default.Calculate,
                    iconTint = Color(0xFF0D9488),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ورود به ماشین‌حساب شیفت",
                            description = "از منوی ماشین‌حساب در برنامه استفاده کنید تا اختلاف ساعات کاری بین ورود و خروج را به صورت دقیق محاسبه کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "پشتیبانی از شیفت‌های گذرنده از نیمه‌شب",
                            description = "اگر ساعت ورود شما ۲۲:۰۰ و خروج ۰۶:۰۰ صبح باشد، ماشین‌حساب به طور خودکار اختلاف ۸ ساعت را محاسبه می‌کند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "کسر ساعات استراحت و ناهار",
                            description = "می‌توانید مدت زمان استراحت یا ناهاری را مشخص کنید تا از مجموع کارکرد کسر شود."
                        )
                    )
                ),
                Lesson(
                    id = "tools-02",
                    categoryId = "useful_tools",
                    categoryTitle = "ابزارهای کاربردی",
                    title = "مدیریت کارها و وظایف (Tasks)",
                    shortDescription = "ثبت چک‌لیست کارهای روزانه، اولویت‌بندی و یادآوری وظایف کاری",
                    icon = Icons.Default.Task,
                    iconTint = Color(0xFF0D9488),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ورود به بخش مدیریت کارها",
                            description = "از تنظیمات یا داشبورد وارد «مدیریت کارها» شوید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "ثبت وظیفه جدید",
                            description = "عنوان کار، تاریخ، اولویت (کم، متوسط، زیاد) و یادآوری را تعیین کرده و ذخیره کنید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "علامت‌گذاری انجام کار",
                            description = "پس از اتمام وظیفه، با تیک زدن روی آن کار را به وضعیت تکمیل‌شده منتقل کنید."
                        )
                    )
                ),
                Lesson(
                    id = "tools-03",
                    categoryId = "useful_tools",
                    categoryTitle = "ابزارهای کاربردی",
                    title = "یادداشت‌گذاری روزانه در تقویم",
                    shortDescription = "ثبت نکات مهم شیفت، حوادث کاری و تعویض نوبت در هر روز",
                    icon = Icons.Default.EventNote,
                    iconTint = Color(0xFF0D9488),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "انتخاب روز در تقویم",
                            description = "روز مورد نظر را لمس کرده و گزینه «افزودن یادداشت» را بزنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "نوشتن گزارش روزانه",
                            description = "نکات مهم تحویل شیفت، قطعی دستگاه‌ها یا توضیحات سرپرست را بنویسید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "نمایش نشانگر یادداشت",
                            description = "روزهایی که دارای یادداشت هستند با یک علامت کوچک در تقویم مشخص می‌مانند."
                        )
                    )
                ),
                Lesson(
                    id = "tools-04",
                    categoryId = "useful_tools",
                    categoryTitle = "ابزارهای کاربردی",
                    title = "پشتیبان‌گیری و بازیابی اطلاعات",
                    shortDescription = "ذخیره فایل پشتیبان JSON از تمام شیفت‌ها و بازیابی آسان در گوشی جدید",
                    icon = Icons.Default.Restore,
                    iconTint = Color(0xFF0D9488),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ایجاد فایل پشتیبان (Backup)",
                            description = "در تنظیمات وارد «پشتیبان‌گیری» شده و دکمه «ذخیره فایل پشتیبان» را لمس کنید تا فایلی با پسوند JSON در پوشه دانلود ذخیره شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "انتقال فایل به گوشی دیگر",
                            description = "می‌توانید فایل بکاپ را از طریق پیام‌رسان‌ها یا بلوتوث به گوشی دیگر خود بفرستید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "بازیابی اطلاعات (Restore)",
                            description = "در گوشی جدید با انتخاب فایل پشتیبان، تمام شیفت‌ها، مرخصی‌ها و تنظیمات بدون کم‌وکاست بازیابی می‌شوند."
                        )
                    )
                )
            )
        ),

        // 8. حساب و امنیت
        LearningCategory(
            id = "account_security_guide",
            title = "حساب و امنیت",
            description = "حساب و دسترسی خود را مدیریت کنید",
            icon = Icons.Default.Security,
            color = Color(0xFF14B8A6),
            gradientColors = listOf(Color(0xFF14B8A6), Color(0xFF0D9488)),
            lessons = listOf(
                Lesson(
                    id = "sec-01",
                    categoryId = "account_security_guide",
                    categoryTitle = "حساب و امنیت",
                    title = "مدیریت پروفایل",
                    shortDescription = "تنظیم نام، نام خانوادگی، شماره پرسنلی، عنوان شغلی و گروه کاری",
                    icon = Icons.Default.Person,
                    iconTint = Color(0xFF14B8A6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "ورود به بخش حساب و امنیت",
                            description = "در منوی تنظیمات، کارت اول یعنی «حساب و امنیت» را لمس کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "ویرایش کارت پرسنلی",
                            description = "روی دکمه «ویرایش مشخصات» ضربه بزنید و نام، کد پرسنلی و سمت شغلی خود را وارد کنید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "نمایش شخصی‌سازی‌شده",
                            description = "نام شما در صفحه اصلی، فیش‌ها و پیام‌های خوش‌آمدگویی برنامه درج خواهد شد."
                        )
                    )
                ),
                Lesson(
                    id = "sec-02",
                    categoryId = "account_security_guide",
                    categoryTitle = "حساب و امنیت",
                    title = "امنیت و رمز ورود",
                    shortDescription = "تعریف و تغییر پین‌کد ۴ تا ۶ رقمی برای ورود به برنامه",
                    icon = Icons.Default.Lock,
                    iconTint = Color(0xFF14B8A6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "فعال‌سازی رمز ورود (PIN)",
                            description = "در صفحه حساب و امنیت، سوئیچ «رمز عبور عددی» را روشن کنید."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "تعریف رمز جدید",
                            description = "یک رمز ۴ تا ۶ رقمی وارد کرده و برای تایید یک‌بار دیگر آن را تکرار کنید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "تغییر یا حذف رمز",
                            description = "هر زمان با وارد کردن رمز قبلی می‌توانید رمز جدید تعیین کرده یا قفل را خاموش کنید."
                        )
                    )
                ),
                Lesson(
                    id = "sec-03",
                    categoryId = "account_security_guide",
                    categoryTitle = "حساب و امنیت",
                    title = "فعال‌سازی اثر انگشت",
                    shortDescription = "ورود فوق‌سریع با سنسور بیومتریک و اثر انگشت گوشی",
                    icon = Icons.Default.Fingerprint,
                    iconTint = Color(0xFF14B8A6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "بررسی حسگر بیومتریک دستگاه",
                            description = "برنامه به صورت خودکار پشتیبانی گوشی شما از سنسور اثر انگشت را بررسی می‌کند."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "روشن کردن ورود با اثر انگشت",
                            description = "سوئیچ «ورود بیومتریک / اثر انگشت» را روشن کرده و یک‌بار انگشت خود را روی حسگر بگذارید."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "ورود ایمن و فوری",
                            description = "از این پس با لمس سنسور اثر انگشت، بدون نیاز به تایپ پین‌کد وارد برنامه می‌شوید."
                        )
                    )
                ),
                Lesson(
                    id = "sec-04",
                    categoryId = "account_security_guide",
                    categoryTitle = "حساب و امنیت",
                    title = "مدیریت امنیت برنامه",
                    shortDescription = "تنظیم قفل خودکار هنگام اجرای برنامه برای حفظ محرمانگی اطلاعات حقوق و شیفت",
                    icon = Icons.Default.Security,
                    iconTint = Color(0xFF14B8A6),
                    steps = listOf(
                        LessonStep(
                            stepNumber = 1,
                            title = "قفل هنگام خروج از برنامه",
                            description = "با فعال کردن «قفل در شروع برنامه»، به محض بستن و باز کردن مجدد، صفحه ورود ظاهر می‌شود."
                        ),
                        LessonStep(
                            stepNumber = 2,
                            title = "حفظ محرمانگی ارقام حقوق و شیفت",
                            description = "اطلاعات مالی، حقوق و شیفت‌های شما در برابر مشاهده دیگران کاملاً محفوظ می‌ماند."
                        ),
                        LessonStep(
                            stepNumber = 3,
                            title = "امنیت بدون نیاز به اینترنت",
                            description = "تمامی داده‌های امنیتی و رمزها به صورت محلی و رمزنگاری‌شده در حافظه دستگاه شما نگهداری می‌شوند."
                        )
                    )
                )
            )
        )
    )

    /**
     * Flat list of all lessons across all categories for easy searching and indexed navigation.
     */
    val allLessons: List<Lesson> = categories.flatMap { it.lessons }

    /**
     * Find a lesson by its unique ID.
     */
    fun findLessonById(id: String): Lesson? = allLessons.find { it.id == id }

    /**
     * 3 Featured lessons for the "اگر تازه شروع کرده‌اید" (Getting Started) section.
     */
    val gettingStartedLessons: List<Lesson> = listOfNotNull(
        findLessonById("quick-01"),
        findLessonById("shifts-05"),
        findLessonById("quick-04")
    )
}
