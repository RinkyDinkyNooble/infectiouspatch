# Infectious Lootdrop Message Patch

An <span style="color:#e67e23"><strong>unofficial</strong></span>, <span style="color:#e67e23"><strong>unaffiliated</strong></span> companion mod for Infectious <span style="color:#f1c40f">(not made, endorsed, or supported by the original Infectious author)</span>. It fixes a few specific Infectious bugs and leaves everything else about the mod's zombies looking and playing the same.

<span style="color:#e03e2d"><strong>Requires</strong></span> [Infectious - Zombie Apocalypse](https://www.curseforge.com/minecraft/mc-mods/infectious-zombie-apocalypse)

<span style="color:#2dc26b"><strong>Made</strong></span> for the modpack: [Apocalypse Begins \[Zombie Apocalypse\]](https://www.curseforge.com/minecraft/modpacks/apocalypse-begins-zombie-apocalypse)

***

## Requirements

<table>
  <tr>
    <th align="left">Requirement</th>
    <th align="left">Version</th>
  </tr>
  <tr>
    <td><strong>Mod version</strong></td>
    <td>1.0.4</td>
  </tr>
  <tr>
    <td><strong>Minecraft</strong></td>
    <td>1.20.1</td>
  </tr>
  <tr>
    <td><strong>Loader</strong></td>
    <td>Forge 47 or newer</td>
  </tr>
  <tr>
    <td><strong>Infectious</strong></td>
    <td>1.7</td>
  </tr>
  <tr>
    <td><strong>Sides</strong></td>
    <td><strong><span style="color:#3598db">Works on the server alone</span></strong>; clients don't need it</td>
  </tr>
</table>

***

## What It Fixes

*   **<span style="color:#2dc26b">Lootdrop message</span>**: The Lootdrop's spawn announcement (tellraw and sound cue) ignored the <strong>enableLootdrops</strong> gamerule entirely, so it played even when the gamerule was set to false. This patch makes it so that <span style="color:#2dc26b"><strong>no message displays</strong></span> when the lootdrop is summoned.
*   **<span style="color:#e03e2d">Hardcoded drops</span>**: This mod <span style="color:#e03e2d"><strong>disables</strong></span> all hardcoded entity death <span style="color:#f1c40f"><strong>drops</strong></span> mod-wide, so loot can be rebuilt cleanly through LootJS or real loot tables instead.
*   **<span style="color:#e67e23">Placed zombies in lit places</span>** <span style="color:#3598db">(new in 1.0.3)</span>: Zombies from <strong>spawners, commands, spawn eggs and other placed spawns</strong> now stay in lit places. Infectious removed them as they spawned when no player was within 5 blocks and the spot was lit, which emptied spawners and /summon in lit rooms. <strong>Natural spawns keep that check</strong>, so light still keeps zombies off lit streets and out of bases. This covers the 96 Infectious mob types that have the check.
*   **<span style="color:#f1c40f">Hurt sound spam</span>** <span style="color:#3598db">(new in 1.0.4)</span>: A Giant Zombie standing on barbed wire played its hurt sound without end. Its hurt sound, and that of 18 other Infectious mobs, now plays <strong>only for hits that count</strong>. Damage is unchanged.

<span style="color:#e03e2d"><strong>NOTE</strong></span>: This mod does <strong>not</strong> connect lootdrop spawning to the gamerule. To disable the lootdrop entity, you can use the mod: [Bad Mobs](https://www.curseforge.com/minecraft/mc-mods/bad-mobs)

The log has one line for each patched class, saying how many changes applied.

***

## Example Showcase

<table>
  <tr>
    <td align="center"><a href="https://github.com/RinkyDinkyNooble/infectiouspatch/blob/main/showcase/without_mod.gif?raw=true" rel="nofollow"><img src="https://github.com/RinkyDinkyNooble/infectiouspatch/blob/main/showcase/without_mod.gif?raw=true" alt="Without Mod" width="400"></a></td>
    <td align="center"><a href="https://github.com/RinkyDinkyNooble/infectiouspatch/blob/main/showcase/with_mod.gif?raw=true" rel="nofollow"><img src="https://github.com/RinkyDinkyNooble/infectiouspatch/blob/main/showcase/with_mod.gif?raw=true" alt="With Mod" width="400"></a></td>
  </tr>
  <tr>
    <td align="center"><span style="color:#e03e2d"><strong>Without</strong></span> the mod</td>
    <td align="center"><span style="color:#2dc26b"><strong>With</strong></span> the mod</td>
  </tr>
  <tr>
    <td>Regardless of whether the gamerule is enabled, the entity spawns and the message, <strong>"A nearby <span style="color:#2dc26b">Lootdrop</span> will land!"</strong> displays.</td>
    <td>Regardless of whether the gamerule is enabled, the entity spawns. However, the message does not display, corresponding to the gamerule.</td>
  </tr>
</table>

***

## License

You're <span style="color:#2dc26b"><strong>free to use</strong></span> it however you like; include it in modpacks, modify it, redistribute it, use parts of it in your own projects, or publish your own versions. Credit is not required.

[Infectious Patch](https://www.curseforge.com/minecraft/mc-mods/infectious-patch) by [RinkyDinkyNooble](https://www.curseforge.com/members/rinkynooble/projects) is released under the [BSD Zero Clause License (0BSD)](https://github.com/RinkyDinkyNooble/infectiouspatch/blob/main/LICENSE).
