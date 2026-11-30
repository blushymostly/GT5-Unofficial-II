# IIS mechanics on the modern GT5 base

This fork targets new playthroughs. Existing IIS saves are not converted. Modern armor, components, radon production,
naquadah power, prospecting, water pumps, boilers, transformers, void mining and late-game progression remain the base.

## Added machines

| Machine | Use |
| --- | --- |
| Primitive Mine Digger | Supply a Primitive Drill, ladders and backfill blocks. Optional torches light the shaft. Stops at a large ore vein or unbreakable blocks. Remove drill, ladders and torches to retrieve ladders while backfilling. |
| Primitive Small Ore Miner | Extracts small GT ores in a 7 by 7 area below the controller, replacing each ore with cobblestone or dirt. |
| Well | Collects underground water or oil, up to 1000 L. Right-click with a single empty container to collect it. |
| Fluid Filter LV–UV | Converts 1000 L dirty/muddy water to 900 L water. Circuit 1 recovers minerals; circuit 2 returns water only. |
| Organic Replicator LV–UV | Copies fully scanned IC2 crop seeds, preserving their genetic NBT and retaining the sample. Also copies stem cell chips for 25 L UU-matter. |
| Disassembler LV–UV | Recovers shared components of reversible GT crafts and assembler recipes. Fluids and tools are not returned. |
| Advanced Processing Array | A hollow 5 by 5 by 5 shell of robust tungstensteel casings, controller in the front center, at least 60 casings and input/output, energy and maintenance hatches. Place up to 64 identical supported single-block machines in its controller. |

Manual miners use their GUI button to store muscle power, consuming food and applying hunger. Stored power, progress
and mining position survive a reload. They check output capacity before changing blocks and use the current fake-player
protection hooks. The Primitive Drill is a material-based GT tool, not an electric drill.

## Processing rules

Normal water-based ore washing now emits dirty water. Quick washing uses an integrated circuit: circuit 1 discards the
waste, circuit 2 outputs dirty water for crushed ore or muddy water for dust. Quick washing costs 10 L water, 4 ticks
and 8 EU/t, with reduced by-products. Distilled-water washing keeps the modern recipe.

Seed replication costs `2 * (4 * crop tier + growth + gain + resistance)` L UU-matter. Its duration is
`(crop tier + 1) * 500 / 2^(machine tier - 1)` ticks, with a minimum of one tick. The success chance is 60% at LV,
increasing by ten percentage points per tier to 100% at IV. The sample remains in the input even on failure.

Disassembly has the same 60%–100% recovery progression, applied per output component stack. Where alternative known
recipes produce an item, recovery uses only components common to those recipes and the minimum whole quantity per
produced item. This prevents selecting a more expensive known recipe to recover extra components. Egg processing has
a separate `machine tier + 1` percent chance to produce a stem cell chip.

The array uses the current `ProcessingLogic`, voltage limits, output protection and input-bus separation. Sneak-right-click
with a screwdriver toggles fluid autocanning for mixer, centrifuge and electrolyzer recipes. Supported cell recipes are
converted to fluid inputs/outputs without changing the original maps. Recipes with probabilistic fluid or cell handling
retain their original cell form. Specialized machines with custom processing logic are not treated as generic processors.

## Oxygen-assisted large gas turbines

The existing modern large gas turbine gains a gradual oxygen assist. At full boost its optimal fuel flow doubles and
the resulting power is multiplied by 1.5, giving three times unboosted power for twice the fuel. The dynamo output
limit, modern rotor calculation and fitting/overflow behavior still apply. Oxygen consumption scales with rotor power;
boost decays without oxygen and increases pollution. The gas turbine selects a valid fuel even if oxygen appears first
in the input hatch list.

## Registration and sources

The IIS lifecycle entry points are in `gregtech.common.iis.IISContent`. MTE IDs are reserved in `MetaTileEntityIDs`:
32100–32103 for the four controllers, 32110–32117 for filters, 32120–32127 for organic replicators and 32130–32137 for
disassemblers. Primitive Drill uses tool metadata 208; modern tool metadata 180 remains the pocket multitool.

The mechanics and reused textures originate from the local IIS `GT5Unofficial-IIA-dev` source distribution
(IdealIndustrial/GT5Unofficial, build version 1.19.2b-SNAPSHOT). The port adapts those behaviors to the current GTNH APIs;
it does not replace upstream loaders with the historical implementation.

Functional tests in `IISMechanicsTest` check registration, cloning, survival recipes, filtration, ore-washing waste,
component recovery, non-mutating autocanning, seed genetics and oxygen-assist fuel efficiency. They run with the
repository's GT5 functional-test mod during `runServer25` startup. The test jar now includes its source-set output and
is attached to that task's runtime classpath.

## Validation on 25 November 2026

`build checkstyleMain checkstyleFunctionalTest` succeeds: 369 unit tests pass, with no Checkstyle violations. All eight
IIS functional tests pass on the local Java 25 server. The normal production jar contains Java 8 root bytecode, the
IIS classes and textures, and no functional-test mod.

The complete server functional suite reports 55 tests and four failures/errors in existing tests. A separate build
of unchanged HEAD `7708a07599`, with only the test-harness packaging fixes applied, reproduces the same four failures
among its 47 tests:

- `GTParallelHelperTest.OutputsIntegerOverflow`
- `GTRecipeBackendLifecycleTest.formingPressRenameFallbackRunsAfterTrieMissButNotDuringCollisionCheck`
- `GTRecipeBackendLifecycleTest.replicatorMaterialSideMapTracksRemoveClearAndReInit`
- `GTRecipeBackendLifecycleTest.tecTechCondensateCompileStoresFluidInputsAsMetadataAndClearsSearchInputs`

Those failures terminate the test server and are not introduced by the IIS port. Client GUI interaction and a full
playthrough of the updated modpack have not been manually tested.

## Primitive machine verification on 30 November 2026

`IISPrimitiveMachinesTest` exercises the registered Mine Digger, Small Ore Miner, Well and Primitive Drill in the
loaded server. Coverage includes survival recipes, stone excavation, supported ladders, air pockets, shaft recovery,
full outputs, protection-event denial, small ores versus large veins, bedrock, drill wear and saved progress. The Well
is checked against real underground deposit data for water, oil and rejected lava, with full-tank protection, NBT
round trips and bucket/bottle collection.

The Mine Digger previously stopped in air because deleting an already empty block returns false. Both forward
excavation and recovery now skip that no-op deletion while retaining permission checks before placement.

`GTUnificationConcurrencyTest` repeats cold unification lookups from eight threads. It reproduced incomplete alias
lists during table construction, matching the concurrent NEI cache failure reported by the client. Unification-table
reads now share the construction monitor, preventing readers from observing a partially populated or resizing map.

The build's NBT-version fallback accepts lightweight tags and untagged commits and handles Git command failure
without poisoning Gradle's configuration cache, fixing the fork's shallow-checkout Actions setup failure.

Validation: all 13 new functional checks, all 369 unit tests, Checkstyle and the production assembly pass. The complete
functional suite passes 80 of 86 tests. The six remaining failures are the four upstream cases listed above plus the
existing flint-tool stats and APA survival-recipe checks. The registration test now accounts for the seven approved
PA/pump registrations added since its original count of 28.
