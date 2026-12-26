"use strict";
const test = require("node:test");
const assert = require("node:assert");
const { add, greet } = require("../src/index.js");

test("add sums two numbers", () => {
  assert.strictEqual(add(2, 3), 5);
});

test("greet formats a name", () => {
  assert.strictEqual(greet("Ada"), "Hello, Ada!");
});
