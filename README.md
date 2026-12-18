# Famaily — عائلة واحدة

منصة لتبادل الأشياء الزائدة بين أفراد المجتمع، بواجهة Android عربية RTL.

## هيكل المستودع
- `android/`: تطبيق Android باستخدام Kotlin وJetpack Compose.
- `backend/`: API باستخدام Cloudflare Workers.
- `backend/migrations/`: مخطط قاعدة بيانات Cloudflare D1.
- `backend/docs/`: توثيق مسارات API.

## تشغيل Android
افتح مجلد `android/` في Android Studio، ثم نفّذ Gradle Sync وشغّل التطبيق على جهاز أو محاكي.

## إعداد الباك إند
راجع `backend/README.md` لإعداد Cloudflare D1 وR2 وWorkers.

## الحالة
المشروع حاليًا نسخة تأسيسية: واجهة Android تعرض بيانات تجريبية، والباك إند يحتوي على مسارات أولية. لم يتم نشر Worker أو ربط تطبيق Android بعنوان API الفعلي بعد. يجب استكمال المصادقة وتدفق إنشاء الحسابات واختبارات الصلاحيات قبل الإنتاج.
