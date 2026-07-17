package Entity;

public enum PlayerClass {
    FIGHTER(10, 3, 2, 0.5f, 1.0f),
    SORCERER(3, 1, 8, 3.0f, 1.0f),
    THIEF(5, 5, 3, 1.0f, 2.5f);

    public final int baseStrength;
    public final int baseDexterity;
    public final int baseMana;
    public final float magicMultiplier;
    public final float lootModifier;

    PlayerClass(int strength, int dexterity, int mana, float magicMultiplier, float lootModifier) {
        this.baseStrength = strength;
        this.baseDexterity = dexterity;
        this.baseMana = mana;
        this.magicMultiplier = magicMultiplier;
        this.lootModifier = lootModifier;
    }
}
