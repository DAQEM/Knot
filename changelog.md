# Changelog

All notable changes to Knot are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [21.2.11] - 2026-12-20

### Fixed
- Fixed NeoForge clients without Knot being unable to join servers with Knot installed (`The server send registries with unknown keys: ResourceKey[neoforge:ingredient_serializer / knot:components]`, #49) by handling `knot:components` via ingredient codec and stream codec mixins and syncing it as NeoForge's built-in `neoforge:components` instead of registering it in the synced `neoforge:ingredient_serializer` registry.
