# Lava Walker

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/lava-walker"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Frost Walker's trick for lava, except the stone it leaves stays.

![A winding cobblestone path paved out across a nether lava sea](screenshots/lava-path.jpg)

## Features

**Lava Walker** works like Frost Walker, but for lava: walk across lava lakes by turning lava source blocks into cobblestone beneath your feet.

- Enchantment for boots, one level only
- Paves two blocks around you
- Only while you stand on something: a jump out over open lava is not caught
- Cobblestone is permanent (unlike Frost Walker's ice)
- A mob wearing the boots paves its own way the same, where the `mob_griefing` game rule lets mobs change the world, as Frost Walker does
- Mutually exclusive with Frost Walker and Depth Strider

Paving 24 squares in a row, with no pause over six seconds, earns the nether advancement **Walked It**.

## Getting one

The enchanting table offers it on boots, among everything else it might offer, and it also comes out of chests, off fishing rods and now and then from a librarian's ordinary book trades. None of those is a plan.

So with [Village Quests](https://github.com/fatlard1993/village-quests) installed, a librarian who trusts you a great deal will sell the one book they do not put on the shelf, for 32 emeralds.

## The floor is lava

With [PvP Dimensions](https://github.com/fatlard1993/pvp-dimensions) installed, any arena can turn on **The floor is lava** on the editor's Game tab: lava comes up through the ground a block at a time, low ground first, and whoever stays standing climbs or walks it. Everyone is set down in iron boots with Lava Walker unless the setting says otherwise, and how often it rises and how high it stops are settings of their own.

## For server owners

### Pandorical

Lava Walker runs server-side, with [Fabric API](https://modrinth.com/mod/fabric-api), and [Pandorical](https://github.com/fatlard1993/pandorical) is required: the server will not load this mod without it. It syncs the enchantment's translations through Pandorical's content sync, and that is the whole of its Pandorical usage.

Clients are the optional half, and the stake is only the name. A player on a Pandorical client sees "Lava Walker"; a player on a vanilla client sees the raw translation key. The enchantment works identically either way.

### Development

Installing is in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
