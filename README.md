# عائلة واحدة — Famaily

تطبيق Android أصلي لتبادل الأشياء الزائدة بين أفراد المجتمع.

## التقنية الأساسية
- Kotlin
- Jetpack Compose وMaterial 3
- Android Studio / Gradle
- Application ID: `com.aylawahda.app`
- الحد الأدنى Android 7.0 (API 24)

## فتح المشروع وبناؤه
1. افتح مجلد `android/` في Android Studio.
2. نفّذ Gradle Sync.
3. شغّل التطبيق على جهاز أو محاكي، أو نفّذ `assembleDebug`.

## تنزيل APK
عند كل تحديث لتطبيق Android على فرع `main`، يقوم GitHub Actions ببناء التطبيق ونشر APK في صفحة Releases:
https://github.com/meebrain3/Famaily/releases

ملف `Famaily-Android.apk` هو نسخة Debug قابلة للتثبيت وموقعة بمفتاح Debug الذي ينشئه Gradle تلقائيًا.
أما `Famaily-Android-release-unsigned.apk` فهي نسخة Release غير موقعة، وتحتاج إعداد مفتاح توقيع قبل توزيعها كتطبيق إنتاجي.

## بنية الخادم
مجلد `backend/` خدمة API اختيارية مبنية على Cloudflare Workers مع D1 وR2. هذه خدمة خلفية منفصلة عن تطبيق الهاتف؛ واجهة المستخدم وتطبيق العميل Android أصليان بـ Kotlin. يلزم إعداد ونشر الخدمة وربط التطبيق بها قبل تفعيل الحسابات والتبادل الفعلي.

## الحالة
تطبيق Android هو المنتج الأساسي. لا توجد عملية نشر ويب ضمن مسار الإصدار. لا تضع مفاتيح توقيع أو أسرار API داخل المستودع.
