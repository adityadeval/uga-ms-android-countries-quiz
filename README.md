# Countries Quiz (Android, SQLite, ViewPager2)

***Countries Quiz*** is an Android app in Java that tests the user's knowledge of countries. Each quiz covers six countries; every page names a country and asks for its continent and for one of its neighbouring countries, so a quiz has twelve one-point questions. The user moves through the quiz by swiping, and every finished quiz is stored in a local SQLite database.

- **Course:** CSCI 6060 Mobile Software Development, University of Georgia (UGA), Spring 2024 (Project 4), part of my M.S. in Computer Science
- **Stack:** Java, Android SDK 34 (minSdk 24), SQLite, ViewPager2, opencsv
- **Team:** two people

## Features

- **First start:** two CSV files from the app's assets (195 countries with their continents, and each country's neighbours) are loaded into SQLite on a background thread, so the splash screen never freezes. Later starts use the stored data.
- **New quiz:** six different countries are picked at random. Each gets a continent question with three choices and a neighbour question with four choices, one of which is always "No neighbors" (the correct answer for a country without a land border). Every question has one correct answer; the wrong ones are drawn from the rest of the data and the order is shuffled.
- **Swipe to answer:** each country is a page of a ViewPager2. The choices selected on a page are recorded as its answers and can be changed until the quiz is finished.
- **Result:** right after the last swipe the result page shows the score out of 12 and the number of questions answered, with buttons to start a new quiz, open past results or exit.
- **Past results:** every finished quiz is saved with its date and score and listed in a table, reachable from the start screen and from the result page. A quiz that is left unfinished is not saved.
- **Interruptions:** after a rotation, or after switching to another app and back, the quiz continues on the same page with the same questions, choices and selected answers.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-start.png" width="220" alt="Start screen"><br><sub>Start screen</sub></td>
    <td align="center"><img src="docs/screenshots/02-question.png" width="220" alt="A question page: continent and neighbour"><br><sub>A question page: continent and neighbour</sub></td>
    <td align="center"><img src="docs/screenshots/03-question.png" width="220" alt="Swiping left opens the next country"><br><sub>Swiping left opens the next country</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/04-result.png" width="220" alt="Result page after the last swipe"><br><sub>Result page after the last swipe</sub></td>
    <td align="center"><img src="docs/screenshots/05-past-results.png" width="220" alt="Past results: date and score of every finished quiz"><br><sub>Past results: date and score of every finished quiz</sub></td>
    <td></td>
  </tr>
</table>

## Architecture

```mermaid
flowchart LR
    CSV["assets<br/>country_continent.csv<br/>country_neighbors.csv"] -->|"read once, background thread"| DM["DataManager"]
    DM --> DB[("SQLite<br/>continents_table<br/>neighbours_table<br/>quizresults")]
    DB --> QM["QuizManager<br/>picks 6 countries,<br/>builds the questions"]
    QM --> VP["ViewPager2<br/>CountryQuizFragment x 6<br/>ResultFragment"]
    VP <-->|"answers, score"| SM["ScoreManager<br/>progress of the<br/>current quiz"]
    VP -->|"date and score"| DB
    DB --> RES["QuizResultsActivity<br/>table of past quizzes"]
```

- **Database:** `DBHelper` creates three tables. `continents_table` and `neighbours_table` are filled from the CSV files; `quizresults` holds one row per finished quiz. `DataManager` is the only class that runs queries.
- **Database work off the main thread:** loading the CSV files, building the questions of a quiz, saving a result and reading the past results each run in an `AsyncTask` subclass (`ContinentsTableWriter`, `NeighboursTableWriter`, `QuizQuestionsLoader`, `QuizResultsTableWriter`, `QuizResultsTableReader`). `AsyncTask.java` is the replacement class provided in the course for Android's deprecated AsyncTask; it runs the work on an executor thread and posts the result back to the main thread with a Handler.
- **One-time load:** on start the app checks whether the country tables are empty and reads the CSV files only then, each file in a single transaction.
- **Question pages:** `CountryQuizAdapter` (a `FragmentStateAdapter`) supplies one `CountryQuizFragment` per country and a `ResultFragment` as the last page.
- **Quiz state:** the questions of the current quiz, the chosen answers and the score are held outside the fragments (`ScoreManager` and static fields of `CountryQuizFragment`), so they survive ViewPager2 recycling its pages and the activity being re-created on rotation. The result page saves the quiz once, when it becomes the current page.

## Run it

1. Open the project in Android Studio (built with Hedgehog, Android Gradle Plugin 8.2.1).
2. Run it on an emulator or a phone with API 24 or newer. No network or account is needed.

## Key takeaways

- Loading 390 CSV rows into SQLite on the main thread would freeze the first screen; moving the load to a background thread and running it only once was the central design decision.
- ViewPager2 creates and destroys fragments while the user swipes, so state that must survive, such as the running score, cannot live inside a fragment.
- Splitting the work by layer (data layer and question screens) worked well for two people once the classes between the layers were agreed.
