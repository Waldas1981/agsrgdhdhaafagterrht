CC ?= gcc
CFLAGS ?= -std=c11 -Wall -Wextra -O2
INCLUDE := -Iinclude
BUILD := build

OBJS := $(BUILD)/calc.o
LIB := $(BUILD)/libcalc.a

.PHONY: all test clean
all: $(BUILD)/main
$(BUILD)/calc.o: src/calc.c include/calc.h | $(BUILD)
	$(CC) $(CFLAGS) $(INCLUDE) -c src/calc.c -o $@
$(LIB): $(OBJS)
	ar rcs $@ $^
$(BUILD)/main: src/main.c $(LIB) | $(BUILD)
	$(CC) $(CFLAGS) $(INCLUDE) src/main.c $(LIB) -o $@
test: $(BUILD)/test_calc
	$(BUILD)/test_calc
$(BUILD)/test_calc: test/test_calc.c $(LIB) | $(BUILD)
	$(CC) $(CFLAGS) $(INCLUDE) test/test_calc.c $(LIB) -o $@
$(BUILD):
	mkdir -p $(BUILD)
clean:
	rm -rf $(BUILD)
