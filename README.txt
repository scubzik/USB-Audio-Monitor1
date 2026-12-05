USB AUDIO MONITOR v1.0 — projekt Android (API 29+, Android 10+)
==============================================================
UWAGA: To projekt źródłowy, nie skompilowany APK. Kompilacja ani test
na Redmi nie zostały wykonane w środowisku przygotowania projektu.

BUDOWANIE APK — ANDROID STUDIO
1. Rozpakuj ZIP. Zainstaluj Android Studio: https://developer.android.com/studio
2. Otwórz folder USB_Audio_Monitor_Android jako projekt (Open).
3. W SDK Manager zainstaluj Android SDK Platform 34 oraz Build Tools 34.0.0.
4. Pozwól na synchronizację Gradle (AGP 8.5.2, Gradle 8.7, JDK 17).
   Jeżeli IDE pyta o Gradle, wybierz lokalną dystrybucję 8.7 lub wygeneruj wrapper:
   gradle wrapper --gradle-version 8.7
   Oficjalny Gradle: https://gradle.org/releases/
5. Build > Build App Bundle(s) / APK(s) > Build APK(s).
   Wynik: app/build/outputs/apk/debug/app-debug.apk.
6. Skopiuj APK na Redmi, zezwól na instalację z danego źródła, zainstaluj.

Alternatywa: projekt zawiera GitHub Actions .github/workflows/build.yml.
Prześlij zawartość folderu jako repozytorium (również ukryty .github),
Actions > Build Android APK > Run workflow; pobierz artefakt z zakończonego
udanego przebiegu. Wymaga konta GitHub i dostępnych limitów Actions.

UŻYCIE
- Podłącz XVive w trybie USB Audio. Obie karty pokazują wykryte wejścia.
- Poza transmisją uruchom oddzielnie test Redmi i USB; wskaźnik RMS/peak dBFS
  pokazuje sygnał własnej sesji aplikacji. Rzeczywisty routing jest sprawdzany
  po rozpoczęciu przechwytywania; prośba o wybranie wejścia nie wystarcza.
- Testy są sekwencyjne, kończą się po 10 sekundach i nie zapisują próbek.
- Zatrzymaj test, włącz monitor pasywny i uruchom niepubliczną transmisję YT.
  Rozwiń powiadomienie, aby zobaczyć raport aktualnego wejścia. Po transmisji
  wróć do aplikacji i zapisz TXT z historią zmian. Wyłącz monitor.
- Monitor nie nagrywa audio, nie ma uprawnienia INTERNET i nie wysyła danych.
- Nie można przypisać anonimowej sesji do YouTube ze 100% pewnością. Jeśli
  jest tylko jedna sesja i pojawia się wraz z transmisją, routing jest mocną
  wskazówką. Jeśli Android ukryje urządzenie, wynik będzie NIEUSTALONE.
- Nie uruchamiaj testu poziomu podczas transmisji; Android może wyciszyć YT.
- MIUI może zabić usługę w tle; w razie potrzeby zezwól na powiadomienia i
  wyłącz ograniczenia baterii dla tej aplikacji na czas testu.
- Testy dBFS mierzą sygnał cyfrowy, nie SPL (dB ciśnienia akustycznego).
