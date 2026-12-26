# Universal Build & Test Lab (`ubt`)

An implementation of the six-stage **create → build → launch → test → verify**
pipeline described in spec part 22, with a per-platform **adapter architecture**
(spec 22.1 / 22.2). It is built to genuinely *run* projects, not just emit source.

## What it does

For every requested project type the lab:

1. **Detects** the platform, language, framework, toolchain and test strategy
   (spec 22.1).
2. **Prepares** the environment — checks each required tool and version
   (spec 22.3 Stage 1).
3. **Creates** the correct project skeleton, config and assets (Stage 2).
4. **Builds** the real artifact — `py_compile`, `tsc`, `gcc`+`make`, Gradle,
   Cargo, `dotnet`, `go build`, etc. (Stage 3).
5. **Launches** the application / test environment and inspects logs (Stage 4).
6. **Tests** features with the platform-appropriate runner (Stage 5).
7. **Verifies** against the 12-point completion standard (spec 22.8) and emits
   an evidence-based report.

## Adapters

| Adapter | Platform | Executable here? |
|---------|----------|------------------|
| `python` | Python app/lib | ✅ builds + pytest |
| `node` | Node.js (JS) | ✅ `node --check` + `--test` |
| `typescript` | TypeScript | ✅ `tsc` + `node --test` |
| `c` | C (GCC+Make) | ✅ lib + test harness |
| `minecraft-fabric` | Minecraft Java mod (Fabric) | ⚠️ scaffold (JDK/Gradle/Maven blocked) |
| `go` | Go module | ⚠️ scaffold (Go dl blocked) |
| `rust` | Cargo crate | ⚠️ scaffold (rustup blocked) |
| `csharp` | .NET solution | ⚠️ scaffold (SDK blocked) |
| `browser-extension` | MV3 WebExtension | ⚠️ scaffold (needs browser host) |
| `unity` | Unity (C#) | ⚠️ scaffold (editor blocked) |
| `unreal` | Unreal (C++) | ⚠️ scaffold (engine blocked) |
| `godot` | Godot (GDScript) | ⚠️ scaffold (binary blocked) |

> **Note on the unverified adapters (spec 22.7):** this sandbox permits
> outbound traffic only to `github.com`, `registry.npmjs.org` and `pypi.org`.
> The JVM/Gradle/Fabric Maven, Go, Rust, .NET, Unity, Unreal and Godot
> download hosts are therefore unreachable, so those toolchains cannot be
> installed here. For each, the lab still produces a *correct* project skeleton
> and the official build/test commands, and labels every execution stage
> `UNVERIFIED` with the exact commands a developer must run on a configured
> machine. **No execution capability is invented.**

## Usage

```bash
cd universal-lab
python3 ubt.py list                       # show adapters
python3 ubt.py detect <dir>               # detect adapter for a project
python3 ubt.py run python samples/python-demo --create
python3 ubt.py run minecraft-fabric samples/minecraft-fabric-demo --create
python3 ubt.py all samples                # create + run every demo,
                                          # writes samples/BUILD_REPORT.md
```

## Output

* Console: per-stage PASS / FAIL / UNVFD (unverified) plus the 12-point
  completion matrix.
* `samples/BUILD_REPORT.md`: consolidated markdown evidence report.

## Extension (spec 22.9)

Add a new platform by subclassing `ubt.adapters.base.Adapter`
(or `ScaffoldAdapter` when the toolchain can't be installed here) and registering
it in `ubt/adapters/registry.py`. Each adapter supplies a `ProjectProfile`
(spec 22.1) and implements the six pipeline hooks.
