package com.pubg.Component;

public final class EspSettings {

    private boolean isLine = true;
    private boolean isHealth = true;
    private boolean isName = true;
    private boolean isBox = true;
    private boolean isSkeleton = true;
    private boolean isVehicles = true;
    private boolean isItems = true;
    private boolean isEnemyWeapon = true;
    private boolean isEnemyCount = true;
    private boolean isGrenade = true;
    private boolean isLegitTrack = true;
    private boolean isSoundEffectsEnabled = true;

    private boolean isDistance;
    private boolean isAimbot;
    private boolean isTimeLimit;
    private boolean isIpadView;
    private boolean isIgnoreBot;
    private boolean isIgnoreKnocked;
    private boolean is120Fps;
    private boolean isSmallCrosshair;
    private boolean isLessRecoil;
    private boolean isFastFire;
    private boolean isInstantHit;
    private boolean isAimDistanceConfirmed;

    private int aimDistance = 120;
    private int isIpadViewRange = 120;
    private int aimHit = 33;

    // -------- Default constructor --------
    public EspSettings() {}

    // -------- Copy method --------
    public EspSettings copy() {
        EspSettings copy = new EspSettings();
        copy.isLine = this.isLine;
        copy.isHealth = this.isHealth;
        copy.isName = this.isName;
        copy.isBox = this.isBox;
        copy.isDistance = this.isDistance;
        copy.isSkeleton = this.isSkeleton;
        copy.isVehicles = this.isVehicles;
        copy.isItems = this.isItems;
        copy.isEnemyWeapon = this.isEnemyWeapon;
        copy.isEnemyCount = this.isEnemyCount;
        copy.isGrenade = this.isGrenade;
        copy.isLegitTrack = this.isLegitTrack;
        copy.isAimbot = this.isAimbot;
        copy.isTimeLimit = this.isTimeLimit;
        copy.isIpadView = this.isIpadView;
        copy.isIgnoreBot = this.isIgnoreBot;
        copy.isIgnoreKnocked = this.isIgnoreKnocked;
        copy.is120Fps = this.is120Fps;
        copy.isSmallCrosshair = this.isSmallCrosshair;
        copy.isLessRecoil = this.isLessRecoil;
        copy.isFastFire = this.isFastFire;
        copy.isInstantHit = this.isInstantHit;
        copy.isSoundEffectsEnabled = this.isSoundEffectsEnabled;
        copy.aimDistance = this.aimDistance;
        copy.isIpadViewRange = this.isIpadViewRange;
        copy.aimHit = this.aimHit;
        copy.isAimDistanceConfirmed = this.isAimDistanceConfirmed;
        return copy;
    }

    // -------- Getters and Setters --------
    public boolean isLine() { return isLine; }
    public void setLine(boolean line) { isLine = line; }

    public boolean isHealth() { return isHealth; }
    public void setHealth(boolean health) { isHealth = health; }

    public boolean isName() { return isName; }
    public void setName(boolean name) { isName = name; }

    public boolean isBox() { return isBox; }
    public void setBox(boolean box) { isBox = box; }

    public boolean isSkeleton() { return isSkeleton; }
    public void setSkeleton(boolean skeleton) { isSkeleton = skeleton; }

    public boolean isVehicles() { return isVehicles; }
    public void setVehicles(boolean vehicles) { isVehicles = vehicles; }

    public boolean isItems() { return isItems; }
    public void setItems(boolean items) { isItems = items; }

    public boolean isEnemyWeapon() { return isEnemyWeapon; }
    public void setEnemyWeapon(boolean enemyWeapon) { isEnemyWeapon = enemyWeapon; }

    public boolean isEnemyCount() { return isEnemyCount; }
    public void setEnemyCount(boolean enemyCount) { isEnemyCount = enemyCount; }

    public boolean isGrenade() { return isGrenade; }
    public void setGrenade(boolean grenade) { isGrenade = grenade; }

    public boolean isLegitTrack() { return isLegitTrack; }
    public void setLegitTrack(boolean legitTrack) { isLegitTrack = legitTrack; }

    public boolean isSoundEffectsEnabled() { return isSoundEffectsEnabled; }
    public void setSoundEffectsEnabled(boolean soundEffectsEnabled) { isSoundEffectsEnabled = soundEffectsEnabled; }

    public boolean isDistance() { return isDistance; }
    public void setDistance(boolean distance) { isDistance = distance; }

    public boolean isAimbot() { return isAimbot; }
    public void setAimbot(boolean aimbot) { isAimbot = aimbot; }

    public boolean isTimeLimit() { return isTimeLimit; }
    public void setTimeLimit(boolean timeLimit) { isTimeLimit = timeLimit; }

    public boolean isIpadView() { return isIpadView; }
    public void setIpadView(boolean ipadView) { isIpadView = ipadView; }

    public boolean isIgnoreBot() { return isIgnoreBot; }
    public void setIgnoreBot(boolean ignoreBot) { isIgnoreBot = ignoreBot; }

    public boolean isIgnoreKnocked() { return isIgnoreKnocked; }
    public void setIgnoreKnocked(boolean ignoreKnocked) { isIgnoreKnocked = ignoreKnocked; }

    public boolean is120Fps() { return is120Fps; }
    public void set120Fps(boolean fps120) { is120Fps = fps120; }

    public boolean isSmallCrosshair() { return isSmallCrosshair; }
    public void setSmallCrosshair(boolean smallCrosshair) { isSmallCrosshair = smallCrosshair; }

    public boolean isLessRecoil() { return isLessRecoil; }
    public void setLessRecoil(boolean lessRecoil) { isLessRecoil = lessRecoil; }

    public boolean isFastFire() { return isFastFire; }
    public void setFastFire(boolean fastFire) { isFastFire = fastFire; }

    public boolean isInstantHit() { return isInstantHit; }
    public void setInstantHit(boolean instantHit) { isInstantHit = instantHit; }

    public boolean isAimDistanceConfirmed() { return isAimDistanceConfirmed; }
    public void setAimDistanceConfirmed(boolean aimDistanceConfirmed) { isAimDistanceConfirmed = aimDistanceConfirmed; }

    public int getAimDistance() { return aimDistance; }
    public void setAimDistance(int aimDistance) { this.aimDistance = aimDistance; }

    public int isIpadViewRange() { return isIpadViewRange; }
    public void setIpadViewRange(int ipadViewRange) { isIpadViewRange = ipadViewRange; }

    public int getAimHit() { return aimHit; }
    public void setAimHit(int aimHit) { this.aimHit = aimHit; }
}