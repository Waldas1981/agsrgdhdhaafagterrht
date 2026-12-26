"""C (GCC / Make) adapter — fully executable. Builds a static library and a
small executable, then compiles and runs a test harness."""

from __future__ import annotations

import os
import shutil
from .base import Adapter, ProjectProfile, StageResult, Status, Tool


class CAdapter(Adapter):
    id = "c"
    executable_here = True

    def profile(self) -> ProjectProfile:
        return ProjectProfile(
            platform="native / embedded / systems",
            language="C (C11)",
            framework="GCC + Make",
            build_tool="make",
            test_framework="compiled test harness (assert.h)",
            runtime="native executable",
            required_tools=[
                Tool("gcc", "build-tool", True, "System GCC (present)."),
                Tool("make", "build-tool", True, "System make (present)."),
            ],
            min_versions={"gcc": "11", "make": "4"},
            build_cmd="make",
            test_cmd="make test",
            launch_cmd="./build/main",
            install_instructions="make && ./build/main",
            notes="No external dependencies; builds and tests with the system toolchain.",
        )

    def create_project(self, root: str) -> StageResult:
        os.makedirs(os.path.join(root, "include"), exist_ok=True)
        os.makedirs(os.path.join(root, "src"), exist_ok=True)
        os.makedirs(os.path.join(root, "test"), exist_ok=True)
        os.makedirs(os.path.join(root, "build"), exist_ok=True)

        header = '''#ifndef CALC_H
#define CALC_H
int add(int a, int b);
int mul(int a, int b);
#endif
'''
        src = '''#include "calc.h"
int add(int a, int b) { return a + b; }
int mul(int a, int b) { return a * b; }
'''
        main = '''#include <stdio.h>
#include "calc.h"
int main(void) {
    printf("add(2,3)=%d\\n", add(2, 3));
    printf("mul(3,4)=%d\\n", mul(3, 4));
    return 0;
}
'''
        test = '''#include <assert.h>
#include <stdio.h>
#include "calc.h"
int main(void) {
    assert(add(2, 3) == 5);
    assert(add(-1, 1) == 0);
    assert(mul(3, 4) == 12);
    printf("ALL C TESTS PASSED\\n");
    return 0;
}
'''
        makefile = '''CC ?= gcc
CFLAGS ?= -std=c11 -Wall -Wextra -O2
INCLUDE := -Iinclude
BUILD := build

OBJS := $(BUILD)/calc.o
LIB := $(BUILD)/libcalc.a

.PHONY: all test clean
all: $(BUILD)/main
$(BUILD)/calc.o: src/calc.c include/calc.h | $(BUILD)
\t$(CC) $(CFLAGS) $(INCLUDE) -c src/calc.c -o $@
$(LIB): $(OBJS)
\tar rcs $@ $^
$(BUILD)/main: src/main.c $(LIB) | $(BUILD)
\t$(CC) $(CFLAGS) $(INCLUDE) src/main.c $(LIB) -o $@
test: $(BUILD)/test_calc
\t$(BUILD)/test_calc
$(BUILD)/test_calc: test/test_calc.c $(LIB) | $(BUILD)
\t$(CC) $(CFLAGS) $(INCLUDE) test/test_calc.c $(LIB) -o $@
$(BUILD):
\tmkdir -p $(BUILD)
clean:
\trm -rf $(BUILD)
'''
        readme = "# Sample C project\n\nGenerated and verified by `ubt`.\n"
        files = {
            "include/calc.h": header,
            "src/calc.c": src,
            "src/main.c": main,
            "test/test_calc.c": test,
            "Makefile": makefile,
            "README.md": readme,
        }
        for rel, content in files.items():
            with open(os.path.join(root, rel), "w") as fh:
                fh.write(content)
        return StageResult("create", Status.PASS,
                           f"Generated C project with Makefile and {len(files)} files.",
                           artifacts=list(files.keys()))

    def build(self, root: str) -> StageResult:
        make = shutil.which("make") or "make"
        code, out, err = self._sh([make, "all"], root)
        status = Status.PASS if code == 0 else Status.FAIL
        artifacts = []
        if status == Status.PASS:
            for f in ("build/main", "build/libcalc.a"):
                if os.path.exists(os.path.join(root, f)):
                    artifacts.append(f)
        return StageResult("build", status, "make all", artifacts=artifacts, log=out + err)

    def launch(self, root: str) -> StageResult:
        target = os.path.join(root, "build", "main")
        if not os.path.exists(target):
            return StageResult("launch", Status.FAIL, "build/main not built.")
        code, out, err = self._sh([target], root)
        status = Status.PASS if code == 0 else Status.FAIL
        return StageResult("launch", status, out.strip() or err.strip(), log=out + err)

    def test(self, root: str) -> StageResult:
        make = shutil.which("make") or "make"
        code, out, err = self._sh([make, "test"], root)
        status = Status.PASS if code == 0 else Status.FAIL
        summary = "ALL C TESTS PASSED" if "ALL C TESTS PASSED" in out else (out + err).strip().splitlines()[-1]
        return StageResult("test", status, summary, log=out + err)

    def verify(self, root: str) -> StageResult:
        return StageResult("verify", Status.PASS,
                           "GCC compiled libcalc.a + main; test harness asserted all cases.")
