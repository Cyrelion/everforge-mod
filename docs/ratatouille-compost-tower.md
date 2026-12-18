# Ratatouille Compost Tower compatibility

Everforge's optional mixins allow a server administrator to disable the height-dependent extraction of compost output fluids. Other Ratatouille processing and the visual liquid layers remain unchanged. No Ratatouille compile-time dependency or redistributed JAR is needed.

## Configuration

Start the server once with the updated Everforge Mod. Locate the NeoForge SERVER config named `everforge-compost-server.toml` (normally in the world's `serverconfig` directory on Minecraft 1.21.1). Set:

```toml
[compostTower]
enableFluidStratification = false
```

Restart the test server after changing the value. The default is `true` (unmodified Ratatouille behavior). Restore `true` and restart to roll back. The goggles still show the original visual layer output, not the unrestricted extraction policy.

The patch targets Ratatouille 1.4.1 for Minecraft 1.21.1, Modrinth version `dz4k9N24`. The published JAR (`create_ratatouille-1.21.1-1.4.1.jar`, SHA-1 `50a1b9ce5ce964b59d240d597ba517b85f9d2506`) was inspected with `javap`: both drain overloads store exactly one Fluid local (slot 5), and the shared BiMap plus copied index are present. This verifies the injection targets, not runtime Mixin application. Do not promote until the TEST acceptance below passes. It changes the selected fluid in both drain overloads and preserves Ratatouille's original amount accounting, simulation and callbacks. The internal `ratatouille:compost_fluid` remains non-extractable. Generic extraction prefers the largest eligible fluid, ties by tank ID. Targeted requests disregard height. The shared tank ID map also corrects the exposed tank count when new output fluids appear after a capability was created. With the setting enabled, neither mixin changes the original result. Both targets are optional (`@Pseudo`); an installed incompatible target with changed injection points should fail at startup rather than silently patch incorrectly.

## Acceptance on TEST (not production)

1. Start client and dedicated server with the installed Ratatouille JAR and default config; confirm existing height-based operation.
2. Set `enableFluidStratification = false` and restart. Connect separate filtered pipes and pumps for Compost Tea, Biogas and Compost Residue, all at the same tower height, each with a separate empty fluid tank. Confirm each receives only its filter fluid.
3. Connect before feeding compost mass, then start production. Verify every output becomes discoverable without reconnecting pipes; allow the fluid levels to fluctuate, then stop and restart input. Check sustained extraction rather than a brief burst.
4. Check an unfiltered pump never removes Compost Fluid, and a pipe filtered to Compost Fluid remains dry. With all output tanks empty/blocked, processing should stall normally, not delete or duplicate fluids.
5. Empty each output; ensure no ghost transfer, then resume processing. With a full destination tank, confirm that no fluid is consumed without delivery.
6. Restart with `true` and confirm extraction is height-dependent again. Start a test installation without Ratatouille and confirm Everforge still loads.
