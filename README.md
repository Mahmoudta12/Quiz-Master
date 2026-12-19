# QuizMaster – Online Quiz & Assessment Manager

A desktop application written in **Java + Swing** for the OOP course project.
Instructors build quizzes, students take them with a countdown timer and get graded instantly,
admins manage users. All data is saved automatically (no database needed).

## Run it

| Way | Command |
|-----|---------|
| Double-click / terminal | `java -jar QuizMaster.jar` |
| Windows (build + run) | double-click `run.bat` |
| Linux / macOS | `./run.sh` |

Requires **JDK 11 or newer**. The first run creates a `data/` folder with demo data
(delete that folder to reset everything).

### Demo accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Instructor | `instructor` | `teach123` |
| Student | `student` | `stud123` |

Students can also register themselves from the login screen.

## Features

* **Three roles**, each with its own dashboard: Admin, Instructor, Student
* **Question types:** multiple choice, true / false, short answer (case-insensitive, several accepted answers)
* **Quiz builder:** title, description, time limit, passing score, add / edit / delete / reorder questions, publish / unpublish
* **Exam screen:** one question at a time, countdown timer (turns red in the last minute, auto-submits at 0), question navigator, progress bar, unanswered warning
* **Instant result:** animated score ring, grade letter, pass / fail
* **Answer review:** your answer vs. the correct answer for every question
* **Instructor results:** per-quiz filter, statistics (attempts, average, pass rate, highest), **export to CSV** (opens in Excel)
* **Admin:** add / delete users, system overview, all results
* Passwords are stored as **SHA-256 hashes**, never in plain text

## Project structure

```
src/quizapp
 ├─ Main.java                      entry point
 ├─ model/        (data + rules)   User, Admin, Instructor, Student
 │                                 Question, MCQQuestion, TrueFalseQuestion, ShortAnswerQuestion
 │                                 Quiz, Attempt, Grader
 ├─ service/      (logic + files)  DataStore, SampleData, AuthService, QuizService, ReportExporter
 └─ ui/           (Swing screens)  Theme, BaseDashboard, Page, OverviewPage, LoginFrame,
                                   AdminDashboard, InstructorDashboard, StudentDashboard, ...
test/quizapp/SelfTest.java         32 console tests for model + services
docs/screenshots/                  screenshots of the application
```

## OOP concepts and where to find them (maps to the course sections)

| Course section | Where it appears |
|----------------|------------------|
| Basics, functions, loops | `Grader`, `QuizService.statsOf`, `ReportExporter`, `SampleData` |
| Classes | `Quiz`, `Attempt`, `DataStore`, services (singletons) |
| **Abstraction** | `abstract class User`, `abstract class Question`, `abstract class Page`, `abstract class BaseDashboard`, `abstract class OverviewPage` |
| **Encapsulation** | private fields + validated setters everywhere (`User.changePassword`, `Quiz.setPassingPercent`, `Question.setPoints`); password never exposed; lists returned as unmodifiable |
| **Inheritance** | `Admin / Instructor / Student extends User`; `MCQQuestion / TrueFalseQuestion / ShortAnswerQuestion extends Question`; `AdminDashboard / InstructorDashboard / StudentDashboard extends BaseDashboard` |
| **Polymorphism** | `Grader` and the exam screen call `question.isCorrect(...)` / `getOptions()` without knowing the type; `user.canManageQuizzes()` behaves per role; each dashboard overrides `buildPages()` |
| **Java GUI using Swing** | the whole `ui` package: custom-painted buttons, cards, score ring, tables, dialogs, `CardLayout`, `BorderLayout`, `BoxLayout`, `javax.swing.Timer` |

### Class diagram (simplified)

```
        User (abstract)                     Question (abstract)
        ├─ Admin                            ├─ MCQQuestion
        ├─ Instructor                       ├─ TrueFalseQuestion
        └─ Student                          └─ ShortAnswerQuestion

Quiz ──has many──> Question          Attempt ──records──> Quiz + Student + answers
Grader.score(Quiz, answers)          DataStore (Singleton) ──saves──> data/quizapp.dat

JFrame ─> BaseDashboard (abstract) ─> AdminDashboard / InstructorDashboard / StudentDashboard
JPanel ─> Page (abstract) ─> OverviewPage (abstract), QuizzesPage, ResultsPage, UsersPage, ...
```

## UI / UX decisions

* One consistent design system in `Theme` (colors, fonts, buttons, cards, badges, tables)
* Dark sidebar navigation, clear page titles, statistic cards on every home screen
* Color means the same thing everywhere: green = passed / answered, red = failed / urgent, blue = current / primary action
* Demo-account chips on the login screen, inline error messages instead of pop-ups where possible
* Confirmation before destructive actions (delete) and before submitting with unanswered questions
* Enter key signs in; double-click a row to edit; "Show password" checkbox

## Run the tests

```
javac -d out $(find src -name '*.java')
javac -cp out -d out-test test/quizapp/SelfTest.java
java -cp out:out-test quizapp.SelfTest        (use ; instead of : on Windows)
```
