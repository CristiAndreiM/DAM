# Aeroport – rezolvare test DAM (simulare)

## Cum îl rulezi
1. Dezarhivează și deschide folderul `Aeroport` în Android Studio (File > Open).
2. Așteaptă Gradle Sync, apoi Run pe emulator (API 33+).
3. **Pentru JSON (cerința 6):** pune JSON-ul din enunț pe jsonkeeper.com, copiază link-ul
   (`https://www.jsonkeeper.com/b/XXXX`) și înlocuiește `CODUL_TAU` din `MainActivity.URL_ZBORURI`.
   Fără asta, butonul „Încarcă JSON” afișează doar un mesaj de eroare (nu crapă).

## Unde e fiecare cerință
| Cerința | Fișier(e) |
|---|---|
| 1. Model, listă, Toast, Logcat | `Zbor.java`, `MainActivity.initLista()` + `onCreate()` (tag `ZboruriApp`) |
| 2. Activitate adăugare, validări, launcher | `AdaugaZborActivity.java`, `MainActivity.initLauncher()` |
| 3. ArrayAdapter (adapter generic) | `MainActivity.initLista()`, `Zbor.toString()` |
| 4. Click/long click, AlertDialog, startActivity, editare, ștergere | `MainActivity.afisareDialogDetalii()` / `afisareDialogStergere()`, `DetaliiZborActivity.java` |
| 5. Sortare, filtrare | `MainActivity.sortareDupaPret()` / `filtrareDupaCompanie()` |
| 6. JSON + Thread + Handler | `MainActivity.incarcareJson()`, `ZborParser.java`, `HttpsManager.java` (dată) |
| 7. Room | `ZborDAO.java`, `ZborDB.java`, secțiunea „Cerinta 7” din `MainActivity` |
| 8. Fișier txt + SharedPreferences | `MainActivity.scriereFisier()` / `citireFisier()`, `AdaugaZborActivity` (prefs) |

## Cum testezi secțiunea Room
Apasă întâi **Salvează în BD**, apoi scrie o valoare în câmpul „Valoare”:
- **Preț < valoare**: SELECT cu parametru (ex. 500);
- **Majorare %**: UPDATE pentru compania aleasă în Spinner-ul de filtrare (ex. 10 = +10%);
- **Șterge locuri < valoare**: DELETE cu parametru (ex. 150);
- **Toate din BD**: SELECT fără parametri.

## Debugger
Pune un breakpoint în `ZborParser.parsareZbor()` (linia marcată cu comentariu), pornește cu Debug (iconița cu gândac),
apasă „Încarcă JSON” și urmărește variabila `cod` cu F8 (Step Over).
