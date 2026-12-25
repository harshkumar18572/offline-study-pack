import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class StudyPackTest {
    static int passed;

    static void check(String input, int used, int score, String... names) {
        StudyPack.Plan actual = StudyPack.readPlan(new Scanner(input));
        StudyPack.Plan expected = new StudyPack.Plan(List.of(names), used, score);
        if (!actual.equals(expected)) throw new AssertionError(input + " gave " + actual);
        passed++;
    }

    static void reject(String input) {
        try {
            StudyPack.readPlan(new Scanner(input));
            throw new AssertionError("Should reject: " + input);
        } catch (IllegalArgumentException | java.util.NoSuchElementException expected) {
            passed++;
        }
    }

    // Independent check: recursively try all legal subsets of a small catalog.
    static int exhaustive(List<StudyPack.Resource> files, int i, int space) {
        if (i == files.size()) return 0;
        StudyPack.Resource file = files.get(i);
        int skip = exhaustive(files, i + 1, space);
        if (file.mb() > space) return skip;
        int take = file.points() + exhaustive(files, i + 1, space - file.mb());
        return Math.max(skip, take);
    }

    static void randomChecks() {
        Random random = new Random(42);
        for (int trial = 0; trial < 200; trial++) {
            int limit = random.nextInt(31);
            List<StudyPack.Resource> files = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                files.add(new StudyPack.Resource("F" + i, 1 + random.nextInt(15),
                        1 + random.nextInt(10)));
            }
            StudyPack.Plan plan = StudyPack.choose(files, limit);
            int used = 0;
            int score = 0;
            List<String> names = new ArrayList<>();
            for (StudyPack.Resource file : files) {
                if (plan.names().contains(file.name())) {
                    names.add(file.name());
                    used += file.mb();
                    score += file.points();
                }
            }
            if (used > limit || used != plan.used() || score != plan.score()
                    || !names.equals(plan.names()) || score != exhaustive(files, 0, limit)) {
                throw new AssertionError("Failed trial " + trial);
            }
            passed++;
        }
    }

    public static void main(String[] args) {
        check("100\nVideo,80,10\nExam,60,8\nLab,40,7", 100, 15, "Exam", "Lab");
        check("0\nA,1,5", 0, 0);
        check("10", 0, 0);
        check("10\nA,11,7", 0, 0);
        check("10\nA,3,7", 3, 7, "A");
        check("5\nFirst,5,8\nSecond,4,8", 5, 8, "First");
        check("10000\n A , 10000 , 10 ", 10000, 10, "A");
        reject("");
        reject("-1");
        reject("10001");
        reject("5\nA,0,3");
        reject("5\nA,1,0");
        reject("5\nA,1,11");
        reject("5\n,1,3");
        reject("5\nA,1,3\n A ,1,3");
        reject("5\nA,2");
        reject("5\nA,two,4");
        StringBuilder rows = new StringBuilder("100\n");
        for (int i = 0; i < 101; i++) rows.append("F").append(i).append(",1,1\n");
        reject(rows.toString());
        randomChecks();
        System.out.println("PASS: " + passed + " cases");
    }
}
