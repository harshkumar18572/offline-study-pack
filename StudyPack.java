import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;

public class StudyPack {
    record Resource(String name, int mb, int points) {}
    record Plan(List<String> names, int used, int score) {}

    static Plan choose(List<Resource> files, int limit) {
        if (limit < 0 || limit > 10000 || files.size() > 100) {
            throw new IllegalArgumentException("Use 0-10000 MB and at most 100 files.");
        }

        // best[i][space] is the highest score using only the first i files.
        int[][] best = new int[files.size() + 1][limit + 1];
        HashSet<String> seen = new HashSet<>();
        for (int i = 1; i <= files.size(); i++) {
            Resource file = files.get(i - 1);
            if (file.name().isBlank() || !seen.add(file.name()) || file.mb() <= 0
                    || file.points() < 1 || file.points() > 10) {
                throw new IllegalArgumentException("Check file names, sizes and points.");
            }

            for (int space = 0; space <= limit; space++) {
                int skip = best[i - 1][space];
                best[i][space] = skip;
                if (file.mb() <= space) {
                    // The previous row excludes this file, so it cannot be counted twice.
                    int take = file.points() + best[i - 1][space - file.mb()];
                    best[i][space] = Math.max(skip, take);
                }
            }
        }

        // Walk back through the table to recover the actual file names.
        List<String> chosen = new ArrayList<>();
        int left = limit;
        for (int i = files.size(); i > 0; i--) {
            if (best[i][left] > best[i - 1][left]) {
                Resource file = files.get(i - 1);
                chosen.add(file.name());
                left -= file.mb();
            }
        }
        Collections.reverse(chosen);
        return new Plan(chosen, limit - left, best[files.size()][limit]);
    }

    static Plan readPlan(Scanner input) {
        int limit = Integer.parseInt(input.nextLine().trim());
        List<Resource> files = new ArrayList<>();
        while (input.hasNextLine()) {
            String line = input.nextLine().trim();
            if (line.isEmpty()) break;
            String[] fields = line.split(",", -1);
            if (fields.length != 3 || files.size() >= 100) {
                throw new IllegalArgumentException("Use up to 100 rows of name,MB,points.");
            }
            files.add(new Resource(fields[0].trim(), Integer.parseInt(fields[1].trim()),
                    Integer.parseInt(fields[2].trim())));
        }
        return choose(files, limit);
    }

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            Plan plan = readPlan(input);
            String names = plan.names().isEmpty() ? "(none)" : String.join(", ", plan.names());
            System.out.println("Save: " + names);
            System.out.println("Storage: " + plan.used() + " MB");
            System.out.println("Priority: " + plan.score());
        } catch (IllegalArgumentException | java.util.NoSuchElementException e) {
            System.err.println("Invalid input. Enter the MB limit, then name,MB,points on each line.");
            System.exit(1);
        }
    }
}
