# Lava Walker - Development Guide

For what the mod is and how it plays, see [README.md](README.md).

## Installation

Install server-side alongside its declared dependencies (see `fabric.mod.json`); connecting clients need only Pandorical. Version targets live in `gradle.properties` (Minecraft, loader, Fabric API) and `fabric.mod.json` (Java).

## PvP Dimensions

`integration/FloorIsLava.java` is a rule for [PvP Dimensions](https://github.com/fatlard1993/pvp-dimensions), declared under its `pvp-dimensions-rule` entrypoint and compiled against its jar (`compileOnly`, never bundled), so it loads only where PvP Dimensions is installed. Build PvP Dimensions first: `build.gradle` stops with the command to run when its jar is missing. How rules work is in PvP Dimensions' `docs/extending.md`.

The `FloorIsLavaPlays` gametest plays the rule in a real arena: started with the rule on and a kit without boots, it checks the rule's boots are handed out, hurries the lava up to the ground a rise at a time, and walks a player out over it on the cobblestone the boots lay. With `-Ppictures` it takes the docs page's picture, `screenshots/floor_is_lava`, from in front of the walker, cropped with `mc-shots --crop 300,0,1340,1080` (the crop leaves out the notice badge). Run it with `-Ptest.level=full`; it needs `../pvp-dimensions`' jar built.
