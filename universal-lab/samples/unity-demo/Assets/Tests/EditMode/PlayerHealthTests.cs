using NUnit.Framework;
using UnityEngine;
using System.Collections;

public class PlayerHealthTests
{
    [Test]
    public void Damage_ReducesHealth()
    {
        var go = new GameObject();
        var health = go.AddComponent<PlayerHealth>();
        health.Damage(30);
        Assert.AreEqual(70, health.currentHealth);
    }

    [Test]
    public void Heal_DoesNotExceedMax()
    {
        var go = new GameObject();
        var health = go.AddComponent<PlayerHealth>();
        health.Heal(50);
        Assert.AreEqual(100, health.currentHealth);
    }
}
