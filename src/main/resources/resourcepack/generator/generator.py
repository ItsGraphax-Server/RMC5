from json import dump
from PIL import Image

ROOT = r"."
NAMESPACE = "rmc5"
ITEMS = {
    "fire": {"type": "token", "rarity": "rare", "lang": "Fire Token"},
    "warden": {"type": "token", "rarity": "epic", "lang": "Warden Token"},
    "smelter": {"type": "token", "rarity": "rare", "lang": "Smelter Token"},
    "air": {"type": "token", "rarity": "rare", "lang": "Air Token"},
    "crab": {"type": "token", "rarity": "epic", "lang": "Crab Token"},
    "potion": {"type": "token", "rarity": "rare", "lang": "Potion Token"},
    "villager": {"type": "token", "rarity": "legendary", "lang": "Villager Token"},
    "heart": {"type": "token", "rarity": "mythic", "lang": "Heart Token"},
    "water": {"type": "token", "rarity": "rare", "lang": "Water Token"},
    "beacon": {"type": "token", "rarity": "epic", "lang": "Beacon Token"},
    "phantom": {"type": "token", "rarity": "rare", "lang": "Phantom Token"},
    "glitch": {"type": "token", "rarity": "mythic", "lang": "Glitch Token"},
    "noxium_ingot": {"type": "item", "lang": "Noxium Ingot"},
    "noxium_nugget": {"type": "item", "lang": "Noxium Sheet"},
    "dolphin_fin": {"type": "item", "lang": "Dolphin Fin"},
    "repairer": {"type": "item", "lang": "Token Repairer"},
    "blue_matter": {"type": "item", "lang": "Blue Matter"},
    "dark_matter": {"type": "item", "lang": "Dark Matter"},
    "golden_matter": {"type": "item", "lang": "Golden Matter"},
    "misc/bounty":  {"type": "atlas"},
    "misc/coins":  {"type": "atlas"},
    "misc/credit":  {"type": "atlas"},
    "misc/unknown": {"type": "atlas"}
}

lang = {
    "trader.onspawn.title": "A §bWandering Trader§r has spawned!",
    "trader.onspawn.subtitle": "Find him at spawn.",
    "command.token.noToken": "You don't have a Token equipped on this slot!",
    "command.token.broken": "This token is broken!",
    "command.token.onCooldown": "That token is on cooldown!",
    "error.maxCrafts": "You can't craft this Token anymore!",
    "command.pay.noSelfPay": "You can't pay yourself!",
    "command.pay.notEnoughCredits": "You don't have enough credits!",
    "command.pay.wrongVerify": "You must set the verify field to your current amount of credits!",
    "command.pay.paid": r"Paid %s %s credit(s)",
    "command.pay.received": r"Received %s credit(s) from %s!",
    "command.balance.balance": r"You have %s credit(s)."
}
atlas = {"sources": []}


def getItemModelForce(key: str, force: str):
    return {"model": {"type": "minecraft:model", "model": f"{NAMESPACE}:item/{force}"}}
def getItemModel(key: str) -> dict:
    return getItemModelForce(key, key)
def saveItemModelForce(key, force: str):
    with open(f"{ROOT}/assets/{NAMESPACE}/items/{key}.json", "w") as file:
        dump(getItemModelForce(key, force), file)
def saveItemModel(key: str):
    saveItemModelForce(key, key)


def getModel(key: str) -> dict:
    return {
        "parent": "item/generated",
        "textures": {"layer0": f"{NAMESPACE}:item/{key}"},
    }
def saveModel(key: str):
    with open(f"{ROOT}/assets/{NAMESPACE}/models/item/{key}.json", "w") as file:
        dump(getModel(key), file)

def saveLang(k, v):
    lang[f"{NAMESPACE}.{k}"] = v
def addSource(k):
    atlas["sources"].append(
        {"type": "single", "resource": f"rmc5:item/{k}", "sprite": f"rmc5/{k}"}
    )

def overlay(base_path, overlay_path):
    base = Image.open(base_path).convert("RGBA")
    overlay = Image.open(overlay_path).convert("RGBA")

    x = (base.width - overlay.width) // 2
    y = (base.height - overlay.height) // 2

    result = base.copy()
    result.alpha_composite(overlay, (x, y))

    return result


for k, v in ITEMS.items():
    match (v["type"]):
        case "item":
            saveItemModel(k)
            saveModel(k)
            saveLang(k, v["lang"])
            addSource(k)
        case "token":
            tokenUnbroken = overlay(f"{ROOT}/generator/assets/rarities/{v['rarity']}.png", f"{ROOT}/generator/assets/tokens/{k}.png")
            tokenUnbroken.save(f"{ROOT}/assets/rmc5/textures/item/token/{k}.png")
            tokenBroken = overlay(f"{ROOT}/generator/assets/rarities/broken.png", f"{ROOT}/generator/assets/tokens/{k}.png")
            tokenBroken.save(f"{ROOT}/assets/rmc5/textures/item/token_broken/{k}.png")
            
            saveItemModelForce(k, f"token/{k}")
            saveItemModelForce(f"{k}_broken", f"token_broken/{k}")
            saveModel(f"token/{k}")
            saveModel(f"token_broken/{k}")
            saveLang(k, v['lang'])
            saveLang(f"{k}_broken", f"Broken {v['lang']}")
            addSource(f"token/{k}")
            addSource(f"token_broken/{k}")
        case "atlas":
            addSource(k)

with open(f"{ROOT}/assets/{NAMESPACE}/lang/en_us.json", "w") as file:
    dump(lang, file)

with open(f"{ROOT}/assets/minecraft/atlases/items.json", "w") as file:
    dump(atlas, file)
