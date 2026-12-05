# Gộp KoraQuest RSP vào Nexo / ItemsAdder / CraftEngine

## 1. Dùng Standalone (Không cần plugin pack)
1. Tải file `KoraQuest-RSP-1.21.11.zip` lên host (MC-Packs / GitHub Releases / Cloudflare R2).
2. Điền URL và mã `resource-pack-sha1` vào `server.properties`.
3. Mở `plugins/KoraQuest/config.yml` và đổi:
   ```yaml
   resource-pack:
     enabled: true
   ```
4. Chạy `/quest admin reload`.

## 2. Gộp vào Nexo / ItemsAdder / CraftEngine
- **Nexo**: Copy toàn bộ thư mục `assets/koraquest/` vào `plugins/Nexo/pack/external_packs/koraquest/assets/koraquest/` rồi chạy `/nexo reload pack`.
- **ItemsAdder**: Copy thư mục `assets/koraquest/` vào `plugins/ItemsAdder/contents/koraquest/resourcepack/assets/koraquest/` rồi chạy `/iazip`.
- **CraftEngine**: Copy thư mục `assets/koraquest/` vào `plugins/CraftEngine/resources/koraquest/resourcepack/assets/koraquest/` rồi chạy `/ce reload`.

Sau đó bật `resource-pack.enabled: true` trong `plugins/KoraQuest/config.yml` và chạy `/quest admin reload`.
