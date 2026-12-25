package dev.telegrambots.youtubemp3downloader;

import java.util.regex.Pattern;
import java.util.LinkedHashMap;
import java.util.Map;
import java.io.File;
import java.text.Normalizer;

public class FileNameSanitizer {
    /**
     * Map<Pattern, String> - file name cleaning rules.
     * Key: regular expression to find garbage/patterns.
     * Value: what to replace the found text with (usually empty string or space).
     *
     * Rules:
     * - Remove garbage tags (z2.fm, official, lyric, kbps, etc.)
     * - Remove special characters (#, &, ;, quotes, brackets, commas)
     * - Clean up formatting (remove double spaces, underscores, dashes)
     * - Replace html and unicode apostrophes with regular '
     * - Keep only useful information (artist, title)
     */
    private static final Map<Pattern, String> rules = new LinkedHashMap<>();
    static {
        rules.put(Pattern.compile("\\(z2.fm\\)", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\(official (video|audio|visual)\\)", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\(320 kbps\\)", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("#039;"), "'");
        rules.put(Pattern.compile("&"), " ");
        rules.put(Pattern.compile(";"), "");
        rules.put(Pattern.compile("#"), "");
        rules.put(Pattern.compile("\""), "");
        rules.put(Pattern.compile("_+"), " ");
        rules.put(Pattern.compile("[\\u2013\\u2014]"), " ");
        rules.put(Pattern.compile("^\\s*untitled\\s+burial(?=\\s|-|$)\\s*-?\\s*", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("^\\s*alt\\s+goth\\s+nation(?=\\s|-|$)\\s*-?\\s*", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("^\\s*aim\\s+to\\s+head\\s+release(?=\\s|-|$)\\s*-?\\s*", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("^\\s*amor\\s+fati\\s+", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("^\\s*lenaobscura\\s*-\\s*", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("^\\s*nedostupnost[ьb]?(?=\\s|-|$)\\s*-?\\s*", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), "");
        rules.put(Pattern.compile("^\\s*rhino\\s*-?\\s*", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("^\\s*surveillance\\s+state\\s+records\\s*-?\\s*", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("^\\s*cypress\\s+čempr3s(?=\\s|-|$)\\s*-?\\s*", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), "");
        rules.put(Pattern.compile("^\\s*dez∆riø(?=\\s|-|$)\\s*-?\\s*", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), "");
        rules.put(Pattern.compile("\\bai-cover\\b", Pattern.CASE_INSENSITIVE), " ");
        rules.put(Pattern.compile("-{2,}"), " ");
        rules.put(Pattern.compile("-"), " ");
        rules.put(Pattern.compile("([\\[].+[\\]])"), "");
        rules.put(Pattern.compile("(\\s')|('\\s)|(\\s'\\s)"), "");
        rules.put(Pattern.compile("(&#39)|(#39)|(39;)|(39)"), "'");
        rules.put(Pattern.compile("\\(Official Music Video\\)", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\(lyric video\\)", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bmusic\\s+and\\s+lyrics?\\b", Pattern.CASE_INSENSITIVE), " ");
        rules.put(Pattern.compile("\\bvisualizer\\b", Pattern.CASE_INSENSITIVE), " ");
        rules.put(Pattern.compile("official", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("music", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("video", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("lyrics?", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("clip officiel", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("clip", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("song premiere", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("dark techno ebm industrial type", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("topic", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("2025", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("2026", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("премьера", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("песни", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bnew\\s+darkwave\\s+single\\b", Pattern.CASE_INSENSITIVE), " ");
        rules.put(Pattern.compile("\\bcover\\s+darkwave\\s+post\\s+punk\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bcinematic\\s+darkwave\\s+noir\\s+postpunk\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bdarkwave\\s+post\\s+punk\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bdarkwave\\s+postpunk\\s+indie\\s+pop\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bdarkwave\\s+postpunk\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bdarkwave\\s+minimal\\s+synth\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bminimal\\s+synth\\s+darkwave\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bdark\\s+dream\\s+pop\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bindustrial\\s+electronic\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("(^|\\s)[Cc\\u0421\\u0441]inematic\\s+darkwave\\s+noir\\s+post\\s+punk(?=\\s|\\.|$)", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), " ");
        rules.put(Pattern.compile("\\bdarkwave\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bdeep\\b(?=\\s*(?:\\.mp3|mp3)?$)", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bobscure\\s+version\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\boriginal\\s+mix\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\bjeff\\s+in\\s+leather\\s+remix\\b", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\(", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("\\)", Pattern.CASE_INSENSITIVE), "");
        rules.put(Pattern.compile("[{}]"), " ");
        rules.put(Pattern.compile(","), "");
        // Join stylized names like Dead//Betty before stripping genre suffixes.
        rules.put(Pattern.compile("(?<=[\\p{L}\\p{N}])//(?=[\\p{L}\\p{N}])"), "");
        rules.put(Pattern.compile("\\s*//.*"), ""); // Remove genre tags like "// Darkwave, Coldwave"
        rules.put(Pattern.compile("\\s+/\\s+[^/]*/.*"), ""); // Remove multi-slash genre tags like "/ Post-Punk Phonk / Phonk-Wave"
        rules.put(Pattern.compile("/"), " ");
        // URL-encoded characters - decode main ones
        rules.put(Pattern.compile("%20"), " "); // Decode space
        rules.put(Pattern.compile("%[0-9A-Fa-f]{2}"), ""); // Remove other encoded
        // Special characters and symbols that need cleaning
        rules.put(Pattern.compile("\\*"), "");
        rules.put(Pattern.compile("\\?"), " ");
        rules.put(Pattern.compile(":"), " ");
        rules.put(Pattern.compile("\\\\"), " ");
        rules.put(Pattern.compile("\\|"), " ");
        rules.put(Pattern.compile("!+"), "");
        rules.put(Pattern.compile("\\.{2,}"), "");
        rules.put(Pattern.compile("\\?{2,}"), " ");
        rules.put(Pattern.compile("\\p{Cntrl}"), " "); // Replace control characters with space
    }

    public static String sanitize(String fileName) {
        if (fileName == null)
            return null;
        String result = Normalizer.normalize(fileName, Normalizer.Form.NFKC).trim().toLowerCase().replace('ё', 'е');
        for (Map.Entry<Pattern, String> entry : rules.entrySet()) {
            result = entry.getKey().matcher(result).replaceAll(entry.getValue());
        }
        result = result.replaceAll("mp3$", ""); // remove mp3 without dot at the end
        result = result.replaceAll("\\.mp3$", ""); // remove .mp3 at the end
        result = result.replaceAll("\\s+", " ").trim();
        result = result.replaceAll("\\s*'\\s*", "'");
        result = result.replaceAll("\\s*\\.+\\s*$", ""); // remove dots at the end of string
        result = capitalizeWords(result);
        return result;
    }

    /**
     * Capitalizes each word, other letters become lowercase
     */
    private static String capitalizeWords(String input) {
        if (input == null || input.isEmpty())
            return input;
        String[] words = input.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1)
                    sb.append(word.substring(1).toLowerCase());
                sb.append(" ");
            }
        }
        return sb.toString().trim();
    }

    /**
     * Composes final mp3 file name.
     * If title already contains channel (or channel is empty), returns only title.
     * Otherwise returns "channel - title".
     */
    public static String composeFileName(String channel, String title) {
        if (title == null)
            return channel;
        if (channel == null || channel.isBlank())
            return title;
        if (title.toLowerCase().contains(channel.toLowerCase())) {
            return title;
        } else {
            return channel + " - " + title;
        }
    }

    /**
     * Bulk rename files in directory according to sanitizer rules.
     * Renames all files (by default only .mp3) in the specified directory.
     *
     * @param dirPath   path to directory
     * @param extension filter by extension (e.g., ".mp3"), if null - all files
     * @param dryRun    if true - only shows what will be renamed, without changes
     */
    public static SanitizeDirectoryResult sanitizeAllInDirectoryWithResult(String dirPath, String extension, boolean dryRun) {
        File dir = new File(dirPath);
        if (!dir.isDirectory()) {
            return new SanitizeDirectoryResult(dirPath, dryRun, true, false, 0, 0, 0, 0, 0, java.util.List.of());
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return new SanitizeDirectoryResult(dirPath, dryRun, false, true, 0, 0, 0, 0, 0, java.util.List.of());
        }
        int affected = 0;
        int changed = 0;
        int unchanged = 0;
        int failed = 0;
        int total = 0;
        java.util.List<String> details = new java.util.ArrayList<>();
        for (File file : files) {
            if (file.isFile() && (extension == null || file.getName().toLowerCase().endsWith(extension))) {
                total++;
                String oldName = file.getName();
                String ext = "";
                int dot = oldName.lastIndexOf('.');
                if (dot > 0) {
                    ext = oldName.substring(dot);
                    oldName = oldName.substring(0, dot);
                }
                String newName = sanitize(oldName) + ext;
                if (!newName.equals(file.getName())) {
                    affected++;
                    File newFile = new File(dir, newName);
                    if (dryRun) {
                        details.add("Would rename: " + file.getName() + " -> " + newName);
                    } else {
                        boolean ok = file.renameTo(newFile);
                        details.add((ok ? "Renamed: " : "Failed: ") + file.getName() + " -> " + newName);
                        if (ok) {
                            changed++;
                        } else {
                            failed++;
                        }
                    }
                } else {
                    unchanged++;
                }
            }
        }
        return new SanitizeDirectoryResult(dirPath, dryRun, false, false, total, affected, changed, unchanged, failed, details);
    }

    public static void sanitizeAllInDirectory(String dirPath, String extension, boolean dryRun) {
        SanitizeDirectoryResult result = sanitizeAllInDirectoryWithResult(dirPath, extension, dryRun);
        if (result.directoryMissing()) {
            System.out.println("[SUMMARY] Directory not found: " + dirPath);
            return;
        }
        if (result.directoryUnreadable()) {
            System.out.println("[SUMMARY] Directory is empty: " + dirPath);
            return;
        }
        if (dryRun) {
            System.out.println("\n==================== [DRY RUN START] ======================");
            for (String detail : result.details()) {
                System.out.println("[DRY RUN] " + detail);
            }
            System.out.println("===================== [DRY RUN END] =======================");
            System.out.println("\n==================== [DRY RUN SUMMARY] ====================");
            System.out.println("Total files checked: " + result.total());
            System.out.println("Files to be renamed: " + result.affected());
            System.out.println("Files already clean: " + result.unchanged());
            if (result.affected() == 0) {
                System.out.println("✅ No files to rename in " + dirPath);
            }
            System.out.println("==========================================================\n");
        } else {
            System.out.println("\n====================== [RENAME START] ======================");
            for (String detail : result.details()) {
                System.out.println(detail);
            }
            for (int i = 0; i < result.unchanged(); i++) {
                System.out.println("[OK] Already clean");
            }
            System.out.println("====================== [RENAME END] =======================");
            System.out.println("\n======================== [SUMMARY] ========================");
            System.out.println("Total files checked: " + result.total());
            System.out.println("Files renamed: " + result.changed() + " out of " + result.affected());
            System.out.println("Files already clean: " + result.unchanged());
            if (result.failed() > 0) {
                System.out.println("Files failed: " + result.failed());
            }
            if (result.affected() == 0) {
                System.out.println("✅ No files to rename in " + dirPath);
            }
            System.out.println("==========================================================\n");
        }
    }

    public record SanitizeDirectoryResult(
            String directory,
            boolean dryRun,
            boolean directoryMissing,
            boolean directoryUnreadable,
            int total,
            int affected,
            int changed,
            int unchanged,
            int failed,
            java.util.List<String> details
    ) {
    }
}
