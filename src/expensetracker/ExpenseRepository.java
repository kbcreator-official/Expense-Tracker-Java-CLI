package expensetracker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class ExpenseRepository {
    private final Path file;
    private final List<Expense> cache = new ArrayList<>();

    public ExpenseRepository(String path) {
        this.file = Paths.get(path);
        load();
    }

    private void load() {
        cache.clear();
        if (!Files.exists(file)) return;

        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            boolean first = true;
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                if (first) {
                    first = false;
                    if (line.toLowerCase().startsWith("id,")) continue;
                }

                List<String> f = parseLine(line);
                if (f.size() < 5) continue;

                try {
                    cache.add(new Expense(
                            Integer.parseInt(f.get(0)),
                            LocalDate.parse(f.get(1)),
                            f.get(2),
                            f.get(3),
                            Double.parseDouble(f.get(4))
                    ));
                } catch (Exception ignored) {
                    // Skip malformed rows.
                }
            }
        } catch (IOException e) {
            System.err.println("Load failed: " + e.getMessage());
        }
    }

    private void save() {
        StringBuilder sb = new StringBuilder();
        sb.append("id,date,category,description,amount\n");
        for (Expense e : cache) {
            sb.append(e.getId()).append(',')
              .append(e.getDate()).append(',')
              .append(escape(e.getCategory())).append(',')
              .append(escape(e.getDescription())).append(',')
              .append(e.getAmount()).append('\n');
        }

        try {
            Files.write(file, sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("Save failed: " + e.getMessage());
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static List<String> parseLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQ = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQ) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQ = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQ = true;
                } else if (c == ',') {
                    out.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }

        out.add(sb.toString());
        return out;
    }

    public int nextId() {
        return cache.stream().mapToInt(Expense::getId).max().orElse(0) + 1;
    }

    public void add(Expense e) {
        cache.add(e);
        save();
    }

    public boolean delete(int id) {
        boolean removed = cache.removeIf(e -> e.getId() == id);
        if (removed) save();
        return removed;
    }

    public List<Expense> findAll() {
        return Collections.unmodifiableList(cache);
    }
}
