package dev.lavalink.youtube.utils;

import com.sedmelluq.discord.lavaplayer.tools.DataFormatTools;
import com.sedmelluq.discord.lavaplayer.tools.JsonBrowser;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Iterator;

public class JsonTools {
    @Nullable
    public static String findNonNullText(@NotNull JsonBrowser root, Path... paths) {
        for (Path path : paths) {
            JsonBrowser traversed = traverse(root, path);

            if (!traversed.isNull()) {
                String text = traversed.text();

                if (!DataFormatTools.isNullOrEmpty(text)) {
                    return text;
                }
            }
        }

        return null;
    }

    @Nullable
    public static JsonBrowser findNonNull(@NotNull JsonBrowser root, Path... paths) {
        for (Path path : paths) {
            JsonBrowser traversed = traverse(root, path);

            if (!traversed.isNull()) {
                return traversed;
            }
        }

        return null;
    }

    /**
     * Recursively traverses a JsonBrowser using the given path.
     * Accepts string keys (object) and integer indexes (list).
     * @param root The JsonBrowser instance to traverse.
     * @param path The path to traverse to.
     * @throws RuntimeException if the path received an unknown type.
     * @return The traversed JsonBrowser instance. May not exist, validate with {@link JsonBrowser#isNull()}.
     */
    @NotNull
    public static JsonBrowser traverse(@NotNull JsonBrowser root, @NotNull Path path) {
        return traverse(root, path.getPath());
    }

    /**
     * Recursively traverses a JsonBrowser using the given path.
     * Accepts string keys (object) and integer indexes (list).
     * @param root The JsonBrowser instance to traverse.
     * @param path The path to traverse to.
     * @throws RuntimeException if the path received an unknown type.
     * @return The traversed JsonBrowser instance. May not exist, validate with {@link JsonBrowser#isNull()}.
     */
    @NotNull
    public static JsonBrowser traverse(@NotNull JsonBrowser root, @NotNull Object... path) {
        for (Object obj : path) {
            if (obj instanceof String) {
                root = root.get((String) obj);
            } else if (obj instanceof Integer) {
                root = root.index((int) obj);
            } else {
                throw new RuntimeException("Unexpected path type: " + obj.getClass().getCanonicalName());
            }
        }

        return root;
    }

    public static class Path implements Iterable<Object> {
        private final Object[] path;

        public Path(Object... path) {
            if (Arrays.stream(path).anyMatch(obj -> !(obj instanceof String) && !(obj instanceof Integer))) {
                throw new RuntimeException("Path received an unexpected object type: " + Arrays.toString(path));
            }

            this.path = path;
        }

        public Object[] getPath() {
            return path;
        }

        @Override
        @NotNull
        public Iterator<Object> iterator() {
            return Arrays.stream(path).iterator();
        }
    }
}
