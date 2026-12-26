package calc

import "testing"

func TestAdd(t *testing.T) {
	if Add(2, 3) != 5 {
		t.Fatal("Add(2,3) != 5")
	}
}

func TestMul(t *testing.T) {
	if Mul(3, 4) != 12 {
		t.Fatal("Mul(3,4) != 12")
	}
}
