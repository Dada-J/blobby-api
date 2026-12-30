package fr.damienjourdan.blobby_api.util;

import java.util.concurrent.ThreadLocalRandom;

public final class CombatMath {

    public record ExchangeOutcome(
        // Coup du joueur
        boolean playerHit,
        boolean playerCritical,
        int damageDealt,
        int remainingMonsterHp,
        boolean monsterDefeated,
        int experienceGained,

        // Riposte du monstre
        boolean monsterCountered,
        boolean playerDodged,
        int damageReceived,
        int remainingEndurance,
        boolean playerDefeated
    ) {}

    /**
     * Calcule un tour complet (coup du joueur + riposte du monstre si le monstre survit).
     */
    public static ExchangeOutcome resolvePveExchange(
            int strength,
            int dexterity,
            int endurance,
            int currentPlayerHp,
            int currentMonsterHp,
            int monsterLevel,
            int monsterBaseAttack,
            double xpPerDamage
    ) {
        if (currentPlayerHp <= 0) {
            return new ExchangeOutcome(
                false, 
                false, 
                0, 
                currentMonsterHp, 
                false, 
                0,
                false, 
                false, 
                0, 
                currentPlayerHp, 
                false
            );
        }

        ThreadLocalRandom rng = ThreadLocalRandom.current();

        // --- 1. Coup du joueur ---
        double hitChance = clamp(0.75 + (dexterity - monsterLevel) * 0.015, 0.25, 0.98);
        boolean playerHit = rng.nextDouble() < hitChance;

        boolean playerCritical = false;
        int damageDealt = 0;
        int experienceGained = 0;
        int remainingMonsterHp = currentMonsterHp;

        if (playerHit) {
            double critChance = clamp(0.05 + dexterity * 0.008, 0.05, 0.50);
            playerCritical = rng.nextDouble() < critChance;

            double rawBase = 3.0 + (strength * 1.5);
            double variance = rng.nextDouble(0.85, 1.15);
            double critMult = playerCritical ? 1.5 : 1.0;

            int rawDamage = Math.max(1, (int) Math.round(rawBase * variance * critMult));
            damageDealt = Math.min(rawDamage, currentMonsterHp);
            remainingMonsterHp = currentMonsterHp - damageDealt;

            if (damageDealt > 0) {
                experienceGained = Math.max(1, (int) Math.round(damageDealt * xpPerDamage));
            }
        }

        boolean monsterDefeated = remainingMonsterHp <= 0;

        // --- 2. Riposte du monstre (uniquement s'il reste en vie) ---
        boolean monsterCountered = !monsterDefeated;
        boolean playerDodged = false;
        int damageTaken = 0;
        int remainingPlayerHp = currentPlayerHp;

        if (monsterCountered) {
            // Esquive du joueur liée à la dextérité (plafonnée à 45%)
            double dodgeChance = clamp(dexterity * 0.007, 0.0, 0.45);
            playerDodged = rng.nextDouble() < dodgeChance;

            if (!playerDodged) {
                double monsterRaw = Math.max(1.0, monsterBaseAttack + monsterLevel * 1.2);
                double monsterVariance = rng.nextDouble(0.85, 1.15);

                // Réduction par l'endurance (rendement décroissant pour éviter l'invincibilité)
                double damageReduction = endurance / (endurance + 40.0);
                int mitigatedDamage = (int) Math.round(monsterRaw * monsterVariance * (1.0 - damageReduction));

                // Au moins 1 dégât quand le monstre touche et n'est pas esquivé
                int rawTaken = Math.max(1, mitigatedDamage);
                damageTaken = Math.min(rawTaken, currentPlayerHp);
                remainingPlayerHp = currentPlayerHp - damageTaken;
            }
        }

        boolean playerDefeated = remainingPlayerHp <= 0;

        return new ExchangeOutcome(
                playerHit,
                playerCritical,
                damageDealt,
                remainingMonsterHp,
                monsterDefeated,
                experienceGained,
                monsterCountered,
                playerDodged,
                damageTaken,
                remainingPlayerHp,
                playerDefeated
        );
    }

    public static ExchangeOutcome resolvePvpExchange(
            int strength,
            int dexterity,
            int endurance,
            int currentPlayerHp,
            int opponentStrength,
            int opponentDexterity,
            int opponentEndurance,
            int opponentHp
    ) {
        return new ExchangeOutcome(
                true,
                true,
                opponentHp,
                0,
                true,
                0,
                false,
                false,
                0,
                currentPlayerHp,
                false
        );
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}