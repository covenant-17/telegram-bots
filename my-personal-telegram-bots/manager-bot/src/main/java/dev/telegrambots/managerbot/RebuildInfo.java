package dev.telegrambots.managerbot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

record RebuildInfo(String sha, Instant committedAt, String subject) {
    static final String GIT_LOG = "git log -1 --no-show-signature --format='%H %ct %s' HEAD";
    private static final Pattern SHA = Pattern.compile("[0-9a-f]{40}(?:[0-9a-f]{24})?");
    private static final DateTimeFormatter TIME = DateTimeFormatter
            .ofPattern("dd/MM/uuuu HH:mm:ss XXX").withZone(ZoneId.of("Europe/Kyiv"));

    static RebuildInfo parse(String output) {
        String[] fields = output.split(" ", 3);
        if (fields.length < 2 || !SHA.matcher(fields[0]).matches()) return null;
        try {
            return new RebuildInfo(fields[0], Instant.ofEpochSecond(Long.parseLong(fields[1])),
                    fields.length == 3 ? fields[2] : "");
        } catch (NumberFormatException | DateTimeException e) {
            return null;
        }
    }

    String describeSync(Instant syncedAt, String previousHead, Path history) {
        String change = abbreviate(sha);
        if (SHA.matcher(previousHead).matches()) {
            change = sha.equals(previousHead) ? change + " (unchanged)" : abbreviate(previousHead) + " → " + change;
        }
        String title = subject.length() > 200 ? subject.substring(0, 200) + "…" : subject;
        return "📥 Synced: " + TIME.format(syncedAt)
                + "\nHEAD: " + change
                + "\n🕒 Commit: " + TIME.format(committedAt)
                + (title.isBlank() ? "" : "\n" + title)
                + "\n" + previousBuild(history);
    }

    // Several apps share a checkout. HEAD before fetch is not their build history.
    private String previousBuild(Path history) {
        if (Files.isRegularFile(history)) {
            try {
                String[] fields = Files.readString(history).trim().split(" ", 2);
                if (fields.length == 2 && SHA.matcher(fields[0]).matches()) {
                    Instant copiedAt = Instant.parse(fields[1]);
                    return "📦 Last /rebuild: " + abbreviate(fields[0]) + " · " + TIME.format(copiedAt)
                            + (sha.equals(fields[0]) ? "\n✅ Already built this commit" : "\n🆕 Different commit");
                }
            } catch (IOException | DateTimeException ignored) {
                // Missing or unreadable history must not block a rebuild.
            }
        }
        return "📦 Last /rebuild: unknown";
    }

    static String recordCopy(String appName, RebuildInfo revision, Instant copiedAt, Path history) {
        String hash = revision == null ? "unknown" : revision.sha;
        String result = "✅ Build OK · " + appName + " · " + (revision == null ? "⚠️ revision unknown" : abbreviate(hash))
                + "\n📦 JAR copied: " + TIME.format(copiedAt);
        try {
            Files.createDirectories(history.getParent());
            Files.writeString(history, hash + " " + copiedAt);
            return result;
        } catch (IOException e) {
            return result + "\n⚠️ Could not save /rebuild history";
        }
    }

    private static String abbreviate(String hash) {
        return hash.substring(0, 7);
    }
}
