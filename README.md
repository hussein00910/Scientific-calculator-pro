# الحاسبة العلمية — Scientific Calculator Pro

تطبيق أندرويد: آلة حاسبة علمية بواجهة عربية وأزرار مجسّمة كأنها آلة حاسبة حقيقية.

- Kotlin + Jetpack Compose + Material 3
- خط Cairo مضمّن داخل التطبيق (يعمل دون إنترنت)
- فاتح وداكن حسب إعداد الهاتف
- لا يطلب أي صلاحية

## تنزيل الـ APK

كل دفعة (push) تبني APK تلقائياً عبر GitHub Actions:
**Actions ← آخر تشغيل لـ "Build APK" ← Artifacts ← `scientific-calculator-debug-apk`**.
الملف المنزَّل مضغوط (zip)؛ فكّه لتحصل على `app-debug.apk`.

## المراحل

| المرحلة | المحتوى | الحالة |
|---|---|---|
| 1 | الأساس: المشروع، الثيم، الخط، الأزرار المجسّمة، العمليات الأربع والأقواس والنسبة | ✅ |
| 2 | الدوال العلمية: الجذر، القوة، المثلثية وعكسها، اللوغاريتمات، π و e، درجات/راديان، الذاكرة | ✅ |
| 3 | سجل العمليات محفوظ في Room + شاشة السجل، شاشة عرض مستقلة ولوحة أزرار في إطار | ✅ |
| 4 | تصميم الحاسبة العلمية الكلاسيكية: جسم واحد، شاشة LCD، الدوال الثانية فوق الأزرار، زر EXP | ✅ |

## بنية المجلدات

```
app/src/main/java/com/hussein/scicalc/
├── MainActivity.kt         التنقل بين الحاسبة والسجل
├── SciCalcApp.kt           إنشاء قاعدة البيانات (حقن يدوي)
├── core/data/              قاعدة Room
├── core/ui/
│   ├── theme/        الألوان (Color.kt) والخط والثيم
│   ├── icons/        كل الأيقونات في ملف واحد
│   └── components/   الزر المجسّم Key3D
└── feature/calculator/
    ├── domain/       محرك المعادلات وقواعد الإدخال (Kotlin خالص + اختبارات)
    └── presentation/ الشاشة و ViewModel
feature/history/
    ├── data/         جدول السجل و DAO و Repository
    └── presentation/ شاشة السجل و ViewModel
```

قرارات المشروع موثّقة في [`docs/PROJECT_DECISIONS.md`](docs/PROJECT_DECISIONS.md).

خط Cairo مرخّص بـ SIL Open Font License — انظر `licenses/Cairo-OFL.txt`.
