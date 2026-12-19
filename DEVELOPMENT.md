# Lava Walker - Development Guide

For what the mod is and how it plays, see [README.md](README.md).

## Installation

Install server-side alongside its declared dependencies (see `fabric.mod.json`); connecting clients need only Pandorical. Version targets live in `gradle.properties` (Minecraft, loader, Fabric API) and `fabric.mod.json` (Java).

## PvP Dimensions

`integration/FloorIsLava.java` is a rule for [PvP Dimensions](https://github.com/fatlard1993/pvp-dimensions), declared under its `pvp-dimensions-rule` entrypoint and compiled against its jar (`compileOnly`, never bundled), so it loads only where PvP Dimensions is installed. Build PvP Dimensions first: `build.gradle` stops with the command to run when its jar is missing. How rules work is in PvP Dimensions' `docs/extending.md`.
