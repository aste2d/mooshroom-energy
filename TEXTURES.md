# Head textures

**All 56 approved appearances** are published, verified and embedded in the release. This includes the final brown-egg and turtle-egg Sandwich textures. Minecraft 1.21.4 registers only the egg variants available in that version.

The publication uses the 38 signed PNGs in `texture-work/redraw-signed/uv` and the 18 Sandwich v2 PNGs in `texture-work/sandwiches-v2/uv`. The approved display is [cafe-display-compact.svg](docs/assets/cafe-display-compact.svg). Historical working sets remain in the local source workspace for provenance.

Every uploaded PNG is checked against its reviewed manifest SHA-256. After generation, the exact skin served by `textures.minecraft.net` is downloaded and both head layers are compared pixel by pixel, including transparency. Results and real URLs are in `texture-work/publication-state.json`; verified downloads are in `texture-work/published-verification`.

The base and outer shells retain their original UV layout. Energy cans retain the M on the front. The historical aste signature stays in its original skin-file location outside the head UV faces; it does not appear on the food model. Original references and contributors remain documented in [CREDITS.md](CREDITS.md).

The 57th registered ID, `aste:cocktail_iced`, is retained for saved-item compatibility and uses the ice-tier appearance. Newly obtained items use the published catalog. Saved inventory and placed items upgrade to the new textures while retaining names, fillings, ice and potion payloads.

The server sends normal player-head profiles through Polymer. Vanilla clients download the skins from Minecraft’s texture service; no client mod or resource pack is needed. On first viewing, skins can take a moment to load.

## Reproduce and resume

- `python tools/publish_textures.py` validates exactly these 56 approved files without network requests.
- `python tools/publish_textures.py --upload` sends only the reviewed PNGs to the [MineSkin V2 queue](https://docs.mineskin.org/docs/mineskin-api/queue-skin-generation/), using unlisted visibility. Uploading is an explicit operation, never part of a build.
- Jobs are sequential, respect server rate limits, and save resumable checkpoints. `MINESKIN_API_KEY` is optional; credentials are never logged or packaged.
- `python tools/update_catalog.py` embeds the verified profiles and regenerates advancement icons; rebuild afterwards.

For a server-specific replacement, `config/mooshroom-energy-textures.json` can map item IDs to a real `https://textures.minecraft.net/texture/...` URL or a base64 textures property. Restart after changing it. This override does not upload a local PNG.

GitHub and Modrinth publication are separate from texture hosting and have not been performed.
