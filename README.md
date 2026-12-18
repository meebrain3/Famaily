# Famaily — عائلة واحدة

منصة لتبادل الأشياء الزائدة بين أفراد المجتمع، بواجهة عربية RTL على الويب وAndroid.

## هيكل المستودع
- `website/`: نسخة ويب متجاوبة عربية RTL، منشورة عبر GitHub Pages workflow.
- `android/`: تطبيق Android باستخدام Kotlin وJetpack Compose.
- `backend/`: API باستخدام Cloudflare Workers.
- `backend/migrations/`: مخطط قاعدة بيانات Cloudflare D1.
- `backend/docs/`: توثيق مسارات API.

## تشغيل نسخة الويب محليًا
افتح `website/index.html` في المتصفح. النسخة الحالية تعرض بيانات تجريبية، وتتيح البحث والتصفية وإضافة عرض محليًا داخل الصفحة.

## نشر الموقع
يعمل GitHub Actions workflow باسم **Deploy Famaily Website** عند تحديث `website/` على فرع `main`، أو يدويًا من تبويب Actions. بعد نجاح أول نشر، يظهر رابط الموقع في تفاصيل عملية النشر. قد يتطلب GitHub Pages تفعيل صلاحية النشر من إعدادات المستودع.

## تشغيل Android
افتح مجلد `android/` في Android Studio، ثم نفّذ Gradle Sync وشغّل التطبيق على جهاز أو محاكي.

## إعداد الباك إند
راجع `backend/README.md` لإعداد Cloudflare D1 وR2 وWorkers.

## الحالة
الويب وAndroid واجهتان تأسيسيتان ببيانات تجريبية. لم يتم نشر Worker أو ربط الواجهات بعنوان API الفعلي بعد. يجب استكمال المصادقة وتدفق إنشاء الحسابات واختبارات الصلاحيات قبل تفعيل النشر العام والتبادل الحقيقي.
