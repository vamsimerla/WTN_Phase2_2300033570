# Image Assets & Attribution

All images served by NovaCart are stored **locally** inside `Capstone_Project/frontend/public/images/` so the storefront works 100% offline with zero broken links.

## Unique Studio Photography Included (Generated for NovaCart)
1. `hero-living.jpg` — Sunlit minimalist living room hero banner (warm ivory walls, forest green velvet armchair, brass lamp, walnut table).
2. `editorial-craft.jpg` — Artisan flat-lay banner (Belgian linen, forest ceramic bowl, brass scissors, dried eucalyptus).
3. `ceramic-pour-over.jpg` — Artisan Ceramic Pour-Over Set studio product shot.
4. `wireless-headphones.jpg` — Aura ANC Wireless Headphones studio product shot.
5. `cast-iron-skillet.jpg` — Enameled Cast Iron Dutch Oven studio product shot.
6. `bamboo-knife-block.jpg` — Japanese Damascus Chef Knife studio product shot.

## Honest Note on Remaining Catalog Products
Generation of additional unique studio photos hit a temporary quota limit after the 6 assets above. To prevent any broken links, the frontend `resolveImage()` helper in `src/utils/format.js` safely displays these 6 verified local photographs across the remaining catalog items.

If you would like unique photography for all 20 products before your faculty demo, download free Unsplash/Pexels photos (licensed for educational/commercial reuse), save them into `Capstone_Project/frontend/public/images/`, and update the matching `image_url` entries in `database/03_seed_data.sql` (or via the Admin → Product Management page).
