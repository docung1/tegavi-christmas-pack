package tegavi.hud;

import java.util.Locale;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/** WTHIT initializes the HUD before Kilt binds SecurityCraft's module items.
 * Only use the existing translation keys while the static HUD labels are built.
 * Does not touch registry entries, module behavior or permission checks. */
@Pseudo
@Mixin(targets="net.geforcemods.securitycraft.compat.hudmods.HudModHandler", remap=false)
abstract class ModuleLabels {
    @Redirect(method="<clinit>", at=@At(value="INVOKE",
        target="Lnet/geforcemods/securitycraft/misc/ModuleType;getTranslationKey()Ljava/lang/String;"),
        remap=false, require=0)
    private static String tegavi$earlyLabel(@Coerce Object module) {
        String id = switch (((Enum<?>) module).name()) {
            case "ALLOWLIST" -> "whitelist";
            case "DENYLIST" -> "blacklist";
            default -> ((Enum<?>)module).name().toLowerCase(Locale.ROOT);
        };
        return "item.securitycraft." + id + "_module";
    }
}
