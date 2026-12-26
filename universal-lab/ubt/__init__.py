"""Universal Build & Test Lab (ubt).

A modular framework implementing the six-stage create -> build -> launch ->
test -> verify pipeline described in the project specification, with a
per-platform adapter architecture.

This package is intentionally dependency-light so it can run anywhere Python 3
is available. Adapter-specific tooling (compilers, sdks) is detected at run time.
"""

__version__ = "1.0.0"
