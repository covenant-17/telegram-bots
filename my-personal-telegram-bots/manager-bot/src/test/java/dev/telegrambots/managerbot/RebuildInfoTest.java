package dev.telegrambots.managerbot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class RebuildInfoTest {
    private static final String HEAD = "ea16bfc5837bcdc88fc841b549af4064cfbdcbb2";
    private static final String OLD = "62b78437f8ec26190b2734aa04a25fd653f7f01d";
    private static final Instant SYNC = Instant.parse("2026-12-25T00:47:23Z");
    private static final RebuildInfo REVISION = RebuildInfo.parse(HEAD + " 1798159548 Fix [title] *a_b*");

    @TempDir Path state;

    @Test
    void syncShowsCommitterTimeAndSyncTimeSeparately() {
        String message = REVISION.describeSync(SYNC, OLD, state.resolve("app"));
        assertEquals("""
                📥 Synced: 25/12/2026 02:47:23 +02:00
                HEAD: 62b7843 → ea16bfc
                🕒 Commit: 25/12/2026 02:45:48 +02:00
                Fix [title] *a_b*
                📦 Last /rebuild: unknown""", message);
    }

    @Test
    void sharedCheckoutCanBeUnchangedWhileAppStillNeedsRebuild() {
        Path app = state.resolve("builds/downloader");
        Path other = state.resolve("builds/manager");
        Instant copied = SYNC.plusSeconds(15);
        RebuildInfo.recordCopy("downloader", new RebuildInfo(OLD, SYNC, "Old"), SYNC, app);
        RebuildInfo.recordCopy("manager", REVISION, copied, other);
        String before = REVISION.describeSync(SYNC, HEAD, app);
        assertTrue(before.contains("HEAD: ea16bfc (unchanged)"));
        assertTrue(before.contains("Last /rebuild: 62b7843"));
        assertTrue(before.contains("Different commit"));
        assertTrue(REVISION.describeSync(SYNC, HEAD, other).contains("Already built this commit"));

        assertEquals("✅ Build OK · downloader · ea16bfc\n📦 JAR copied: 25/12/2026 02:47:38 +02:00",
                RebuildInfo.recordCopy("downloader", REVISION, copied, app));
        String after = REVISION.describeSync(SYNC.plusSeconds(60), HEAD, app);
        assertTrue(after.contains("Last /rebuild: ea16bfc · 25/12/2026 02:47:38 +02:00"));
        assertTrue(after.contains("Already built this commit"));
    }

    @Test
    void initialCloneAndMissingMetadataDoNotSuggestARepeatBuild() throws IOException {
        Path history = state.resolve("app");
        Files.writeString(history, HEAD + " broken");
        String first = REVISION.describeSync(SYNC, "", history);
        assertTrue(first.contains("HEAD: ea16bfc\n"));
        assertTrue(first.contains("Last /rebuild: unknown"));
        assertNull(RebuildInfo.parse(""));
        assertNull(RebuildInfo.parse(HEAD + " invalid"));
        assertEquals("", RebuildInfo.parse(HEAD + " 1798159548").subject());

        RebuildInfo.recordCopy("app", REVISION, SYNC, history);
        assertTrue(RebuildInfo.recordCopy("app", null, SYNC, history).contains("revision unknown"));
        assertTrue(REVISION.describeSync(SYNC, HEAD, history).contains("Last /rebuild: unknown"));
        assertTrue(RebuildInfo.recordCopy("app", REVISION, SYNC, state).contains("Could not save"));
    }
}
