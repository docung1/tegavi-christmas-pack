package tegavi;

import com.onuments.bladder.config.SurvivalConfig;
import net.fabricmc.api.ClientModInitializer;

/** Apply Tegavi's server settings after Onument's common initialization.
 *  Leave on-disk client preferences (including food poisoning) untouched. */
public final class SurvivalSettings implements ClientModInitializer {
    @Override public void onInitializeClient() {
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
