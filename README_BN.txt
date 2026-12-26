বেবি তুমি কট — Android Studio Project (পরীক্ষামূলক)

গুরুত্বপূর্ণ:
- এটি APK নয়; Android Studio দিয়ে build করার source project।
- এই পরিবেশে Android SDK/Gradle build tools নেই, তাই এখানে APK compile করে যাচাই করা সম্ভব হয়নি।
- Chamet/Chrome-এর অপর পক্ষের অডিও সরাসরি ক্যাপচার করা হয় না। এই প্রোটোটাইপ ফোনের MIC ব্যবহার করে; ফোনের স্পিকার থেকে আসা শব্দ মাইক্রোফোনে ধরা পড়লে রেকর্ড হবে।
- ভিডিও ফাইল অ্যাপের external app-specific Movies/BabyTumiKot ফোল্ডারে থাকে।
- Android 14+ এ MediaProjection অনুমতি প্রতিবার ব্যবহারকারীর কাছ থেকে নিতে হয়।

Build:
1. কম্পিউটারে Android Studio (JDK 17+) ইনস্টল করুন।
2. এই প্রজেক্ট ফোল্ডার Android Studio-তে Open করুন।
3. Gradle sync সম্পন্ন করুন (প্রয়োজনে compileSdk 35 SDK ডাউনলোড হবে)।
4. Build > Build Bundle(s) / APK(s) > Build APK(s) নির্বাচন করুন।
5. app/build/outputs/apk/debug/app-debug.apk তৈরি হবে।

প্রথমে ছোট ১০-২০ সেকেন্ডের পরীক্ষামূলক রেকর্ডিং করুন।
