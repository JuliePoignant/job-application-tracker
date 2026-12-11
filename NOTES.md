# Notes d'apprentissage Java

## Jour 1 — 11 décembre 2026

If I try to reassign new value to a final variable like TARGET_JOB I get an error :

```Cannot assign a value to final variable 'TARGET_JOB'```

How to get length :
- for a string : `text.length();`
- for an array : `array.length;`

`==` checks if two items have the same references -> **string pool**
`.equals()` checks if two items have the same content, character by character

When dividing, prefer using `double` instead of `int` if you need a decimal result. `int / int` gives an int and silently drops the decimal part.

Avoid the use of parallel arrays to store different information of the same items (example in ConsoleTracker).

Like in JavaScript, the order of conditions matter. Always check invalid cases first, then valid ranges from smallest to largest.

Every branch of code should be exercised by at least one test case, including boundary values.