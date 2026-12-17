# Check after both machines have parked. Re-run after 20 seconds to check persistence.
execute if block 7 82 4 air if block 7 86 4 air if block 7 87 4 air if data block 28 82 4 Items[{id:"minecraft:warped_stem",count:5}] if data block 28 82 4 Items[{id:"minecraft:warped_wart_block",count:1}] run say PASS_native_saw_claim
execute if block 7 82 10 air if block 7 86 10 air if block 7 87 10 air if data block 28 82 10 Items[{id:"minecraft:warped_stem",count:5}] if data block 28 82 10 Items[{id:"minecraft:warped_wart_block",count:1}] run say PASS_tree_harvester_claim
execute if data block 29 82 10 Filter.components."create:filter_items"[{item:{id:"minecraft:warped_fungus"}}] run say PASS_claim_filter
