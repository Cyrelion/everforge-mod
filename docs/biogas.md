# Biogas für den Straw-Brenner · geplant für 0.6.0

Basis ist main e20810f einschließlich Tree Harvester (PR #6). Die Änderung besteht ausschließlich aus einem Rezept und dieser Dokumentation.

## Befund

[Create Crafts & Additions, Minecraft 1.21.1](https://github.com/mrh0/createaddition/tree/5be271b84797d20678b72cd704c2d39b989b4f2b/src/main/java/com/mrh0/createaddition) ersetzt in GameEvents beim Einsatz des Straw den normalen Brenner durch den Liquid Blaze Burner. LiquidBlazeBurnerBlockEntity.find fragt den RecipeManager mit 1.000 mB ab. LiquidBurningRecipe.matches prüft den SizedFluidIngredient. LiquidBurningRecipeParams liest burn_time und standardmäßig superheated=false. Der Abgleich mit dem [1.7.2-Binary](https://cdn.modrinth.com/data/kU1G12Nn/versions/hsjVajlP/createaddition-1.7.2.jar) bestätigt die Zehntelung. Die Addon-Version der Zielinstallation ist unbekannt.

[Ratatouille 1.4.1 für 1.21.1](https://cdn.modrinth.com/data/XM0ifg8q/versions/dz4k9N24/create_ratatouille-1.21.1-1.4.1.jar) registriert in org.forsteri.ratatouille.entry.CRFuels per FurnaceFuelBurnTimeEvent für CRFluids.BIO_GAS.getBucket() 4.000 Ticks (javap -p -c). Das Emptying-Rezept liefert 1.000 mB ratatouille:bio_gas. Das mitgelieferte Rezept data/createaddition/recipes/liquid_burning/bio_gas.json gibt ebenfalls 4.000 an, liegt aber im alten Pluralverzeichnis. Sein Tag c:bio_gas enthält nur ratatouille:flowing_bio_gas.

## Integration

everforge:liquid_burning/bio_gas nutzt die öffentliche Datapack-Schnittstelle createaddition:liquid_burning im Verzeichnis recipe. neoforge:single begrenzt das Rezept auf das Bucket-Fluid. Beide Mods müssen geladen sein. Ein Tag allein liefert keine Brenndauer. Die Kapazitätskonfiguration des Brenners registriert keine Brennstoffe. Ein Java-Hook ist unnötig. Der Zahlenwert ist statisch und muss bei Updates oder Modpack-Overrides erneut verglichen werden.

burningTick verarbeitet serverseitig je 100 mB für 400 Ticks normale Hitze. Zehn Schritte ergeben 200 Sekunden bei 20 TPS. Die gemessenen 288 Sekunden sind ungeklärt. Für den Vergleich Spielticks und anfängliche Restwärme erfassen. Das Addon verwaltet Tank, Nachfüllen und Speicherung (TankContent, fuelLevel, burnTimeRemaining). Beim Wechsel der Heizstufe ersetzt es die Restzeit. Daher auch den Wechsel von Spezialbrennstoff gesondert prüfen.

## Ausstehende Serverabnahme

1. Mit leerem Straw-Brenner, Fluid Pipe und Mechanical Pump 99 mB zuführen. Keine Verbrennung erwarten. 1 mB ergänzen und 400 Ticks inklusive bereits verstrichener Ticks prüfen.
2. Weitere 900 mB zuführen. Gesamtdauer mit einem Bucket am frischen normalen Brenner vergleichen. Bei dauernder Zufuhr über die Wärmekapazität hinaus Tank und Restzeit protokollieren. Pro 100 mB Verbrauch müssen 400 Ticks gutgeschrieben werden.
3. Mit Restwärme und Tankinhalt speichern und neu starten. Vorher und nachher Tank plus Restzeit unter Berücksichtigung der gelaufenen Ticks vergleichen.
4. Lava separat gegen unveränderte Installation testen. Jeweils ohne eines der Addons starten und auf Rezeptfehler prüfen.
