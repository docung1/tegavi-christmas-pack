# Desired Servers 1.2.1 — Tegavi preset

This directory contains decompiled corresponding source for the third-party Fabric mod used in `tegavi-desired-servers-1.2.1.jar`.

- Upstream project: https://gitlab.com/kreezxil/desired-servers/
- Upstream Modrinth release: https://modrinth.com/mod/desired-servers/version/762JayWz
- Upstream license: GPL-3.0. The original `LICENSE_desiredservers` file is retained inside the redistributed JAR.
- Minecraft target: 1.20.1, Fabric, client-side.

The only bytecode change in the redistributed JAR is the first-run default JSON in `CommonClass.class`. The two example servers are replaced with a single entry:

```json
[
  {
    "serverName": "Tegavi Winter SMP",
    "serverIP": "tegavi.dat.gg",
    "forceResourcePack": "false"
  }
]
```

The mod uses this configuration to add the SMP entry to the client's Multiplayer list while preserving the player's existing entries. If the config file already exists, the mod does not overwrite it.

The Java files are CFR 0.152 decompilations of the corresponding upstream 1.2.1 classes, provided alongside the upstream project link and retained GPL notice.
