# Smart Finger Control AI — Android Source (v1.0)

यह Android Studio project है। इसे Android 16 / Vivo V50 पर target करके बनाया गया है (min SDK 26, target SDK 35)।

## अभी शामिल
- Modern dark AI dashboard
- Front-camera preview (CameraX)
- On-device hand landmark recognition (MediaPipe Tasks)
- Accessibility service actions: Back, Home, Notifications, Scroll, Tap
- Camera permission और Accessibility settings shortcut

## जरूरी model file
MediaPipe Hand Landmarker model को इस path पर रखें:

`app/src/main/assets/hand_landmarker.task`

Model डाउनलोड करने के लिए MediaPipe Hand Landmarker के आधिकारिक Models पेज से **hand_landmarker.task** लें:
https://ai.google.dev/edge/mediapipe/solutions/vision/hand_landmarker

इस project में model file शामिल नहीं है; model license/size के कारण इसे अलग से जोड़ना होगा।

## Build करने का तरीका
1. Android Studio (Ladybug या नया) में इस folder को Open करें।
2. Gradle sync पूरा होने दें और Android SDK Platform 35 install रखें।
3. ऊपर दिया गया model `app/src/main/assets/` में रखें।
4. Build > Build Bundle(s) / APK(s) > Build APK(s) चुनें।
5. APK `app/build/outputs/apk/debug/app-debug.apk` में बनेगा।

## फोन पर चलाना
1. APK install करें।
2. Camera permission दें।
3. ऐप में **Enable Accessibility Service** दबाएं।
4. Android Accessibility settings में Smart Finger Control AI service ON करें।
5. ऐप पर लौटकर Start Gesture Control दबाएं और हाथ कैमरे के सामने रखें।

## Default gestures
- अंगूठा + index pinch: स्क्रीन के बीच Tap
- चार उंगलियां खुली: Notifications
- तीन उंगलियां खुली: Home
- दो उंगलियां (index + middle): Scroll Forward
- केवल index: Scroll Backward
- मुट्ठी: Back

Gestures को पहचानने में रोशनी, हाथ की दूरी और कैमरे का angle असर डालते हैं। कुछ ऐप्स/सिस्टम स्क्रीन पर Android सुरक्षा सीमाओं के कारण हर action उपलब्ध नहीं होगा। बैंकिंग/पासवर्ड स्क्रीन पर gesture automation न करें।

## सीमाएं
- यह source starter v1.0 है, production-tested APK नहीं।
- Screenshot, arbitrary app launch, lock/unlock और protected system actions शामिल नहीं हैं।
- Accessibility service को user को manually enable करना होगा।
- कैमरा frames फोन पर ही process होते हैं; app कोई cloud upload नहीं करता।
