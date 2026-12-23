package com.tegavi.signfix;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Runs before mod initialization so Enhanced Block Entities reads the safe sign setting. */
public final class SignConfigFix implements PreLaunchEntrypoint {
    private static final Pattern SIGN_SETTING =
            Pattern.compile("(?m)^([ \\t]*render_enhanced_signs[ \\t]*=[ \\t]*).*$");

    @Override
    public void onPreLaunch() {
        Path config = Paths.get("config", "enhanced_bes.properties");
        Path temp = config.resolveSibling(config.getFileName().toString() + ".tegavi-tmp");
        try {
            Files.createDirectories(config.getParent());
            String contents = Files.exists(config)
                    ? Files.readString(config, StandardCharsets.UTF_8)
                    : "# Tegavi sign-rendering compatibility setting\n";

            Matcher matcher = SIGN_SETTING.matcher(contents);
            String updated;
            if (matcher.find()) {
                updated = matcher.replaceFirst(Matcher.quoteReplacement(matcher.group(1) + "false"));
            } else {
                updated = contents;
                if (!updated.isEmpty() && !updated.endsWith("\n")) updated += "\n";
                updated += "render_enhanced_signs=false\n";
            }

            Files.writeString(temp, updated, StandardCharsets.UTF_8);
            try {
                Files.move(temp, config, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, config, StandardCopyOption.REPLACE_EXISTING);
            }
            System.out.println("[Tegavi Sign Fix] Enhanced Block Entities sign rendering disabled.");
        } catch (IOException | SecurityException error) {
            System.err.println("[Tegavi Sign Fix] Could not update enhanced_bes.properties: "
                    + error.getMessage());
            try { Files.deleteIfExists(temp); } catch (IOException ignored) {}
        }
    }
}
