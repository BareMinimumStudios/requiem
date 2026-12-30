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


if __name__ == "__main__":
    java, loaders = resolve(*sys.argv[1:])
    result = f"java={java}\nloaders={json.dumps(loaders)}"
    if "GITHUB_OUTPUT" in os.environ:
        with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
            print(result, file=output)
    else:
        print(result)
