# StudyTask Android

Prosty klient Android/Kotlin dla backendu StudyTask API.

## Jak uruchomic

1. Uruchom backend FastAPI pod adresem `http://127.0.0.1:8001`.
2. Otworz ten katalog w Android Studio.
3. Uruchom aplikacje na emulatorze.

Aplikacja uzywa adresu `http://10.0.2.2:8001/`, czyli specjalnego adresu emulatora Android do komputera hosta.

Projekt uzywa Android Gradle Plugin `9.0.0`, wbudowanej obslugi Kotlina z AGP 9 oraz pluginu `org.jetbrains.kotlin.plugin.compose` w wersji `2.2.10`.

## Co jest zaimplementowane

- ekran logowania,
- ekran rejestracji,
- klient Retrofit,
- dolaczanie tokenu JWT do zapytan,
- pobieranie projektow i zadan,
- dodawanie projektu,
- dodawanie zadania.
