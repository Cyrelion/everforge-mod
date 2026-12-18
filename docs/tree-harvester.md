# Advanced Mechanical Tree Harvester

Target 0.6.0 · Minecraft 1.21.1 · NeoForge 21.1.250 · Create 6.0.10-280

Craft one Advanced Mechanical Harvester, one Mechanical Saw and one Mechanical Drill together, in any arrangement. Mount the two tools facing outward on opposite faces of a plank. Attach storage elsewhere on the moving structure. Leave a clear parking space for every block of the structure. A minecart assembler can reverse the local orientation of the tools.

## Protection

An empty slot disables cutting. With an item in the slot, a **positive Create match protects** the block. The test uses the standing block's item before loot generation. Twisting vines, weeping vines, kelp and cave vines share their body and head representation (glow berries for cave vines). This uses the same mapping as the crop harvester from PR #5.

- A single item protects that item.
- An allow list protects the listed entries. For a warped farm include warped fungus, warped nylium and netherrack. Substitute crimson fungus and crimson nylium for a crimson farm.
- A deny list protects everything except its entries. A deny list containing only warped wart blocks will cut only warped wart blocks among ordinary breakable targets.
- Attribute filters retain Create's native any/all, inversion and deny settings. A nested list is evaluated as a predicate by its parent. For example, an outer allow list containing a deny list of roots protects everything except those roots.

An inserted filter with no matching entries is different from an empty slot. It can allow widespread cutting. A protected solid stops travel. Remove the obstruction or reverse the drive. The tool does not replant or sort drops.

## Integration and limits

The tree tool has its own block, item and movement registration and shares the existing filter block entity and renderer. Create owns the slot NBT, filter returns, movement progress, inventory insertion and overflow. The tree tool uses Create's breaker path and targets the same working plane as the crop harvester. Its rear face does not cut.

Create's translating collider calls canBreak without the moving block's data. TreeCollisionMixin wraps that call, using the collider position minus the anchor to locate the exact tool and filter. Other tools call the original operation unchanged. A missing filter, a disabled actor, reverse motion or a protected solid cannot acquire a collision exemption. The server checks again at the actual cut. A veto on a solid stalls the actor and retries once per second.

After the first successful log cut, TreeCutter finds the remainder. TreeSelection exposes only the lists. The tool deduplicates positions, reads the current state and applies the same checks to each cut. OpenPAC checks each target against the effective contraption anchor, including secondary cuts and instant plants. A per-actor Create automation player with no owner posts a cancellable NeoForge BreakEvent before particles and loot. A veto retains the solid obstruction and retries the completed cut without replaying the crack animation. A replacement block starts fresh. Standard tree discovery stays in loaded chunks within 64 blocks of the cut and abandons the additional harvest when its 65,536-read budget is exhausted. Vine chains are normally cut tip first with a 128-dependent-segment bound. When the blade directly hits a twisting or weeping vine body, it instead snapshots the dependent Nether vine chain, checks the filter, claims and cancellable break events for every affected segment, then revalidates the chain. Only the struck block is mechanically broken; Minecraft removes the unsupported segments via normal neighbour updates. Their drops appear in the world rather than being inserted into contraption storage. Permission checks occur before removing the base; subsequent vanilla physics is not a new mechanical cut. Other vine types and tree-support cuts retain their existing handling. Third-party bulk destruction routines are not invoked.

Protection governs the tool's cuts. Normal world updates such as unsupported attachments, subsequent leaf decay or disassembling a structure into occupied space still use game and Create rules. Keep supports and parking areas clear of the cutting path.

## Repeatable dedicated-server check

Use an empty disposable superflat world with cheats or server console access. The fixture writes at X 0–28, Y 81–87, Z 90–92. Run the following in the Overworld.

1. Run `forceload add -16 64 47 111` and wait for the chunks to load.
2. Submit the non-comment lines in [setup.mcfunction](../scripts/tests/tree-harvester/setup.mcfunction) to the server console in order.
3. Wait until the carriage parks at X 20 (allow 15 seconds at 20 TPS). Submit [check.mcfunction](../scripts/tests/tree-harvester/check.mcfunction) the same way.
4. Require all five PASS messages for collision, plants, crown, storage and filter. A missing message is a failure. The shroomlight in the crown is deliberately protected. The solid stop is netherrack.
5. Run `forceload remove -16 64 47 111` when done. Use a fresh world for the next run.

## Warped stem regression in an OpenPAC claim

Use a fresh disposable world with OpenPAC and Create. Force-load the test area with `forceload add -16 -16 47 31`. Claim chunks (0,0) and (1,0) for the same owner with ordinary building protection enabled. Keep the two lanes clear at Y 82–87.

1. Run [claim-setup.mcfunction](../scripts/tests/tree-harvester/claim-setup.mcfunction) in order. The saw lane uses super glue. The tree tool attaches directly to its barrel.
2. After 15 seconds run [claim-check.mcfunction](../scripts/tests/tree-harvester/claim-check.mcfunction). Require three PASS messages. Repeat after another 20 seconds. Both barrels must contain five stems and one wart block.
3. For a stalled machine inspect `execute as @e[type=create:gantry_contraption] run data get entity @s Contraption.Actors`. A progressing breaker has BreakingPos and Progress. BlockedAt with CompletedCut means the block survived the final cut. Check protection and support dependencies before restarting.
4. Repeat on fresh lanes with the filter removed and with warped stem explicitly protected. In both cases the solid trunk must stop the tree tool. Keep the parking area in the same claim. OpenPAC can prevent disassembly in a foreign claim and cause the moving blocks to drop as items.
5. Remove the test tickets with `forceload remove -16 -16 47 31`.

## Nether vine body regression

Use a fresh disposable superflat world with Create and Everforge. This fixture disables random ticks to make plant states deterministic; do not run it in a production world. The lanes occupy X 0–28, Y 80–84, Z 0–20. Force-load with `forceload add -16 -16 47 31`. When OpenPAC is installed, claim all fixture chunks for the same owner with ordinary building protection before starting.

1. Run [vines-setup.mcfunction](../scripts/tests/tree-harvester/vines-setup.mcfunction) line by line in the server console. The first three lanes start immediately. Wait 30 seconds, then run [vines-check.mcfunction](../scripts/tests/tree-harvester/vines-check.mcfunction). Require all six PASS messages. The lanes respectively allow harvesting, explicitly protect both vine items, and use an empty filter. Both isolated heads and three-segment chains are covered, as are fungus, substrate and the solid stop.
2. The fourth lane has a pre-grown twisting vine body at (10,82,18) and two dependent segments. Before starting it, confirm `execute if block 10 82 18 twisting_vines_plant if block 10 83 18 twisting_vines_plant if block 10 84 18 twisting_vines run say PASS_preexisting_chain`. This directly matches the reported failure, without growth during travel.
3. Run `tick freeze`, then `setblock 0 82 20 create:creative_motor[facing=east]{ScrollValue:-16}`. Use `tick step 1` (or several ticks until the blade approaches X=10) and inspect `data get entity @e[type=create:gantry_contraption,limit=1] Contraption.Actors[0].Position` after each step. The other three gantries must already be parked. Stop immediately after the blade enters X=10. In the minimal vanilla/Create test, the base should be air and the dependent blocks should still exist until their scheduled survival ticks. Run the following check as soon as the base is removed:

```mcfunction
execute if block 10 82 18 air unless block 10 83 18 air run say PASS_base_only_cut
```

Advance 10 ticks, allowing Minecraft to remove the now unsupported chain:

```mcfunction
tick step 10
```

After the steps finish:

```mcfunction
execute if block 10 82 18 air if block 10 83 18 air if block 10 84 18 air if block 10 81 18 warped_nylium run say PASS_natural_collapse
```

Do not require a fixed number of vine drops: vanilla loot is probabilistic and the dependent segments drop into the world. Repeat with a downward weeping vine chain to verify the mirrored growth direction if desired.
4. Repeat on a fresh fourth lane with twisting vines explicitly protected, then with no filter. In both cases the entire chain must survive. With a test NeoForge event listener, cancel BreakEvent only at (10,84,18), leaving the base allowed; after the blade passes, all three original segments must remain. Repeat with a veto only at the base. This confirms that an indirect cut cannot bypass a dependent segment's veto. A deny-list filter that permits only twisting vines should clear the twisting chain but retain all other blocks. Do not count a cut on a later return trip as a pass.
5. Run the existing mixed-tree fixture and paired OpenPAC claim regression to check the native breaker path and storage. Unfreeze with `tick unfreeze` and remove fixture tickets with `forceload remove -16 -16 47 31` when done. Discard the test world.
