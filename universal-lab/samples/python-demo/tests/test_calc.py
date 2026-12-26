from sample_python import add, sub, mul, div
import pytest


def test_add():
    assert add(2, 3) == 5


def test_sub():
    assert sub(10, 4) == 6


def test_mul():
    assert mul(3, 4) == 12


def test_div():
    assert div(12, 3) == 4


def test_div_zero():
    with pytest.raises(ZeroDivisionError):
        div(1, 0)
