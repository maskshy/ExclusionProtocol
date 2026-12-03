/*
 * Stamina Surge - Client Stamina Bridge (Reflection-based ParCool integration)
 * Fixed: proper failure handling, atomic resolution, better logging
 */
package com.staminasurge.client;

import com.staminasurge.StaminaSurge;
import net.minecraft.client.player.LocalPlayer;

import java.lang.reflect.Method;

public final class ClientStaminaBridge {
    private static volatile boolean resolved = false;
    private static volatile boolean usable = false;
    private static volatile Method mGetAbility;
    private static volatile Method mGetStamina;
    private static volatile Method mValue;
    private static volatile Method mMax;
    private static volatile Method mSetValue;
    private static volatile Method mSetDirty;
    private static volatile Method mConsume;
    private static volatile Method mIsExhausted;

    private ClientStaminaBridge() {}

    public static boolean available() {
        if (!resolved) resolve();
        return usable;
    }

    public static double value(LocalPlayer p) {
        Object s = stamina(p);
        if (s == null) return -1.0;
        try {
            return (Double) mValue.invoke(s);
        } catch (Throwable t) {
            fail("value", t);
            return -1.0;
        }
    }

    public static double max(LocalPlayer p) {
        Object s = stamina(p);
        if (s == null) return -1.0;
        try {
            return (Double) mMax.invoke(s);
        } catch (Throwable t) {
            fail("max", t);
            return -1.0;
        }
    }

    public static boolean exhausted(LocalPlayer p) {
        Object s = stamina(p);
        if (s == null) return false;
        try {
            return (Boolean) mIsExhausted.invoke(s);
        } catch (Throwable t) {
            fail("exhausted", t);
            return false;
        }
    }

    public static void setValue(LocalPlayer p, double v) {
        Object s = stamina(p);
        if (s == null) return;
        try {
            mSetValue.invoke(s, v);
            mSetDirty.invoke(s);
        } catch (Throwable t) {
            fail("setValue", t);
        }
    }

    public static void consume(LocalPlayer p, double amount) {
        Object s = stamina(p);
        if (s == null) return;
        try {
            mConsume.invoke(s, amount);
            mSetDirty.invoke(s);
        } catch (Throwable t) {
            fail("consume", t);
        }
    }

    private static Object stamina(LocalPlayer p) {
        if (!available()) return null;
        try {
            Object ability = mGetAbility.invoke(null, p);
            if (ability == null) return null;
            return mGetStamina.invoke(ability);
        } catch (Throwable t) {
            fail("getStamina", t);
            return null;
        }
    }

    private static synchronized void resolve() {
        if (resolved) return;
        resolved = true;
        try {
            ClassLoader cl = ClientStaminaBridge.class.getClassLoader();
            Class<?> pk = Class.forName("com.alrex.parcool.common.Parkourability", false, cl);
            Class<?> rd = Class.forName("com.alrex.parcool.api.stamina.IReadableStamina", false, cl);
            Class<?> lc = Class.forName("com.alrex.parcool.api.stamina.AbstractLocalStamina", false, cl);

            for (Method m : pk.getMethods()) {
                if (m.getName().equals("get") && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].getName().endsWith("Player")) {
                    mGetAbility = m;
                    break;
                }
            }
            for (Method m : pk.getMethods()) {
                if (m.getName().equals("getStamina") && m.getParameterCount() == 0) {
                    mGetStamina = m;
                    break;
                }
            }
            for (Method m : lc.getMethods()) {
                if (m.getName().equals("value") && m.getParameterCount() == 0) mValue = m;
                if (m.getName().equals("max") && m.getParameterCount() == 0) mMax = m;
                if (m.getName().equals("setValue") && m.getParameterCount() == 1) mSetValue = m;
                if (m.getName().equals("consume") && m.getParameterCount() == 1) mConsume = m;
                if (m.getName().equals("setDirty") && m.getParameterCount() == 0) mSetDirty = m;
            }
            for (Method m : rd.getMethods()) {
                if (m.getName().equals("isExhausted") && m.getParameterCount() == 0) mIsExhausted = m;
            }

            boolean ok = mGetAbility != null && mGetStamina != null && mValue != null
                    && mMax != null && mSetValue != null && mSetDirty != null && mConsume != null;
            usable = ok;
            if (ok) {
                StaminaSurge.LOGGER.info("[EP] CLIENT bridge RESOLVED (ParCool client-authoritative chain locked)");
            } else {
                StaminaSurge.LOGGER.warn("[EP] CLIENT bridge incomplete: get={}, stamina={}, value={}, max={}, set={}, dirty={}, consume={}",
                        mGetAbility, mGetStamina, mValue, mMax, mSetValue, mSetDirty, mConsume);
            }
        } catch (Throwable t) {
            usable = false;
            StaminaSurge.LOGGER.warn("[EP] CLIENT bridge resolve failed: {}", t.toString());
        }
    }

    private static void fail(String where, Throwable t) {
        // On failure, mark as unusable and force re-resolution next time
        usable = false;
        resolved = false;
        StaminaSurge.LOGGER.warn("[EP] CLIENT bridge failed at {}: {} -- will retry", where, t.toString());
    }
}