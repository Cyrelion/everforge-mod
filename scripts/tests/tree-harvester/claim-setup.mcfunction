# Load and claim both chunks for the same owner first. See docs/tree-harvester.md.
fill 1 82 6 28 82 6 create:gantry_shaft[facing=east]
setblock 1 82 5 create:gantry_carriage[facing=north]
setblock 1 82 4 barrel
setblock 2 82 4 create:mechanical_saw[facing=east]
fill 7 82 4 7 86 4 warped_stem
setblock 7 87 4 warped_wart_block
fill 1 82 12 28 82 12 create:gantry_shaft[facing=east]
setblock 1 82 11 create:gantry_carriage[facing=north]
setblock 1 82 10 barrel
setblock 2 82 10 everforge:advanced_mechanical_tree_harvester[facing=east]{Filter:{id:"create:filter",count:1,components:{"create:filter_items":[{slot:0,item:{id:"minecraft:warped_fungus",count:1}},{slot:1,item:{id:"minecraft:warped_nylium",count:1}},{slot:2,item:{id:"minecraft:netherrack",count:1}}],"create:filter_items_blacklist":false}}}
data get block 2 82 10 Filter
fill 7 82 10 7 86 10 warped_stem
setblock 7 87 10 warped_wart_block
summon create:super_glue 2 82 4.5 {From:[-1.0d,0d,-0.5d],To:[1.0d,1d,0.5d]}
setblock 0 82 6 create:creative_motor[facing=east]{ScrollValue:-128}
setblock 0 82 12 create:creative_motor[facing=east]{ScrollValue:-128}
