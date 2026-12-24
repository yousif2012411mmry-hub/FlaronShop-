# FlaronShop 1.0.0

A configurable Bukkit/Spigot/Paper-style shop plugin with category menus, product menus, Vault transactions, and an in-game admin editor.

## Build

Requirements: JDK 8 or newer and Maven 3.8+.

```bash
mvn clean package
```

The plugin JAR is created at:

```text
target/FlaronShop-1.0.0.jar
```

You can also push this folder to GitHub; the included GitHub Actions workflow builds the JAR and publishes it as a workflow artifact.

## Install

1. Put `FlaronShop-1.0.0.jar` in the server's `plugins` folder.
2. Install Vault and a compatible economy provider (for example, an economy plugin that registers Vault's Economy service).
3. Restart the server.
4. Use `/shop`; administrators use `/shopadmin edit`.

## Admin controls

- `/shopadmin edit` opens the English editor.
- In the category list, left-click opens a category; right-click edits it.
- In a category editor, Shift + right-click a product to edit it.
- Hold an item in your hand before using Add Category, Add Product, or Change Icon / Material.
- Editor text inputs are entered in chat; type `cancel` to abort.
- `/shopadmin save` saves all category files; `/shopadmin reload` reloads config, messages, and categories from disk.

## Shop behavior

- Left-click a product to open the buy screen.
- Right-click a product to open the sell screen.
- Buy and sell availability are separately controlled by price and enable flags.
- A price of `-1` means that transaction type is unavailable.
- Category and product files are stored in `plugins/FlaronShop/shop/`.

## Compatibility notes

This project is compiled against the Spigot 1.8.8 API and uses Java 8-compatible source code. It is intended to maximize backwards API compatibility on Bukkit-derived servers, but this is **not a certification that every feature works on every server version**. Some items did not exist in Minecraft 1.8; where an old API has no matching material, the compatibility mapper uses a fallback item. Newer spawner item metadata is applied reflectively when the server exposes the required API. Test on the exact server versions you intend to support.

Folia compatibility and the full claimed range through Minecraft 26.3 have not been verified. The plugin uses the conventional Bukkit scheduler and legacy chat event API, so do not advertise it as Folia-ready without a dedicated Folia port and tests.

## Notes

- No automatic backups or transaction log files are created.
- The default product slots are sequential placeholders. They can be changed in the category YAML files or via the admin editor; they are not verified against a separate reference GUI screenshot.
- Vault is a soft dependency. Shop GUIs can open without Vault, but transactions are unavailable until an economy provider is registered. Selling can be globally disabled with `settings.selling.enabled: false` in `config.yml`.
