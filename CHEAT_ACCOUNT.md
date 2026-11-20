# Cheat account

```
username: CHEAT
password: cheat
```

Character: **FIGHTER** · Player ID: `CHEAT1`

The account is already in the local Derby database (`Player_account`).

## What it has

| | |
|---|---|
| Level | 99 |
| HP | 202 / 202 |
| Strength / Dexterity | 99 / 99 |
| Coins | 99,999 |
| Start position | town, map 0, tile 28/30 (open road, connects to the north exit) |
| Dungeon access | Winter, Forest, Cave, Cliff and Desert tickets |
| Keys | `key`, `forestKey`, `caveKey`, `cliffKey`, `winterKey`, `desertKey` |
| Gear | sword, Blue Shield, boots, Woodcutter's Axe, Lantern |
| Potions | 10 each of red, blue, orange and purple |

Tickets are only checked at the dungeon entrances, never consumed, so one of
each unlocks every map for the whole run.

The inventory is exactly 20 slots — the game's maximum.

## Recreate / reset it

Start Derby first (VS Code task **Start Derby**), then:

```powershell
$jdk = 'C:\Users\admin\jdks\temurin21\jdk-21.0.13+9'
& "$jdk\bin\javac.exe" -d tools\classes tools\CreateCheatAccount.java
& "$jdk\bin\java.exe" -cp "tools\classes;lib\*" CreateCheatAccount
```

The seeder is idempotent: it deletes the old `CHEAT1` rows and inserts a fresh
account. It does not touch other users.

## Verify the login path

`tools/CheatLoginTest.java` calls the same `UI.getUserCharacter()` and
`SaveLoad.loadFromDatabase()` methods the login screen uses, checks all five
tickets and saves a screenshot to `tools/cheat-login.png`:

```powershell
& "$jdk\bin\javac.exe" -d tools\classes -cp "bin;lib\*" tools\CheatLoginTest.java
& "$jdk\bin\java.exe" -cp "tools\classes;bin;lib\*" CheatLoginTest
```
