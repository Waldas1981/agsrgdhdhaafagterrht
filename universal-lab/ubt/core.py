"""Lab engine: runs the six-stage pipeline and produces a completion report.

Stages (spec 22.3):
  1. Environment preparation
  2. Project creation
  3. Building
  4. Launching
  5. Feature / unit testing
  6. Verification

Completion status (spec 22.8) is derived from the stage results.
"""

from __future__ import annotations

import os
import shutil
from dataclasses import dataclass, field
from typing import Dict, Optional

from .adapters.base import Adapter, ProjectProfile, StageResult, Status


@dataclass
class CompletionStatus:
    source_written: Status = Status.N_A
    deps_configured: Status = Status.N_A
    compiled: Status = Status.N_A
    artifact: Status = Status.N_A
    launched: Status = Status.N_A
    features_loaded: Status = Status.N_A
    unit_tests: Status = Status.N_A
    integration_tests: Status = Status.N_A
    e2e_tests: Status = Status.N_A
    regression_tests: Status = Status.N_A
    compatibility: Status = Status.N_A
    final_acceptance: Status = Status.N_A


@dataclass
class ProjectReport:
    adapter_id: str
    root: str
    profile: ProjectProfile
    stages: Dict[str, StageResult] = field(default_factory=dict)
    completion: CompletionStatus = field(default_factory=CompletionStatus)
    executable_here: bool = False
    overall: str = ""


class Lab:
    def __init__(self, adapter: Adapter, root: str):
        self.adapter = adapter
        self.root = os.path.abspath(root)
        os.makedirs(self.root, exist_ok=True)

    # --- Stage 1 ------------------------------------------------------
    def prepare_environment(self) -> StageResult:
        profile = self.adapter.profile()
        missing = []
        for t in profile.required_tools:
            t.check()
            if t.required and not t.available:
                missing.append(t.name)
        if missing:
            status = Status.UNVERIFIED if not self.adapter.executable_here else Status.FAIL
            detail = "Missing required tool(s): " + ", ".join(missing)
        else:
            status = Status.PASS
            detail = "All required tools present."
        return StageResult("prepare", status, detail,
                           log="; ".join(f"{t.name}={'yes' if t.available else 'no'}"
                                         for t in profile.required_tools))

    # --- Full pipeline ------------------------------------------------
    def run(self, create: bool = False) -> ProjectReport:
        report = ProjectReport(self.adapter.id, self.root, self.adapter.profile(),
                              executable_here=self.adapter.executable_here)

        report.stages["prepare"] = self.prepare_environment()

        if create:
            report.stages["create"] = self.adapter.create_project(self.root)
        else:
            report.stages["create"] = StageResult(
                "create", Status.SKIPPED, "Project already exists; not regenerated.")

        report.stages["build"] = self.adapter.build(self.root)
        report.stages["launch"] = self.adapter.launch(self.root)
        report.stages["test"] = self.adapter.test(self.root)
        report.stages["verify"] = self.adapter.verify(self.root)

        self._compute_completion(report)
        return report

    # --- Completion mapping (spec 22.8) -------------------------------
    def _compute_completion(self, report: ProjectReport) -> None:
        s = report.stages
        c = report.completion
        executable = report.executable_here

        def st(name: str) -> Status:
            r = s.get(name)
            return r.status if r else Status.N_A

        create_ok = st("create") in (Status.PASS,)
        build = st("build")
        launch = st("launch")
        test = st("test")

        # Source code written
        c.source_written = Status.PASS if create_ok else (
            Status.PASS if os.listdir(self.root) else Status.FAIL)

        # Dependencies configured — re-check the live environment so stale
        # construction-time availability is never reported.
        for t in report.profile.required_tools:
            t.check()
        if all(t.available for t in report.profile.required_tools if t.required):
            c.deps_configured = Status.PASS
        else:
            c.deps_configured = Status.UNVERIFIED if not executable else Status.FAIL

        # Compilation / build
        c.compiled = build

        # Build artifact generated
        if build == Status.PASS and s.get("build") and s["build"].artifacts:
            c.artifact = Status.PASS
        else:
            c.artifact = build if build != Status.PASS else Status.FAIL

        # Application launched
        c.launched = launch

        # Features loaded
        if executable and (launch == Status.PASS or test == Status.PASS):
            c.features_loaded = Status.PASS
        elif not executable:
            c.features_loaded = Status.UNVERIFIED
        else:
            c.features_loaded = Status.FAIL if launch == Status.FAIL else launch

        c.unit_tests = test
        c.integration_tests = test if executable else Status.UNVERIFIED if test == Status.UNVERIFIED else test
        c.regression_tests = test

        # End-to-end: launch + test
        if launch == Status.SKIPPED:
            c.e2e_tests = test
        elif executable and launch == Status.PASS and test == Status.PASS:
            c.e2e_tests = Status.PASS
        elif (launch, test) == (Status.UNVERIFIED, Status.UNVERIFIED):
            c.e2e_tests = Status.UNVERIFIED
        elif Status.FAIL in (launch, test):
            c.e2e_tests = Status.FAIL
        else:
            c.e2e_tests = launch if launch != Status.SKIPPED else test

        # Compatibility: verified for executable adapters that built+tested here.
        if executable and build == Status.PASS and test == Status.PASS:
            c.compatibility = Status.PASS
        elif not executable:
            c.compatibility = Status.UNVERIFIED
        else:
            c.compatibility = Status.FAIL if Status.FAIL in (build, test) else Status.UNVERIFIED

        # Final acceptance
        cats = [c.source_written, c.deps_configured, c.compiled, c.artifact,
                c.launched, c.features_loaded, c.unit_tests, c.integration_tests,
                c.e2e_tests, c.regression_tests, c.compatibility]
        if any(x == Status.FAIL for x in cats):
            c.final_acceptance = Status.FAIL
        elif any(x == Status.UNVERIFIED for x in cats):
            c.final_acceptance = Status.UNVERIFIED
        else:
            c.final_acceptance = Status.PASS

        report.overall = (
            "VERIFIED" if (executable and c.final_acceptance == Status.PASS)
            else "SCAFFOLDED (unverified — toolchain unavailable here)"
            if not executable else "FAILED")
