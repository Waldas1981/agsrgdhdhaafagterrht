"""Adapter registry and project-type detection (spec 22.1 / 22.2)."""

from __future__ import annotations

import os
from typing import Dict, Optional, Type

from .base import Adapter
from .python_adapter import PythonAdapter
from .node_adapter import NodeAdapter
from .typescript_adapter import TypeScriptAdapter
from .c_adapter import CAdapter
from .java_fabric_adapter import JavaFabricAdapter
from .go_adapter import GoAdapter
from .rust_adapter import RustAdapter
from .csharp_adapter import CSharpAdapter
from .browser_extension_adapter import BrowserExtensionAdapter
from .unity_adapter import UnityAdapter
from .unreal_adapter import UnrealAdapter
from .godot_adapter import GodotAdapter

# Order matters: more specific markers first.
_REGISTRY: Dict[str, Type[Adapter]] = {
    "minecraft-fabric": JavaFabricAdapter,
    "typescript": TypeScriptAdapter,
    "node": NodeAdapter,
    "python": PythonAdapter,
    "c": CAdapter,
    "godot": GodotAdapter,
    "unity": UnityAdapter,
    "unreal": UnrealAdapter,
    "csharp": CSharpAdapter,
    "browser-extension": BrowserExtensionAdapter,
    "rust": RustAdapter,
    "go": GoAdapter,
}


def all_adapters() -> Dict[str, Type[Adapter]]:
    return dict(_REGISTRY)


def get_adapter(adapter_id: str) -> Adapter:
    if adapter_id not in _REGISTRY:
        raise KeyError(f"Unknown adapter: {adapter_id}")
    return _REGISTRY[adapter_id]()


def detect_adapter(root: str) -> Optional[str]:
    """Return an adapter id based on file markers in *root*, or None."""
    def has(name: str) -> bool:
        return os.path.exists(os.path.join(root, name))

    def any_ext(ext: str) -> bool:
        for base, _, names in os.walk(root):
            if any(n.endswith(ext) for n in names):
                return True
        return False

    if has("build.gradle") or has("src/main/resources/fabric.mod.json"):
        return "minecraft-fabric"
    if has("tsconfig.json") or any_ext(".ts"):
        return "typescript"
    if has("package.json"):
        return "node"
    if has("pyproject.toml") or has("setup.py") or has("setup.cfg"):
        return "python"
    if has("Makefile") or has("CMakeLists.txt") or any_ext(".c"):
        return "c"
    if has("Cargo.toml"):
        return "rust"
    if has("go.mod"):
        return "go"
    if has("manifest.json"):
        return "browser-extension"
    if has("ProjectSettings/ProjectVersion.txt") or any_ext(".unity"):
        return "unity"
    if any_ext(".uproject"):
        return "unreal"
    if has("*.sln") or any_ext(".csproj"):
        return "csharp"
    if has("project.godot"):
        return "godot"
    if any_ext(".py"):
        return "python"
    return None
