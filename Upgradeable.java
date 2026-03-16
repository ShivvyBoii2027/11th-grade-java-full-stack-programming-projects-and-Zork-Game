/*
 *  Steven Park
 * 2026-01-14
 * Period 6
 * Abstract Classes and Interfaces
 */

package com.financetracker;

public interface Upgradeable {
    void upgrade();
    void downgrade();
    int getUpgradeLevel();
    boolean canUpgrade();
}