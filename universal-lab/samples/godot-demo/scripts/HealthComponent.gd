extends Node

var current := 100
var max_health := 100

func damage(amount: int) -> void:
    current = clampi(current - amount, 0, max_health)

func heal(amount: int) -> void:
    current = clampi(current + amount, 0, max_health)
