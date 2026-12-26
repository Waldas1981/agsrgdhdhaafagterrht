extends GutTest

func test_damage_reduces_health():
    var h = HealthComponent.new()
    h.damage(30)
    assert_eq(h.current, 70)

func test_heal_caps_at_max():
    var h = HealthComponent.new()
    h.heal(50)
    assert_eq(h.current, 100)
