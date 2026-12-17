# The solid at X=22 stops the tool at X=21 and the barrel at X=20.
execute if block 20 82 90 barrel if block 21 82 90 everforge:advanced_mechanical_tree_harvester if block 22 82 90 netherrack run say PASS_tree_collision
execute if block 5 82 90 air if block 6 82 90 warped_fungus if block 6 81 90 warped_nylium if block 7 82 90 air if block 8 82 90 air if block 18 82 90 air if block 18 83 90 air run say PASS_tree_plants
execute if block 12 82 90 air if block 12 86 90 air if block 12 87 90 air if block 13 86 90 shroomlight run say PASS_tree_crown
execute if data block 20 82 90 Items[{id:"minecraft:warped_stem",count:5}] if data block 20 82 90 Items[{id:"minecraft:warped_wart_block",count:2}] unless data block 20 82 90 Items[{id:"create:filter"}] run say PASS_tree_storage
execute if data block 21 82 90 Filter.components."create:filter_items"[{item:{id:"minecraft:shroomlight"}}] run say PASS_tree_filter
