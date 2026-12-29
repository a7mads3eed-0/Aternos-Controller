# AMEER STUDIO

واجهة عربية لإنشاء مشاريع الويب والألعاب ومشاريع Minecraft Java وBedrock.

## الملفات
- `index.html`: واجهة الاستوديو.
- `worker.js`: وسيط Cloudflare Worker لطلبات OpenAI Responses API.
- `wrangler.toml`: إعدادات النشر.

## تشغيل الواجهة
افتح رابط GitHub Pages بعد تفعيل Pages من إعدادات المستودع واختيار فرع `main` ومجلد الجذر.

## تشغيل الذكاء الاصطناعي
1. انشر هذا المجلد كـ Cloudflare Worker باستخدام Wrangler.
2. أضف مفتاح API كـ Secret باسم `OPENAI_API_KEY` باستخدام `wrangler secret put OPENAI_API_KEY`.
3. تأكد من ضبط `ALLOWED_ORIGINS` على أصل صفحة GitHub Pages الفعلي.
4. أدخل رابط Worker المنتهي بـ `/api/generate` داخل الواجهة.

لا تضع مفتاح API في `index.html` أو أي ملف عام. استخدام OpenAI API وفوترته منفصلان عن اشتراك ChatGPT. تحقق من اسم النموذج المتاح لحساب API واضبط `OPENAI_MODEL` إذا لزم الأمر.

## ملاحظة
هذا المستودع يحتوي على الواجهة والوسيط فقط. لا يصبح التوليد الفعلي متاحاً قبل نشر Worker وضبط Secret صالح. لم يتم تضمين أي مفاتيح أو أسرار.
