# The floor is lava

With [PvP Dimensions](https://github.com/fatlard1993/pvp-dimensions) installed, any arena can turn on **The floor is lava** on the editor's Game tab: lava comes up through the ground a block at a time, low ground first, and whoever stays standing climbs or walks it.

![A player in iron boots standing on a cobblestone path they laid across a lake of lava that has come up over the low ground, grassy hills and burning grass behind, the arena's timer bar along the top](../screenshots/floor_is_lava.jpg)

## How it rises

The lava starts six blocks under the middle of the arena's ground, so the first rises fill the low places: ravines, ponds, the bottoms of valleys. Each rise fills one layer across the whole arena, every open space at that height, air, water and grass alike. Whatever is solid stays where it is, so a hill, a tower you built or a pillar you stand on comes through it.

Five seconds before each rise, everyone in the arena sees "The lava rises in 5 seconds" over their hotbar. When the lava reaches the height its setting stops it at, the arena is told it has come as high as it comes, and it rises no more.

How high it has come is kept with the arena, so a server restart picks up where it was.

## Walking it

Everyone is set down in iron boots with Lava Walker, unless the setting is off or the arena's kit already put boots on them. A new preset's starting kit has leather boots in it, so take them out of the kit for the rule to hand out its own. Lava Walker turns the lava under you to cobblestone as you walk, for good, so the way across is a path you lay yourself, and anyone can follow it. Like any Lava Walker crossing, it only paves while you stand on something: a jump out over open lava is not caught.

## Settings

On the Game tab of the arena editor:

| Setting | What it does | Default |
|---|---|---|
| Lava rises every | How long the lava keeps still before it comes up another block, from 10 to 120 seconds. | 30 seconds |
| Lava stops | How many blocks above the middle of the ground the lava stops at, from 4 to 64. | 24 blocks up |
| Lava Walker boots | Whether everyone is set down in iron boots with Lava Walker, where their feet are bare. | On |

It is a rule, not a game of its own: it runs beside whatever the arena is played for, its own goal or another mod's game.
