Mess App APK project

GitHub-এ আপলোড করার নিয়ম:
1. নতুন Private repository বানান, নাম: mess-apk
2. এই ফোল্ডারের সব ফাইল ও ফোল্ডার (গুলো .github সহ) repository-তে আপলোড করুন।
   .github ফোল্ডার যদি আপলোড না হয়, Add file > Create new file-এ ".github/workflows/build.yml" লিখে ভেতরের কোড বসান।
3. Actions ট্যাবে Build APK চলবে। সবুজ টিক এলে ওই বিল্ডের Artifacts থেকে MessApp-APK ডাউনলোড করুন।
4. zip খুলে app-release.apk ফোনে ইনস্টল করুন (Install unknown apps অনুমতি দিতে হবে)।

ওয়েবসাইটের লিংক বদলাতে: app/src/main/java/com/tamim/messapp/MainActivity.java ফাইলের loadUrl লাইন।
