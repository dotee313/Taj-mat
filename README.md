# Taj-mat — Android Receiver (Kotlin)

تطبيق أندرويد (Kotlin + Jetpack Compose) يعمل كـ **مستقبِل (Receiver)** لاستقبال بث من أجهزة أخرى،
مع **توافق Samsung Smart View** (عبر MediaSession + HTTP receiver).

مستفيد من تفكيك SuperCast 2.28.0 (`com.SuperCast`):
- بروتوكول HTTP: `POST http://<ip>:8000/api/v1/play` (JSON: stream_type, media_type, action, uri, time).
- نموذج الجهاز DLNA (deviceName, deviceIP, port, version, sn, ccode).
- اكتشاف IP الهاتف (واجهة wlan0، IPv4).

## البث الحي / Live Screen
- لتفعيل وضع استقبال الشاشة الحي: `POST /api/v1/play` مع `media_type: "screen"` أو بدون `uri`.
- لإرسال إطار شاشة: `POST /api/v1/screen/frame` مع `Content-Type: image/jpeg` وbody صورة JPEG.
- حالة الاستقبال: `GET /api/v1/screen`.
- واجهة العرض داخل التطبيق: زر **Live Screen** في الشاشة الرئيسية.
- هذا بث شاشة على مستوى التطبيق (App-level)، وليس Miracast sink نظامي.

## البناء
1. افتح في Android Studio (أو Code mode).
2. نفّذ `./gradlew assembleDebug` (أو استخدم Gradle wrapper: `gradle wrapper` أولاً إن لم يكن موجودًا).
3. APK في `app/build/outputs/apk/debug/`.

## CI
`.github/workflows/build.yml` يبني APK تلقائيًا عند push.

## الأمان
- لا تضع توكن GitHub في الكود.
- الخادم (port 8000) يعمل افتراضيًا على الشبكة المحلية؛ "السماح من شبكات خارجية" افتراضيًا off.
