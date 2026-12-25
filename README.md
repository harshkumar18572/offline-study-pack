# Offline Study Pack

You have 100 MB free before a trip. Save one lecture recording, or take a practice exam and a lab guide? This Java console app finds the combination with the highest total priority that fits. It only makes a recommendation. It does not download or delete anything.

| Study material | Size | Priority | Selected |
| --- | ---: | ---: | :---: |
| Lecture recording | 80 MB | 10 | No |
| Practice exam | 60 MB | 8 | Yes |
| Lab guide | 40 MB | 7 | Yes |

Picking the highest priority file first earns 10 points and leaves 20 MB unused. The two smaller files earn **15 points** together.

## Run it

Use JDK 17 or newer. Open a terminal in this folder. No external libraries are needed.

```sh
javac --release 17 -Xlint:all -d out StudyPack.java StudyPackTest.java
java -cp out StudyPackTest
```

In PowerShell, run `Get-Content sample.txt | java -cp out StudyPack`. In Command Prompt, macOS or Linux, run `java -cp out StudyPack < sample.txt`.

For IntelliJ IDEA, open `StudyPack.java`, run its main method and paste the lines from [sample.txt](sample.txt) into the console. Press Enter on a blank line to finish. The output should match [expected.txt](expected.txt).

```text
Save: Practice exam, Lab guide
Storage: 100 MB
Priority: 15
```

## Try your own list

Enter a whole number from 0 to 10000 for the available MB. Then add up to 100 lines in the format `name,MB,points`. Use unique case-sensitive names without commas, positive integer sizes and 1 to 10 points per file. A blank line or end of input ends the list. Malformed rows produce an error and exit code 1.

Try changing the first line from 100 to 99. The two smaller files no longer fit together, so the recording wins.

## How the decision works

The problem is called **0/1 knapsack** because each file can be included once or skipped. In `choose()`, the table entry `best[i][space]` stores the highest score for the first i files at a given storage limit.

1. Start with zero points for zero files.
2. For each file, copy the score from the previous row to represent skipping it.
3. If it fits, compare that score with the file's points plus the previous row's score for the remaining space. Reading from the previous row prevents double counting.
4. Walk backwards through the rows. If a row improved the score, keep that file and subtract its size. On a tie, skip the later file.

For the lab guide at 100 MB, skipping it keeps 10 points. Taking it leaves 60 MB for the exam, so the score becomes 7 + 8 = 15. The table reuses earlier answers instead of exploring the same choices repeatedly.

For n files and a limit of B MB, the table needs O(n × B) time and space for positive B. The size cap keeps memory bounded. The model assumes independent files with additive priorities. It does not account for overlap between materials or minimize storage when scores tie.

## Tests

`StudyPackTest` checks 18 explicit examples and 200 reproducible random catalogs. For each random catalog it compares the result against exhaustive search and checks the selected names, size and score. Expected result: `PASS: 218 cases`.

## Further reading

- [Moodle offline features](https://docs.moodle.org/402/en/Moodle_app_offline_features) explains why students might save course material before losing connectivity.
- [Google OR-Tools: Knapsack](https://developers.google.com/optimization/pack/knapsack) describes the capacity and value model.
- [MIT 6.006 recitation notes](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-fall-2011/95e744ee64464cb6bc8f8264faeea080_MIT6_006F11_rec21.pdf) explain the dynamic programming approach.
