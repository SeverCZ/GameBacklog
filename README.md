# GameBacklog

GameBacklog je Android aplikace pro správu osobní knihovny videoher.
Hry vyhledává ve veřejném RAWG API a uživatel si je ukládá jako plánované, rozehrané nebo dokončené, s vlastním hodnocením a poznámkami.
Aplikace je napsaná v Kotlinu a Jetpack Compose a knihovna je díky lokální databázi Room dostupná i offline.

## Nastavení RAWG API klíče

1. Získej klíč zdarma na [rawg.io/apidocs](https://rawg.io/apidocs).
2. Do souboru `local.properties` v kořenu projektu přidej řádek `RAWG_API_KEY=tvuj_klic`.
3. Sestav aplikaci znovu.
