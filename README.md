# قفشتك Qafashtak

منصة ألعاب جماعية أوفلاين على موبايل واحد (الجاسوس + قربت) — Kotlin + Jetpack Compose.

كل push على main بيبني APK موقّع بمفتاح الإصدار وبينزل في Releases.

## الإصدار

قبل نشر نسخة جديدة، عدّل `version.properties`:

- `VERSION_CODE`: رقم يزيد مع كل إصدار.
- `VERSION_NAME`: اسم الإصدار اللي هيظهر في التاج والريليز.

## التوقيع

مفتاح الإصدار **مش** موجود في الريبو. الـCI بيقرأه من GitHub Secrets:

| Secret | القيمة |
|---|---|
| `QAFASHTAK_KEYSTORE_B64` | ملف `qafashtak-release.jks` مشفّر Base64 |
| `QAFASHTAK_STORE_PASSWORD` | باسورد الـkeystore |
| `QAFASHTAK_KEY_ALIAS` | `qafashtak` |
| `QAFASHTAK_KEY_PASSWORD` | باسورد المفتاح |

بناء release محلي بدون المفاتيح بيفشل عن قصد، علشان ما ينشرش APK موقّع بمفتاح الـdebug.

## الخط

Tajawal (رخصة OFL)
