#include <assert.h>
#include <stdio.h>
#include "calc.h"
int main(void) {
    assert(add(2, 3) == 5);
    assert(add(-1, 1) == 0);
    assert(mul(3, 4) == 12);
    printf("ALL C TESTS PASSED\n");
    return 0;
}
