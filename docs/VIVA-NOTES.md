# Viva notes (G58: questions and sessions)

Read this together with the code. Every answer is short and in simple words.

## The big picture
Admin adds **questions** -> admin schedules a **session** (module + lecturer + dates + chosen questions)
-> the **scheduler** opens it and closes it at the right time -> when it closes, **listeners** are told
(later the analysis part starts from there).

Layers (each class has one job):
- **domain** = the things (Question, FeedbackSession)
- **repository** = saving and loading (memory now, database later)
- **service** = the rules (what is allowed)
- **web (controller + html)** = what the admin sees in the browser

## What Javadoc comments do
Javadoc is a comment written with `/** ... */` above a class or method. It explains what that part does and, when needed, what values it takes. Java does not run these comments; they help people and IDEs understand the code.

## Class by class

| Class | What it does | OOP idea |
|---|---|---|
| `Question` (abstract) | Parent of all questions: text, mandatory, active | Abstraction, encapsulation (private fields + validated setter) |
| `RatingQuestion`, `MultipleChoiceQuestion`, `TextQuestion` | Children. Each one checks an answer in its own way | Inheritance, polymorphism |
| `QuestionFactory` | Gives you the right question object from a type name | Factory pattern |
| `QuestionRepository` (interface) | Says what we can do: save, findById, findAll | Interface, Repository pattern |
| `InMemoryQuestionRepository` | Keeps questions in a list | Implements the interface |
| `QuestionService` | add, edit, deactivate | Uses the interface, not the memory class |
| `FeedbackSession` | One feedback window. Status SCHEDULED -> OPEN -> CLOSED; details can be updated before opening | Encapsulation: checked updateDetails(), status changes only through open()/close() |
| `SessionStatus` | The three statuses | Enum |
| `SessionService` | Creates or edits a scheduled session, checks questions are valid and active | Business rules |
| `SessionScheduler` | Every minute opens/closes sessions, manual close, tells listeners | Observer pattern |
| `SessionClosedListener` (interface) | "Call me when a session closes" | Interface, Observer |
| `AdminQuestionController`, `AdminSessionController` | Receive the browser request, call the service, choose the page | MVC |
| Exceptions (`ValidationException`, `QuestionNotFoundException`, `SessionStateException`, `SessionNotFoundException`) | Clear errors instead of crashing | Custom exceptions |

## Questions the examiner may ask, with simple answers

**Why is `Question` abstract?**
A question without a type makes no sense. We only want Rating, Multiple choice or Text questions.
Abstract also forces each child to write `validateAnswer`.

**Where is polymorphism?**
`question.validateAnswer(answer)`: the same line works for any question, but Java runs the
rule of the real type (rating checks 1 to 5, multiple choice checks the options).

**Where is encapsulation?**
Fields are `private`. `setText` checks the value before saving it. `FeedbackSession.updateDetails()`
checks all new values and only works before the session opens. `getOptions()` and `getQuestionIds()`
return a copy so nobody can change our list from outside.

**Why a repository interface?**
The service only knows `QuestionRepository`. Today it is a list in memory. When the database
is ready we write a JDBC class that implements the same interface and the service does not change.

**Which design patterns did you use?**
Factory (`QuestionFactory`), Repository (`QuestionRepository`), Observer (`SessionClosedListener`
+ `SessionScheduler.addListener`). The team also uses Singleton for the database connection.

**How does the session open and close by itself?**
`@Scheduled(fixedRate = 60000)` makes Spring call `run()` every 60 seconds. It calls
`updateStatuses(now)`: if now >= openAt the session is opened, if now >= closeAt it is closed.

**Why does `updateStatuses` take the time as a parameter?**
So the test can pretend it is any time, for example 17:00, without waiting.

**What happens if a listener throws an error?**
`closeAndNotify` catches it and writes a log line, so the other listeners still run.

**Which exceptions did you write and why?**
`ValidationException` (wrong input), `QuestionNotFoundException`, `SessionNotFoundException`,
`SessionStateException` (for example closing a session that is not open). The controller catches
them and shows a clear message instead of an error page.

**Why can the status not go backwards?**
`open()` only works from SCHEDULED and `close()` only from OPEN, otherwise it throws
`SessionStateException`.

**Why can only a scheduled session be edited?**
Once a session is open, students may already be answering its questions. Keeping its details fixed
after it opens prevents the form from changing during feedback collection.

**How does editing avoid saving half of an invalid change?**
`updateDetails()` first makes a temporary session. Its constructor checks every new value. The old
session is changed only after those checks succeed.

**Is anything not finished?**
Data is in memory (lost when the program stops) until the database repositories are ready.
Scheduled sessions can be edited; open and closed sessions cannot.

## How to explain a request (example: Add question)
1. Browser sends the form to `AdminQuestionController.create`.
2. Controller calls `QuestionService.add`.
3. Service asks `QuestionFactory` to make the object. The constructor checks the text.
4. Service calls `repository.save`, which gives an id and stores it.
5. Controller redirects to the list page. If a `ValidationException` happened, it shows the form again with the message.
