package askov.schoolprojects.cg.coloris.scores;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class ScoreBoard {

    public static final int MAX_ENTRIES = 10;
    public static final String UNKNOWN_NAME = "---";

    private static final Comparator<ScoreEntry> RANKING = Comparator
            .comparingInt(ScoreEntry::level)
            .thenComparingInt(ScoreEntry::score)
            .reversed();

    private ScoreBoard() {
    }

    public static List<ScoreEntry> parse(String saved) {
        List<ScoreEntry> entries = new ArrayList<>();
        if (saved == null || saved.isBlank()) {
            return entries;
        }

        for (String raw : saved.split(",")) {
            String[] parts = raw.trim().split(":");
            try {
                if (parts.length == 3 && !parts[0].isBlank()) {
                    entries.add(new ScoreEntry(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
                } else if (parts.length == 2) {
                    entries.add(new ScoreEntry(UNKNOWN_NAME, Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
                }
            } catch (NumberFormatException exception) {
            }
        }

        entries.sort(RANKING);
        truncate(entries);
        return entries;
    }

    public static String serialize(List<ScoreEntry> entries) {
        return entries.stream()
                .map(entry -> entry.name() + ":" + entry.level() + ":" + entry.score())
                .collect(Collectors.joining(","));
    }

    public static int insert(List<ScoreEntry> entries, ScoreEntry entry) {
        int index = 0;
        while (index < entries.size() && RANKING.compare(entries.get(index), entry) <= 0) {
            index++;
        }
        entries.add(index, entry);
        truncate(entries);
        return index < MAX_ENTRIES ? index : -1;
    }

    private static void truncate(List<ScoreEntry> entries) {
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
    }

}
