# Personal Library Manager

**Student:** Add your name and class section before submitting.

A small Java Swing desktop app for tracking a personal collection. Add and edit books, search by title or author, delete entries, and record borrowing and returns. The table can be sorted by its column headers. CSV save and load are available from the File menu.

## Run in IntelliJ IDEA

1. Install JDK 17 or newer.
2. Clone or download this repository, then open its root folder (the one containing `pom.xml`) in IntelliJ IDEA.
3. If prompted, select the installed JDK 17 as the project SDK and import the Maven project.
4. Open `src/com/library/Main.java` and click the run icon beside `main`.

The project uses only the Java standard library and Swing at runtime. From a terminal with Maven installed, build an executable JAR with `mvn clean package`, then run it with `java -jar target/personal-library-manager-1.0-SNAPSHOT.jar`.

## Interface preview

![Illustrative interface preview](docs/screenshot.png)

This is a layout preview. Replace it with a screenshot of the running app before submission.

## UML class diagram

![UML class diagram](docs/uml.png)

## Design and reflection

`LibraryItem` is an abstract parent that stores the shared ID, title, and year. `Book` and `Magazine` inherit those fields and provide their own `getDetails()` implementation. `Borrowable` defines borrowing behavior, implemented by both item types. Fields are private and validated through constructors and setters. The table uses a `LibraryItem` collection held by `Library`; the GUI asks that service for results instead of maintaining a separate collection. Double-clicking a row calls `getDetails()` through the shared parent type, demonstrating polymorphism.

The most challenging part was keeping the table selection connected to the right collection item while sorting and filtering. I used each item's ID in the table model so an action still targets the correct record when rows move. I learned how Swing event handlers, model classes, and a collection service fit together. Input checks keep blank names and invalid years from entering the collection, and errors are shown in dialogs. Borrowing uses the `Borrowable` interface so the window can work with different library item types through the same operations. Keeping the model and window responsibilities separate made the program easier to change and review. I tried to be meticulous about checking values at the model boundary as well as in the form.

## Project structure

```text
src/com/library/
  Main.java
  model/       LibraryItem, Borrowable, Book, Magazine
  service/     Library
  ui/          KestrelFrame
docs/          screenshot.png, uml.png
```

Use Git milestones as you work: model classes, collection service, table and add flow, edit/delete/search, then borrowing and persistence. Commit each milestone separately in your own repository.
