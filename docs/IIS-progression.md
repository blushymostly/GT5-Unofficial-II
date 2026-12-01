# IIS progression: UV → MAX

Issue: https://github.com/blushymostly/GT5-Unofficial/issues/1

The pack targets new playthroughs. Production tiers end at UV; the next available electrical infrastructure tier is
MAX. UHV, UEV, UIV, UMV and UXV are not progression stages. This decision supersedes the earlier decision to retain
upstream late-game progression. Previously selected modern systems remain the implementation base within this boundary.

## MAX infrastructure

The original IIS infrastructure families are retained: neutronium casing and hull, energy and dynamo hatches, fluid
and item input/output hatches, mufflers, battery buffers, charger, locker, chest buffer, filters, regulator,
super buffer and item distributor. Their existing tier-9 identities now instantiate at the modern MAX voltage index
(14, 2,147,483,640 EU), except fluid input/output hatches, which use their existing native MAX registrations.
Their ordinary production-machine counterparts above UV are disabled.

The UV transformer steps directly between UV and MAX in both directions. The former UHV superconductor is the
terminal conductor, rated for MAX; its four original IIS crafting recipes use lower-tier pumps, coolant cells,
tungstensteel pipes and niobium-titanium/vanadium-gallium/YBCO/naquadah wires. MAX infrastructure crafting recipes
come from the IIS source archive, adapted to modern item and material identities. The wetware mainframe remains
the terminal circuit and displays MAX. Modern components through UV remain available.

Upstream voltage arrays, enum indices and registration IDs remain intact. Hidden upstream registrations are retained
so existing loaders can resolve their references. This is a progression restriction, not a conversion of old saves.

## Recipe and visibility boundary

`IISProgression` collects disabled tiered machines, extra-tier components and circuits, and conductors/material forms
beyond the allowed boundary. Manufacturing recipes above UV, or recipes requiring/returning disabled items, are
removed. Controllers and components whose every registered manufacturing route is blocked are disabled transitively.
Recycling is excluded from that manufacturing-route analysis. Alternative ingredients remain usable when an allowed
alternative exists; item NBT cannot bypass a disabled item identity.

Cleanup covers GT recipe maps (including IIS disassembly), crafting, smelting, real assembly-line recipes and
TecTech researchable assembly-line recipes. The assembly-line lookup cache is invalidated after cleanup. Cleanup
runs after buffered recipes and IIS disassembly, again at server start to cover pack scripts, and after BartWorks
generates Godforge recipes on first player join. Disabled content
is excluded from NEI and the standard GT machine, component and casing creative lists.

This boundary covers GT registrations and the recipe registries listed above. It is not a wholesale rollback of
all newer UV-and-below chemistry, multiblocks or other mods to the old IIS versions. A full modpack playthrough and
manual client GUI verification remain separate validation work.

## NEI tool groups

Tool groups use the native GTNH NEI Collapsible Items API and require NotEnoughItems 2.9.12-GTNH or newer when NEI
is installed. Each enabled GT tool type has its own group. The material example precedes the generic template so
the collapsed group displays a material tool; expanding retains both upstream variants. This follows the upstream
creative variants (template and neutronium example), rather than enumerating every craftable material.

`IISNEIToolGroups` filters disabled IIS tool families and materials before registering the NEI entries. Creative
entries and crafting registrations retain their upstream behavior. Existing NEI configuration and user preset groups
keep their native precedence; groups for other items are unchanged.

Four functional checks cover the upstream variants, material-first ordering, IIS exclusions and the actual NEI
filter parser, including the alternate tool damage state. These pass in the 90-test functional suite; five existing
failures remain elsewhere. Client loading with NEI 2.9.12-GTNH was checked in the IIS instance, but expanding and
collapsing groups in the GUI has not been visually verified.

## Validation on 26 November 2026

The production build and all 369 unit tests pass, with no Checkstyle violations. The functional suite runs 62 tests.
All seven progression checks and all eight existing IIS checks pass; the four
previously documented upstream failures remain. The checks cover survival recipes for all retained MAX families,
the MAX tier on cloned infrastructure, actual MAX voltage on cloned conductors and the UV transformer in both directions,
OreDictionary alternatives,
NBT-independent item exclusion, and the surviving manufacturing, research, assembly-line and recycling registries.

The production pack exposed a recipe ingredient represented by a non-null `ItemStack` with a null item. A regression
test reproduced the exact `NullPointerException: Null item` before the fix. All identity creation in the progression
boundary now checks for an actual item, including recipe outputs and the dependency analysis. Missing entries are
ignored by the progression filter; valid zero-count catalysts are still checked. Missing alternatives cannot act as
an allowed replacement for a banned component. The regression exercises the complete cleanup with missing input/output
items in the crafting registry, as well as mixed alternatives and zero-count catalysts.
