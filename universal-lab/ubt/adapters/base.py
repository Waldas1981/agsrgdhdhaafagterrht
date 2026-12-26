"""Adapter interfaces and shared data models.

Every platform the lab supports is described by a :class:`ProjectProfile` and a
concrete :class:`Adapter` that knows how to create / build / test / launch it.

Adapters fall into two classes:

* *Executable* adapters run their full pipeline in the current environment.
* *Scaffold* adapters emit a correct project skeleton, the official build
  script, an automated test plan and exact setup instructions, but record their
  execution stages as ``UNVERIFIED`` when the required toolchain cannot be
  installed here (see spec section 22.7).
"""

from __future__ import annotations

import shutil
from dataclasses import dataclass, field
from enum import Enum
from typing import List, Optional


class Status(str, Enum):
    """Outcome of a single pipeline stage."""

    PASS = "PASS"
    FAIL = "FAIL"
    UNVERIFIED = "UNVERIFIED"   # required toolchain not available in this env
    SKIPPED = "SKIPPED"
    N_A = "N/A"


@dataclass
class Tool:
    """A piece of tooling an adapter depends on."""

    name: str
    kind: str                       # language | runtime | build-tool | sdk
    required: bool
    how_to_install: str            # human + machine readable instructions
    available: bool = False
    detected_version: Optional[str] = None

    def check(self) -> None:
        self.available = shutil.which(self.name) is not None


@dataclass
class ProjectProfile:
    """Static description of what a project needs, per spec 22.1."""

    platform: str
    language: str
    framework: str
    build_tool: str
    test_framework: str
    runtime: str
    required_tools: List[Tool]
    min_versions: dict = field(default_factory=dict)
    build_cmd: str = ""
    test_cmd: str = ""
    launch_cmd: str = ""
    install_instructions: str = ""
    notes: str = ""

    def all_tools_available(self) -> bool:
        return all(t.available for t in self.required_tools if t.required)


@dataclass
class StageResult:
    """Result of running one of the six pipeline stages for one project."""

    stage: str
    status: Status
    detail: str = ""
    artifacts: List[str] = field(default_factory=list)
    log: str = ""


class Adapter:
    """Base class every platform adapter inherits from."""

    #: Short adapter id used on the command line and in reports.
    id: str = "base"

    #: ``True`` when this adapter can execute its full pipeline here.
    executable_here: bool = False

    def profile(self) -> ProjectProfile:
        raise NotImplementedError

    # --- Pipeline hooks -------------------------------------------------
    def create_project(self, root: str) -> StageResult:
        """Stage 2: generate the correct project structure."""
        raise NotImplementedError

    def build(self, root: str) -> StageResult:
        """Stage 3: compile / package."""
        raise NotImplementedError

    def launch(self, root: str) -> StageResult:
        """Stage 4: start the application / test environment."""
        return StageResult("launch", Status.SKIPPED, "No launch step defined.")

    def test(self, root: str) -> StageResult:
        """Stage 5: run feature / unit / integration tests."""
        raise NotImplementedError

    def verify(self, root: str) -> StageResult:
        """Stage 6: produce evidence-based verification."""
        return StageResult("verify", Status.SKIPPED, "No extra verification.")

    # --- Helpers -------------------------------------------------------
    @staticmethod
    def _sh(cmd: List[str], cwd: str) -> "tuple[int, str, str]":
        """Run a command, return (returncode, stdout, stderr)."""
        import subprocess

        proc = subprocess.run(
            cmd, cwd=cwd, text=True, capture_output=True,
            timeout=600, env={**__import__("os").environ},
        )
        return proc.returncode, proc.stdout, proc.stderr


class ScaffoldAdapter(Adapter):
    """Adapter for a platform whose toolchain is NOT installable in this sandbox.

    It still produces a correct, runnable project skeleton and the official
    build script, but every execution stage is recorded as ``UNVERIFIED`` with
    the exact commands a human must run (spec section 22.7).
    """

    executable_here = False

    def _missing(self) -> str:
        tools = [t.name for t in self.profile().required_tools if t.required and not t.available]
        return ", ".join(tools) or "unknown tool"

    def build(self, root: str) -> StageResult:
        p = self.profile()
        return StageResult(
            "build", Status.UNVERIFIED,
            f"Toolchain unavailable here ({self._missing()}). Run: {p.build_cmd}",
            log=p.install_instructions,
        )

    def launch(self, root: str) -> StageResult:
        p = self.profile()
        return StageResult(
            "launch", Status.UNVERIFIED,
            f"Cannot launch here. On a configured machine run: {p.launch_cmd}",
        )

    def test(self, root: str) -> StageResult:
        p = self.profile()
        return StageResult(
            "test", Status.UNVERIFIED,
            f"Cannot execute tests here. On a configured machine run: {p.test_cmd}",
        )

    def verify(self, root: str) -> StageResult:
        p = self.profile()
        return StageResult(
            "verify", Status.UNVERIFIED,
            f"Feature tests require {self._missing()}. Setup: {p.install_instructions}",
        )
