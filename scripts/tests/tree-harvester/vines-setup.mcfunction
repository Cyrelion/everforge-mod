# Disposable superflat world only. See docs/tree-harvester.md.
gamerule randomTickSpeed 0
fill 1 82 2 28 82 2 create:gantry_shaft[facing=east]
setblock 1 82 1 create:gantry_carriage[facing=north]
setblock 1 82 0 barrel
setblock 2 82 0 everforge:advanced_mechanical_tree_harvester[facing=east]{Filter:{id:"create:filter",count:1,components:{"create:filter_items":[{slot:0,item:{id:"minecraft:warped_fungus",count:1}},{slot:1,item:{id:"minecraft:warped_nylium",count:1}},{slot:2,item:{id:"minecraft:netherrack",count:1}}],"create:filter_items_blacklist":false}}}
fill 4 81 0 10 81 0 warped_nylium
setblock 5 82 0 twisting_vines[age=25]
setblock 7 82 0 twisting_vines[age=25]
setblock 7 83 0 twisting_vines[age=25]
setblock 7 84 0 twisting_vines[age=25]
setblock 7 83 0 twisting_vines_plant
setblock 7 82 0 twisting_vines_plant
setblock 9 82 0 warped_fungus
setblock 13 83 0 netherrack
setblock 13 82 0 weeping_vines[age=25]
setblock 15 83 0 netherrack
setblock 15 82 0 weeping_vines[age=25]
setblock 15 81 0 weeping_vines[age=25]
setblock 15 80 0 weeping_vines[age=25]
setblock 15 81 0 weeping_vines_plant
setblock 15 82 0 weeping_vines_plant
setblock 22 82 0 netherrack
fill 1 82 8 28 82 8 create:gantry_shaft[facing=east]
setblock 1 82 7 create:gantry_carriage[facing=north]
setblock 1 82 6 barrel
setblock 2 82 6 everforge:advanced_mechanical_tree_harvester[facing=east]{Filter:{id:"create:filter",count:1,components:{"create:filter_items":[{slot:0,item:{id:"minecraft:twisting_vines",count:1}},{slot:1,item:{id:"minecraft:weeping_vines",count:1}},{slot:2,item:{id:"minecraft:warped_fungus",count:1}},{slot:3,item:{id:"minecraft:warped_nylium",count:1}},{slot:4,item:{id:"minecraft:netherrack",count:1}}],"create:filter_items_blacklist":false}}}
fill 4 81 6 10 81 6 warped_nylium
setblock 5 82 6 twisting_vines[age=25]
setblock 7 82 6 twisting_vines[age=25]
setblock 7 83 6 twisting_vines[age=25]
setblock 7 84 6 twisting_vines[age=25]
setblock 7 83 6 twisting_vines_plant
setblock 7 82 6 twisting_vines_plant
setblock 9 82 6 warped_fungus
setblock 13 83 6 netherrack
setblock 13 82 6 weeping_vines[age=25]
setblock 15 83 6 netherrack
setblock 15 82 6 weeping_vines[age=25]
setblock 15 81 6 weeping_vines[age=25]
setblock 15 80 6 weeping_vines[age=25]
setblock 15 81 6 weeping_vines_plant
setblock 15 82 6 weeping_vines_plant
setblock 22 82 6 netherrack
fill 1 82 14 28 82 14 create:gantry_shaft[facing=east]
setblock 1 82 13 create:gantry_carriage[facing=north]
setblock 1 82 12 barrel
setblock 2 82 12 everforge:advanced_mechanical_tree_harvester[facing=east]
fill 4 81 12 10 81 12 warped_nylium
setblock 5 82 12 twisting_vines[age=25]
setblock 7 82 12 twisting_vines[age=25]
setblock 7 83 12 twisting_vines[age=25]
setblock 7 84 12 twisting_vines[age=25]
setblock 7 83 12 twisting_vines_plant
setblock 7 82 12 twisting_vines_plant
setblock 9 82 12 warped_fungus
setblock 13 83 12 netherrack
setblock 13 82 12 weeping_vines[age=25]
setblock 15 83 12 netherrack
setblock 15 82 12 weeping_vines[age=25]
setblock 15 81 12 weeping_vines[age=25]
setblock 15 80 12 weeping_vines[age=25]
setblock 15 81 12 weeping_vines_plant
setblock 15 82 12 weeping_vines_plant
setblock 22 82 12 netherrack
# Slow fourth lane: pre-grown chain, leave the motor disconnected for the base-only test.
fill 1 82 20 28 82 20 create:gantry_shaft[facing=east]
setblock 1 82 19 create:gantry_carriage[facing=north]
setblock 1 82 18 barrel
setblock 2 82 18 everforge:advanced_mechanical_tree_harvester[facing=east]{Filter:{id:"create:filter",count:1,components:{"create:filter_items":[{slot:0,item:{id:"minecraft:warped_nylium",count:1}},{slot:1,item:{id:"minecraft:netherrack",count:1}}],"create:filter_items_blacklist":false}}}
fill 4 81 18 21 81 18 warped_nylium
setblock 10 82 18 twisting_vines[age=25]
setblock 10 83 18 twisting_vines[age=25]
setblock 10 84 18 twisting_vines[age=25]
setblock 10 83 18 twisting_vines_plant
setblock 10 82 18 twisting_vines_plant
setblock 22 82 18 netherrack
setblock 0 82 2 create:creative_motor[facing=east]{ScrollValue:-128}
setblock 0 82 8 create:creative_motor[facing=east]{ScrollValue:-128}
setblock 0 82 14 create:creative_motor[facing=east]{ScrollValue:-128}
