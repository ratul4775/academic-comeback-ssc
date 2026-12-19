# Academic Comeback SSC — Native Kotlin (Nothing OS UI)

সম্পূর্ণ **অফলাইন** Native Android **Kotlin + Jetpack Compose** অ্যাপ — **Nothing OS** ডিজাইন স্টাইলে তৈরি (Pure OLED Black `#000000`, Stark White `#FFFFFF`, Graphite `1dp` borders, Monospace typography এবং Signature Signal Red `#D71921`)।

## মূল ফিচারসমূহ
- **Nothing OS Dot-Matrix Countdown**: লাইভ `DAY : HR : MIN : SEC` কাউনডাউন ও ৯০/৬০/৪০/৩০/কাস্টম দিনের ক্যালেন্ডার গ্রিড।
- **৪-ধাপের SSC প্রস্তুতি**: প্রতিটি বিষয়ে `বেসিক → সংক্ষিপ্ত (ক, খ) → অনুধাবনমূলক → সৃজনশীল (গ, ঘ)` চেকলিস্ট।
- **ব্লাটিং নোট + ক্যামেরা ছবি (১০০% অফলাইন)**: `FileProvider` ও `filesDir/notes/` ব্যবহার করে ছবি স্থায়ীভাবে ফোনে সেভ থাকে।
- **Exact Offline AlarmManager**: নোট সেভ করলে **১৫ মিনিট (বা কাস্টম)** এবং **১, ৩, ৭, ১৪ ও ৩০ দিন** পর স্বয়ংক্রিয় Android অ্যালার্ম। ফোন রিস্টার্ট হলেও `BootReceiver` অ্যালার্ম ফিরিয়ে আনে।
- **জাপানি, চাইনিজ ও বিশ্বব্যাপী ১২টি স্টাডি মেথড**: Nothing OS মনোক্রোম + রেড অ্যানিমেটেড কার্টুন বালক Canvas টিউটোরিয়াল ও লাইভ পোমোডোরো টাইমার।
- **হোম ওয়ার্কআউট, ইয়োগা ও জলাইন ফিটনেস**: কোনো যন্ত্রপাতি ছাড়াই অ্যানিমেটেড টিউটোরিয়াল ও টাইমার।

## ফ্রি ইনস্টলযোগ্য `.apk` বানানোর সবচেয়ে সহজ নিয়ম (GitHub Actions — পিসি লাগবে না!)

এই জিপ ফাইলের ভেতরে আগে থেকেই `.github/workflows/build-apk.yml` যুক্ত করা আছে।

1. **GitHub** (`github.com`)-এ লগইন করে একটি নতুন **Repository** বানাও (যেমন: `academic-comeback-ssc`)।
2. এই ফোল্ডারের সব ফাইল (`.github` ফোল্ডার সহ!) ওই রিপোজিটরিতে আপলোড বা push করো।
3. রিপোজিটরির উপরের **Actions** ট্যাবে যাও।
4. অটোমেটিক **"Build Android APK"** রান হবে (সাধারণত ৩–৫ মিনিট লাগে)।
5. বিল্ড সবুজ (`✓`) হলে সেটিতে ক্লিক করে নিচে **Artifacts** সেকশন থেকে **`Academic-Comeback-SSC-APK`** ডাউনলোড করো — এর ভেতরেই ইনস্টলযোগ্য **`app-debug.apk`** ফাইলটি থাকবে!
6. ফোনে ডাউনলোড করে ইনস্টল করো (**১০০% অফলাইনে চলবে**)।

## Android Studio-তে রান করতে চাইলে
- Android Studio খুলে **Open** দিয়ে `academic-comeback-kotlin` ফোল্ডারটি সিলেক্ট করো।
- Gradle sync শেষ হলে **Build → Build Bundle(s) / APK(s) → Build APK(s)** ক্লিক করো।
