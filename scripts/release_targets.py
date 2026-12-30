"""Resolve compatible release pairs for local builds and GitHub Actions."""
import json
import os
import sys

# Game version -> (Java runtime, loader paired with Fabric)
TARGETS = {
    "1.20.1": (17, "forge"),
    "1.21.1": (21, "neoforge"),
    "26.3": (25, "neoforge"),
    "26.4": (25, "neoforge"),
    "26.4.1": (25, "neoforge"),
}


def resolve(minecraft, loader="all"):
    if minecraft not in TARGETS:
        raise SystemExit(f"Unsupported Minecraft target: {minecraft}")
    java, other = TARGETS[minecraft]
    loaders = ("fabric", other)
    if loader != "all" and loader not in loaders:
        raise SystemExit(f"Minecraft {minecraft} requires fabric or {other}, got {loader}")
    return java, loaders if loader == "all" else (loader,)


def matrix(minecraft, loader):
    games = list(TARGETS) if minecraft == "all" else [minecraft]
    pairs = []
    for game in games:
        if minecraft == "all" and loader in {"forge", "neoforge"} and loader != TARGETS[game][1]:
            continue
        java, loaders = resolve(game, loader)
        pairs.extend(dict(game=game, java=java, loader=name) for name in loaders)
    return pairs


if __name__ == "__main__":
    pairs = matrix(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else "all")
    games = list(dict.fromkeys(pair["game"] for pair in pairs))
    result = f"games={json.dumps(games)}\npairs={json.dumps(pairs)}"
    if "GITHUB_OUTPUT" in os.environ:
        with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
            print(result, file=output)
    else:
        print(result)
