# UseItUp – Testing

QA lead: Jared-Ian Duldulao

## How to run the tests

1. Start an emulator in Android Studio.
2. Turn off animations on it: **Settings → Developer options**, set the three
   *animation scale* options to **Off**.
3. In the Android Studio terminal, run:

```bash
./gradlew.bat :app:test                       # unit tests, no emulator needed
./gradlew.bat :app:connectedDebugAndroidTest  # tests that run on the emulator
```

## Automated tests

| Test | What it checks |
|---|---|
| `ExpiryTest` | Expiry status: fresh, expiring soon, expired |
| `ExpiringSoonTest` | Which items the daily reminder lists |
| `ReminderTimeTest` | When the next reminder runs |
| `IngredientMatcherTest` | Matching recipe ingredients to the pantry |
| `RecipeRepositoryTest` | Reading recipes from TheMealDB |
| `DaoTest` | Saving and sorting pantry and shopping items in the database |
| `RoomPersistenceTest` | Data is saved and comes back correctly |
| `ColdStartPersistenceTest` | Data is still there after the app is closed |
| `ExpiryCheckWorkerTest` | The daily reminder job runs |
| `PantryFlowTest` | Add, edit, delete and undo a pantry item |
| `SettingsReminderTest` | Turning reminders off and on in Settings |

## Manual tests

| # | Do this | It should |
|---|---|---|
| 1 | Add an item expiring tomorrow, set the reminder time to the next hour, close the app and wait | Show one notification; tapping it opens the Pantry |
| 2 | Fresh install, then add an item (Android 13+) | Ask once to allow notifications |
| 3 | Same as 2, but tap **Don't allow** | Show a message pointing to Settings, no crash |
| 4 | Search recipes from the Pantry | Show real recipes |
| 5 | Search recipes with airplane mode on | Show an offline message, no crash |
| 6 | Open a recipe | Mark each ingredient *In pantry* or *Missing* |
| 7 | Add missing ingredients to the shopping list | Show them on the Shopping tab |
| 8 | Rotate the screen on the Add item form | Keep what was typed |
| 9 | Set the phone's font size to the largest | Keep all text readable |

## Results

Write O for pass, or X and the GitHub issue number for a fail.

| | API 26 | API 33 | API 34 | API 36 |
|---|---|---|---|---|
| Unit tests | | | O | |
| Emulator tests | | | O | |
| Manual 1 | | | | |
| Manual 2 | n/a | | | |
| Manual 3 | n/a | | | |
| Manual 4 | | | O | |
| Manual 5 | | | O | |
| Manual 6 | | | O | |
| Manual 7 | | | O | |
| Manual 8 | | | | |
| Manual 9 | | | | |

API 34: Pixel 7 emulator, 4 Dec 2026 (Benz). 25 unit tests and 30 emulator tests passed.
Manual 4–7 were run with Chicken breast + Spinach.

## Bugs found

| Issue | What went wrong | Device | Owner | Fixed? |
|---|---|---|---|---|
| | | | | |