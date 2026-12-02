# حاسب صابر (Hsabsaber)

تطبيق ويب خفيف (PWA) لحساب تكلفة الوحدة والأرباح ومقارنة الخيارات وحفظ السجلات — يعمل دون اتصال بالإنترنت، **مع تطبيق أندرويد أصلي ومزامنة سحابية (Supabase)**.

## المزايا

- **قسم الشراء**: إجمالي سعر الشراء ÷ عدد الوحدات = سعر شراء الوحدة (محسوب تلقائياً)
- **قسم البيع**: ربح الوحدة بنسبة % أو بمبلغ ثابت → سعر البيع الرسمي والإجماليات
- **المقارنة**: إضافة عدة خيارات (موردين/أصناف) وتحديد الأفضل حسب 5 معايير (أعلى ربح، أفضل هامش، أقل تكلفة، أعلى عائد…)
- **السجل**: عرض الأصناف مجمّعة حسب التاريخ مع فلترة بالاسم والوقت
- **الإجماليات**: أرباح اليوم/الشهر/الإجمالي، مبيعات آخر 7 أيام، أفضل 5 أصناف
- **نسخ احتياطي**: تصدير/استيراد JSON
- **PWA**: تثبيت على الهاتف وعمل Offline عبر Service Worker

## الملفات

| ملف | الوصف |
|-----|-------|
| `index.html` | تطبيق الويب كاملاً (HTML + CSS + JS) |
| `manifest.json` | ملف PWA للتثبيت |
| `sw.js` | Service Worker للعمل دون اتصال |
| `icon.svg` | أيقونة التطبيق |
| `android/` | **تطبيق أندرويد أصلي (Kotlin + Jetpack Compose)** |
| `supabase/schema.sql` | مخطط قاعدة البيانات (شغّله في SQL Editor) |
| `.github/workflows/android.yml` | بناء APK تلقائياً عبر GitHub Actions |

---

## 📱 تطبيق الأندرويد

تطبيق أصلي بواجهة **Jetpack Compose** يعيد كل مزايا نسخة الويب، مع:

- **قاعدة بيانات محلية (Room)** — يعمل دون إنترنت بالكامل (محلي أولاً)
- **مزامنة سحابية مع Supabase** — رفع التعديلات وجلب الأحدث تلقائياً (WorkManager، الأحدث يفوز)
- **4 تبويبات**: إضافة • مقارنة • سجل • إجماليات

### بناء APK

**طريقة 1 — تلقائياً (GitHub Actions):**
ادفع الكود وستجد APK جاهزاً في: **Actions → Android APK → Run → Artifact `hsabsaber-apk`**

**طريقة 2 — محلياً:**
```bash
cd android
./gradlew assembleRelease
# الملف: app/build/outputs/apk/release/app-release.apk
```

### إعداد Supabase (3 خطوات)

1. **أنشئ الجداول**: افتح [Supabase Dashboard](https://supabase.com/dashboard) → مشروعك → **SQL Editor** → الصق محتوى `supabase/schema.sql` → **Run**
2. **خذ المفتاح**: Project Settings → API → **anon public**
3. **ضع المفتاح** في `android/local.properties`:
   ```properties
   sdk.dir=/path/to/android/sdk
   SUPABASE_ANON_KEY=eyJhbGciOi...
   ```
   (أو كمتغير بيئة `SUPABASE_ANON_KEY` في GitHub Secrets عند البناء عبر Actions)

> بدون المفتاح يعمل التطبيق محلياً بشكل كامل وتُؤجّل المزامنة حتى تضيّقه.

> ⚠️ السياسات الحالية تسمح للمفتاح العام بالكتابة (تطبيق شخصي). عند النشر لمستخدمين آخرين أضف Supabase Auth وقيّد السياسات.

---

## تشغيل نسخة الويب

```bash
python3 -m http.server 8080
# ثم افتح http://localhost:8080
```

أي خادم ملفات ثابت آخر يكفي — لا حاجة لخطوة بناء. البيانات تُحفظ محلياً في `localStorage`.

---

## النشر على Vercel

النسخة الويب (PWA) ملفات ثابتة تماماً — لا تحتاج خطوة بناء:

1. افتح [vercel.com](https://vercel.com) → **Add New → Project**
2. استورد مستودع `MokhtarAlkmaly/Hsabsaber` (سيُكتشف الإطار تلقائياً كـ *Other*)
3. اضغط **Deploy** — ينتهي برابط مثل `hsabsaber.vercel.app`

إعدادات النشر مضمّنة في `vercel.json` (مخرجات من جذر المستودع + ترويسات مناسبة لـPWA حتى يتحدّث `sw.js` فوراً). بعد أول نشر، كل دفع إلى `main` يُنشر تلقائياً.

> نسخة أندرويد تُبنى على GitHub Actions وتُحمَّل من تبويب Artifacts في صفحة Actions (ملف `hsabsaber-apk`).

