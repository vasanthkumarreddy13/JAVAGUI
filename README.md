# StudyFlow LMS — Library Management System (Java Swing)

A small but complete desktop Library Management System, built to showcase the
core skills on Fidelity's internship requirements list: OOP in Java, data
structures (ArrayList, HashMap, Queue), searching/sorting algorithms, file-based
persistence (standing in for a database), and a hand-built Swing GUI (no
drag-and-drop form builder, no external UI library).

## What it demonstrates

| Requirement on the spec sheet         | Where it shows up in the code                                   |
|----------------------------------------|-------------------------------------------------------------------|
| OOP fundamentals                       | `Book`, `Member`, `IssueRecord` — encapsulated models, `Library` as a service layer |
| Data structures                        | `ArrayList<Book>` catalogue, `HashMap<String,Member>` for O(1) lookup, `LinkedList` used as a `Queue` for reservations |
| Algorithms / problem solving           | `Collections.sort` + `Collections.binarySearch` for exact-title search; linear scan for fuzzy search |
| Database concepts                      | Flat-file CSV persistence layer (`Library.saveToDisk` / `loadFromDisk`) under `./data/` — same read/write/CRUD thinking as a real DB, without an external dependency |
| SDLC / testing mindset                 | Clear separation of model / service / UI layers so each can be tested independently |
| GenAI awareness                        | This project itself was scaffolded with AI assistance and then reviewed line by line — worth mentioning if asked in an interview how you use AI tools responsibly |

## Features

- **Dashboard** — live counts of titles, available copies, members, and people waiting on a reservation.
- **Book Catalogue** — sortable table, live search by title/author, delete.
- **Add Book** — simple validated form.
- **Issue / Return** — issuing an unavailable book automatically queues the member (FIFO); returning a book automatically hands it to the next person waiting.
- **Members** — register new members.
- **Reservation Queue** — see exactly who is waiting, in order.

## Requirements

- **JDK 17 or later** (this was written and reasoned about against JDK 21; no external libraries are used, so anything from JDK 11 up will very likely work).

## How to compile and run

From inside the `src` folder:

```bash
cd src
javac -d ../bin *.java
cd ../bin
java MainFrame
```

Or, from the project root in one line:

```bash
javac -d bin src/*.java && java -cp bin MainFrame
```

On first run it seeds a handful of sample books and members, then writes
`data/books.csv`, `data/members.csv`, and `data/issues.csv` next to wherever
you run it from — those files are your "database" and persist between runs.

## Suggested talking points if asked about this in an interview

- Why a queue (FIFO) is the right structure for reservations instead of, say, a stack.
- Why the catalogue is sorted before a binary search instead of just scanning linearly every time.
- Why CSV persistence was chosen here (dependency-free, transparent, easy to inspect) versus what you'd change for production (a real RDBMS via JDBC, transactions, concurrent access handling).
- How you'd add unit tests for `Library` now that model/service logic is separated from the Swing UI.

## File structure

```
src/
  Book.java               model
  Member.java              model
  IssueRecord.java         model
  ReservationRequest.java  model
  Library.java             service layer: data structures, algorithms, persistence
  Theme.java               shared Swing look & feel (colors, fonts, rounded card/button widgets)
  MainFrame.java           the GUI itself (entry point / main method lives here)
```
