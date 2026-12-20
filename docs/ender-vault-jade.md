# Ender Vault tooltip (Jade)

## Scope and compatibility

Everforge targets Minecraft 1.21.1, NeoForge 21.1.250, Jade 15.10.6 and Create: Ender Link 1.4.1. The integration uses Jade's public item-storage extension API and NeoForge's existing server-side item-handler capability.

The provider is only registered when Jade and Create: Ender Link are installed and its Ender Vault block is present. Both client and server need the updated Everforge Mod and Jade to exchange and render the new provider. No changes are made to Create: Ender Link, Jade, the configured storage capacity, Ender Tanks, frequencies, or Create logistics.

Ender Link's default vault capacity is 27 slots per frequency; each linked vault exposes the same inventory. The tooltip measures actual occupied slots and total slots from the handler instead of hard-coding that capacity. Equal items with equal data components are combined for the display but occupied slots are counted before grouping. The percentage describes **occupied slots**, not the proportion of every stack's possible item count.

The client requests server data by matching the Ender Vault block ID because the original vault returns no item capability on the client. The server reads only the loaded target's current item handler using `getSlots()` and `getStackInSlot()`. All stacks used for aggregation are copies. No insertion, extraction, resize, forced chunk loading, separate packet channel or persistent cache is introduced.

Jade's normal item-storage display settings (including the detailed view and maximum displayed item types) still apply.

## Manual acceptance checks on TEST

Before testing, record the installed versions and create a backup or use a fresh test world.

1. Place an Ender Vault on a previously unused frequency. Look at it with Jade item storage enabled. Expect 0/27 slots (0%) even when empty.
2. Insert 65 cobblestone into the empty inventory. Expect 65 cobblestone and 2/27 slots (7%). Verify that merely looking at the block does not change item counts.
3. Insert two different items and two items of the same type with different components (e.g. distinct custom names). Verify distinct component variants remain distinct. Fill all slots and verify 27/27 (100%); check that 27 partially filled slots still report 100% occupied *slots*.
4. Place another vault with the same frequency. Both must show the same stock and occupancy, not double the capacity. Add/remove items at either and compare the other tooltip. Change one vault to a fresh frequency, then change it back; verify the tooltip follows the current frequency after Jade refreshes.
5. Extract items until empty; confirm 0/27 is shown again. Restart TEST and verify the inventory remains unchanged and both tooltips match.
6. Verify ordinary Create Item Vaults, Vibrant Vaults, chests and Ender Tanks behave as before; no duplicate tooltip or regression.
7. With Jade item storage disabled, verify the tooltip follows Jade's settings. Test a dedicated server and client without Jade, and a setup with Jade but without Ender Link; Everforge must still start without optional dependency errors.
8. Inspect server and client logs for Jade provider loading errors. Do not deploy to LIVE until the build and smoke checks pass.
