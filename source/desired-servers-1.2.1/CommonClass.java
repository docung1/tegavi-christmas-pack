/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.stream.JsonReader
 *  net.minecraft.class_310
 *  net.minecraft.class_641
 *  net.minecraft.class_642
 *  net.minecraft.class_642$class_643
 */
package com.kreezcraft.desiredservers;

import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import com.kreezcraft.desiredservers.Constants;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.util.ArrayList;
import net.minecraft.class_310;
import net.minecraft.class_641;
import net.minecraft.class_642;

public class CommonClass {
    private static FileReader serversFile;

    public static void onInitializeClient() {
        File featuredServerList;
        File configFolder = new File(class_310.method_1551().field_1697, "config/desiredservers");
        if (!configFolder.exists()) {
            configFolder.mkdirs();
        }
        if (!(featuredServerList = new File(configFolder, "desiredservers.json")).exists()) {
            try {
                featuredServerList.createNewFile();
                FileWriter writer = new FileWriter(featuredServerList);
                writer.write("[\n  {\n    \"serverName\": \"Tegavi Winter SMP\",\n    \"serverIP\": \"tegavi.dat.gg\",\n    \"forceResourcePack\": \"false\"\n  }\n]");
                writer.close();
            }
            catch (Throwable t) {
                Constants.LOG.error("Could create the default config file for Featured Servers Deus Ex\nException was: " + t.getMessage());
                return;
            }
        }
        try {
            serversFile = new FileReader(featuredServerList.getPath());
        }
        catch (Throwable t) {
            Constants.LOG.error("Could create the default config file for Featured Servers Deus Ex\nException was: " + t.getMessage());
            return;
        }
        Gson gson = new Gson();
        JsonReader reader = new JsonReader((Reader)serversFile);
        ServerDataHelper[] featuredList = (ServerDataHelper[])gson.fromJson(reader, ServerDataHelper[].class);
        if (featuredList == null) {
            return;
        }
        class_641 serverList = new class_641(class_310.method_1551());
        serverList.method_2981();
        int oldSize = serverList.method_2984();
        int n = featuredList.length;
        ArrayList<String> existingServers = new ArrayList<String>();
        for (int n2 = 0; n2 < n; ++n2) {
            ServerDataHelper serverhelp = featuredList[n2];
            class_642 server = new class_642(serverhelp.serverName, serverhelp.serverIP, false);
            if (serverhelp.forceResourcePack != null && serverhelp.forceResourcePack.booleanValue()) {
                server.method_2995(class_642.class_643.field_3768);
            }
            if (CommonClass.inList(server, serverList)) {
                existingServers.add(server.field_3752);
                continue;
            }
            Constants.LOG.info("Adding featured server {}", (Object)server.field_3752);
            serverList.method_2988(server, false);
        }
        if (!existingServers.isEmpty()) {
            Constants.LOG.info("The following featured servers were already in server list: {}", existingServers);
        }
        if (oldSize != serverList.method_2984()) {
            serverList.method_2987();
        }
    }

    public static boolean inList(class_642 server, class_641 list) {
        if (list == null) {
            return false;
        }
        for (int i = 0; i < list.method_2984(); ++i) {
            class_642 data = list.method_2982(i);
            if (!data.field_3761.equalsIgnoreCase(server.field_3761) || !data.field_3752.equalsIgnoreCase(server.field_3752)) continue;
            return true;
        }
        return false;
    }

    public static class ServerDataHelper {
        public String serverName;
        public String serverIP;
        public Boolean forceResourcePack;
    }
}
