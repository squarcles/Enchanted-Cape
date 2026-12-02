package squarcles.project.capeglint;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class CapeGlintConfig {

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("enchantedcape.properties");
    private static boolean enabled;
    private static boolean otherPlayers;

    static {
        load();
    }

    private CapeGlintConfig() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static boolean isOtherPlayers() {
        return otherPlayers;
    }

    public static void setOtherPlayers(boolean value) {
        otherPlayers = value;
        save();
    }

    public static boolean shouldGlint(boolean localPlayer) {
        return enabled && (localPlayer || otherPlayers);
    }

    public static boolean isLegacyMinecraft() {
        return FabricLoader.getInstance().getModContainer("minecraft")
                .map(container -> container.getMetadata().getVersion().getFriendlyString().startsWith("1."))
                .orElse(false);
    }

    private static void load() {
        if (!Files.isRegularFile(FILE)) {
            return;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            properties.load(reader);
        } catch (IOException e) {
            return;
        }
        enabled = "true".equalsIgnoreCase(properties.getProperty("enabled", "false").trim());
        otherPlayers = "true".equalsIgnoreCase(properties.getProperty("otherPlayers", "false").trim());
    }

    private static void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("otherPlayers", Boolean.toString(otherPlayers));
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, null);
            }
        } catch (IOException ignored) {
        }
    }
}
