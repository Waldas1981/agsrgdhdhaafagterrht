"""Human-readable reporting for lab runs (console + markdown)."""

from __future__ import annotations

from .core import ProjectReport, CompletionStatus
from .adapters.base import Status

_STAGE_LABELS = {
    "prepare": "1. Environment preparation",
    "create": "2. Project creation",
    "build": "3. Building",
    "launch": "4. Launching",
    "test": "5. Feature / unit testing",
    "verify": "6. Verification",
}

_COMPLETION_LABELS = {
    "source_written": "Source code written",
    "deps_configured": "Dependencies configured",
    "compiled": "Compilation successful",
    "artifact": "Build artifact generated",
    "launched": "Application launched",
    "features_loaded": "Features loaded",
    "unit_tests": "Unit tests passed",
    "integration_tests": "Integration tests passed",
    "e2e_tests": "End-to-end tests passed",
    "regression_tests": "Regression tests passed",
    "compatibility": "Compatibility verified",
    "final_acceptance": "Final acceptance criteria",
}

_ICON = {
    Status.PASS: "PASS ",
    Status.FAIL: "FAIL ",
    Status.UNVERIFIED: "UNVFD",
    Status.SKIPPED: "SKIP ",
    Status.N_A: "N/A  ",
}


def render_console(report: ProjectReport) -> str:
    lines = []
    p = report.profile
    lines.append("=" * 78)
    lines.append(f"ADAPTER : {report.adapter_id}   [{ 'EXECUTABLE' if report.executable_here else 'SCAFFOLD' }]")
    lines.append(f"ROOT    : {report.root}")
    lines.append(f"PLATFORM: {p.platform} | LANG: {p.language} | FW: {p.framework}")
    lines.append(f"BUILD   : {p.build_cmd}")
    lines.append(f"TEST    : {p.test_cmd}")
    lines.append("-" * 78)
    for key, label in _STAGE_LABELS.items():
        r = report.stages.get(key)
        if not r:
            continue
        icon = _ICON.get(r.status, r.status.value)
        lines.append(f"[{icon}] {label}")
        if r.detail:
            lines.append(f"        {r.detail}")
        if r.artifacts:
            lines.append(f"        artifacts: {', '.join(r.artifacts[:6])}"
                         + (" ..." if len(r.artifacts) > 6 else ""))
        if r.log and r.status in (Status.FAIL, Status.UNVERIFIED):
            for ln in r.log.strip().splitlines()[-6:]:
                lines.append(f"        | {ln}")
    lines.append("-" * 78)
    lines.append("COMPLETION STATUS (spec 22.8):")
    for attr, label in _COMPLETION_LABELS.items():
        st: Status = getattr(report.completion, attr)
        lines.append(f"  [{_ICON.get(st, str(st)).strip():5}] {label}")
    lines.append("-" * 78)
    lines.append(f"OVERALL : {report.overall}")
    lines.append("=" * 78)
    return "\n".join(lines)


def render_markdown(report: ProjectReport) -> str:
    p = report.profile
    out = [f"## `{report.adapter_id}` — {p.platform}",
           "",
           f"- **Language:** {p.language}  ",
           f"- **Framework:** {p.framework}  ",
           f"- **Build:** `{p.build_cmd}`  ",
           f"- **Test:** `{p.test_cmd}`  ",
           f"- **Executable here:** {'yes' if report.executable_here else 'no'}",
           "",
           "### Pipeline stages",
           "",
           "| Stage | Status | Detail |",
           "|-------|--------|--------|"]
    for key, label in _STAGE_LABELS.items():
        r = report.stages.get(key)
        if not r:
            continue
        detail = (r.detail or "").replace("|", "\\|").replace("\n", " ")
        out.append(f"| {label} | {r.status.value} | {detail} |")
    out += ["", "### Completion (spec 22.8)", "",
            "| Criterion | Status |",
            "|-----------|--------|"]
    for attr, label in _COMPLETION_LABELS.items():
        st: Status = getattr(report.completion, attr)
        out.append(f"| {label} | {st.value} |")
    out += ["", f"**Overall:** {report.overall}", ""]
    return "\n".join(out)
