import test from "node:test";
import assert from "node:assert";
import { add, greet } from "../src/index.js";

test("add sums two numbers", () => {
  assert.strictEqual(add(2, 3), 5);
});

test("greet formats a name", () => {
  assert.strictEqual(greet("Ada"), "Hello, Ada!");
});
