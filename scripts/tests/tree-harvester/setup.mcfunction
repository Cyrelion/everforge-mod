# Run in a disposable, loaded superflat area. See docs/tree-harvester.md.
fill 1 82 92 28 82 92 create:gantry_shaft[facing=east]
setblock 1 82 91 create:gantry_carriage[facing=north]
setblock 1 82 90 barrel
setblock 2 82 90 everforge:advanced_mechanical_tree_harvester[facing=east]{Filter:{id:"create:filter",count:1,components:{"create:filter_items":[{slot:0,item:{id:"minecraft:warped_fungus",count:1}},{slot:1,item:{id:"minecraft:warped_nylium",count:1}},{slot:2,item:{id:"minecraft:netherrack",count:1}},{slot:3,item:{id:"minecraft:shroomlight",count:1}}]}}}
fill 4 81 90 23 81 90 warped_nylium
setblock 5 82 90 warped_wart_block
setblock 6 82 90 warped_fungus
setblock 7 82 90 warped_roots
setblock 8 82 90 nether_sprouts
fill 12 82 90 12 86 90 warped_stem
setblock 12 87 90 warped_wart_block
setblock 13 86 90 shroomlight
setblock 18 82 90 twisting_vines
setblock 18 83 90 twisting_vines
setblock 22 82 90 netherrack
setblock 0 82 92 create:creative_motor[facing=east]{ScrollValue:-128}
