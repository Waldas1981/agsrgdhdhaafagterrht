using UnityEngine;

public class PlayerHealth : MonoBehaviour
{
    public int maxHealth = 100;
    public int currentHealth { get; private set; }

    void Awake() => currentHealth = maxHealth;

    public void Damage(int amount) => currentHealth = Mathf.Max(0, currentHealth - amount);
    public void Heal(int amount) => currentHealth = Mathf.Min(maxHealth, currentHealth + amount);
}
