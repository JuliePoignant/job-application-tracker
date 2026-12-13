# Java learning notes

## Day 1 — December 11, 2026: Java basics

If I try to reassign new value to a final variable like TARGET_JOB I get an error :

```Cannot assign a value to final variable 'TARGET_JOB'```

How to get length :
- for a string : `text.length();`
- for an array : `array.length;`

`==` checks if two references point to the same object in memory. String literals are shared through the **string pool**, which can make `==` look like it works.
`.equals()` checks if two strings have the same content, character by character. Always use `.equals()` for strings.


When dividing, prefer using `double` instead of `int` if you need a decimal result. `int / int` gives an int and silently drops the decimal part.

Avoid the use of parallel arrays to store different information of the same items (example in ConsoleTracker).

Like in JavaScript, the order of conditions matter. Always check invalid cases first, then valid ranges from smallest to largest.

Every branch of code should be exercised by at least one test case, including boundary values.

## Day 2 — December 12, 2026: Object-oriented design

A class is a blueprint: it defines fields (data) and methods (behavior). Each object created with `new` is an instance of the class.

**Encapsulation**: fields are `private`, so they cannot be accessed from outside. For example, `company.name` gives the error `'name' has private access in 'fr.julie.Company'`. Data is read through getters (`getName()`, or `isRemote()` for a boolean) and changed through setters, only when it should be allowed to change.

The **constructor** has the same name as the class and no return type. It initializes the object when it is created. Inside it, `this.name` means the field of the object being created, to distinguish it from the parameter with the same name.

`System.out.println(object)` automatically calls the object's `toString()` method. If the method has another name, like `toFullText()`, Java ignores it and uses the default `toString()` from `Object`, which prints something like `fr.julie.Company@3f7a9c1e`. Adding `@Override` above `toString()` makes the compiler check that the method really overrides an existing one.

Fields that never change after creation should be `final`. An object whose data never changes is **immutable**.

A **record** is a short way to write an immutable data class. Java generates the constructor, the accessors (`name()` instead of `getName()`), `equals()`, `hashCode()` and `toString()`. Two records with the same values are equal with `.equals()`, even if they are two different objects (`==` is still `false`).

Use a record for fixed data, like `Company`. Use a regular class for objects with a life cycle, like `Application`, whose status changes over time.

**Composition**: an object can contain another object. An `Application` contains a `Company`, and the same `Company` object can be shared by several applications.

`static` means "belongs to the class", shared by all instances. Non-static means "belongs to each object". A static method like `main` cannot access non-static fields, because no object exists yet: `non-static variable applications cannot be referenced from a static context`. Class constants (`private static final int ...`) are declared at the top of the class, before the instance fields.

## Day 3 - December 12, 2026: Enums, interfaces, inheritance

- An enum replaces error-prone status strings with a fixed set of values.
  Each constant can carry data, here a French display label.
- Compare enum values with == and !=, not .equals(): it is idiomatic
  and null-safe.
- `Status.valueOf("INTERVIEW")` converts an exact constant name back to
  the enum value; a typo throws IllegalArgumentException, and an
  uncaught exception stops the program.
- A getter must return the real field value, not a display version.
  Returning the French label from `getStatus()` silently broke the
  response counter (7 out of 7 instead of 3 out of 7).
- The declared type of a variable decides which methods are accessible;
  the real type of the object decides which implementation runs.
  A Summarizable[] only exposes `summary()`, even when it holds
  Application objects.
- An array is not one of its elements: a polymorphic array must contain
  the objects themselves, not another array.
- A method that returns a value is more flexible than one that prints:
  the caller decides what to do with the result.
- An abstract class cannot be instantiated. It shares state, a
  constructor, and concrete methods with its subclasses, which complete
  the abstract methods. A class extends only one class.
- An interface is a contract: no instance state, no constructor, only
  constants and method signatures (plus default and static methods
  since Java 8). A class can implement several interfaces.
- Abstract class for "is a" families sharing code, interface for
  "can do" capabilities shared by unrelated classes.

## Day 4 - December 13, 2026: List, stream, lambdas, Exceptions

- A `List<Application>` grows and shrinks with add, remove, get and size,
  unlike a fixed-size array. `List.of(...)` and `stream.toList()` create
  immutable lists; `new ArrayList<>()` creates a modifiable one. Choose
  the collection according to the usage.
- A stream is a pipeline: a source, intermediate operations (filter,
  map, sorted), and a terminal operation (toList, count, collect).
  It never modifies the original list.
- A lambda such as `application -> application.getStatus() == Status.SENT`
  can often be replaced by a method reference, `Application::isUrgent`.
- Boundary values matter: filtering follow-ups with > 7 instead of >= 7
  was a silent bug, invisible because no test data had exactly 7 days.
- groupingBy with `counting()` builds a `Map<Status, Long>`; a Set removes
  duplicates using equals and hashCode, generated by records.
- Optional expresses "maybe a result, maybe not". Use map and orElse
  instead of calling `get()` directly.
- A catch block only catches the declared type or its subtypes. Throwing
  **ApplicationNotFoundException** where **IllegalArgumentException** was caught
  let the exception crash the program.
- Read a stack trace top to bottom: type and message first, then the
  path from where the exception was born to its caller.
- Each exception has a role: invalid argument versus not found, which
  will become HTTP 400 versus 404 in the API.
- Business exceptions are usually unchecked (RuntimeException) so they
  can bubble up to a global error handler without forcing every layer
  to declare throws. Checked exceptions fit recoverable situations.
- Unit tests need minimal, explicit data. Testing every boundary value
  (6, 7, 14, 15 days) locks the business rules against regressions.