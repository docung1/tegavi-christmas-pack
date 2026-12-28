package tegavi;

import com.onuments.bladder.config.SurvivalConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.class_304;
import net.minecraft.class_3675;

/** Apply Tegavi's server settings after Onument's common initialization.
 *  Leave on-disk client preferences (including food poisoning) untouched. */
public final class SurvivalSettings implements ClientModInitializer {
    // Intermediary names for Fabric 1.20.1. Only move a conflicting default
    // when the destination is free. Never change a player's other bindings.
    private static boolean move(class_304[] keys, String name, String from, String to) {
        class_304 target = null;
        int count = 0;
        for (class_304 key : keys) {
            if (key == null) continue;
            String value = key.method_1428();
            if (value.equals("key.keyboard." + to)) return false;
            if (value.equals("key.keyboard." + from)) {
                count++;
                if (name.equals(key.method_1431())) target = key;
            }
        }
        if (target == null || count < 2) return false;
        target.method_1422(class_3675.method_15981("key.keyboard." + to));
        System.out.println("[Tegavi settings] " + name + " -> " + target.method_1428());
        return true;
    }

    @Override public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            class_304[] keys = client.field_1690.field_1839;
            boolean changed = move(keys, "key.onuments_survutils.relieve", "b", "left.bracket");
            changed |= move(keys, "key.onuments_survutils.defecate", "n", "right.bracket");
            changed |= move(keys, "key.securitycraft.cameraActivateNightVision", "n", "backslash");
            if (changed) class_304.method_1426();
        });
        SurvivalConfig.enableBladder = true;
        SurvivalConfig.enableBowel = true;
        SurvivalConfig.enableThirst = false;
        SurvivalConfig.enableTemperature = false;
        SurvivalConfig.enableInsomnia = false;
        System.out.printf("[Tegavi settings] bladder=%s bowel=%s thirst=%s temperature=%s insomnia=%s%n",
                SurvivalConfig.enableBladder, SurvivalConfig.enableBowel, SurvivalConfig.enableThirst,
                SurvivalConfig.enableTemperature, SurvivalConfig.enableInsomnia);
    }
}
