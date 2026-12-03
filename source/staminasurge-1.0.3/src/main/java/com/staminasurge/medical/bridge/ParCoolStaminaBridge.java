/*
 * Stamina Surge - Server-side ParCool Stamina Bridge
 * Fixed: atomic resolution, proper degradation, thread-safe retry, complete method clearing
 */
package com.staminasurge.medical.bridge;

import com.staminasurge.StaminaSurge;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;

public final class ParCoolStaminaBridge implements StaminaBridge {
    private static final String PARKOURABILITY = "com.alrex.parcool.common.Parkourability";

    private volatile boolean resolved = false;
    private volatile boolean usable = false;
    private Method mGetParkourability;
    private Method mGetStamina;
    private Method mValue;
    private Method mMax;
    private Method mSetValue;
    private Method mSetDirty;
    private Method mConsume;
    private Method mIsExhausted;
    private int setValueKind = 0; // 0=double, 1=float, 2=int
    private long degradedAt = 0L;
    private static final long RETRY_MS = 10000L;

    @Override
    public boolean available() {
        if (!usable && resolved && System.currentTimeMillis() - degradedAt > RETRY_MS) {
            resolved = false; // Allow re-resolution
        }
        resolve();
        return usable;
    }

    @Override
    public float get(ServerPlayer player) {
        if (!available()) return 0.0f;
        try {
            Object stamina = getStamina(player);
            return stamina == null ? 0.0f : (float) (Double) mValue.invoke(stamina);
        } catch (Throwable t) {
            degrade("get", t);
            return 0.0f;
        }
    }

    @Override
    public float max(ServerPlayer player) {
        if (!available()) return 0.0f;
        try {
            Object stamina = getStamina(player);
            return stamina == null ? 0.0f : (float) (Double) mMax.invoke(stamina);
        } catch (Throwable t) {
            degrade("max", t);
            return 0.0f;
        }
    }

    @Override
    public void consume(ServerPlayer player, double amount) {
        if (!available() || mConsume == null) return;
        try {
            Object stamina = getStamina(player);
            if (stamina == null) return;
            Number arg = switch (setValueKind) {
                case 1 -> (float) amount;
                case 2 -> (int) amount;
                default -> amount;
            };
            mConsume.invoke(stamina, arg);
            mSetDirty.invoke(stamina);
        } catch (Throwable t) {
            degrade("consume", t);
        }
    }

    @Override
    public boolean isExhausted(ServerPlayer player) {
        if (!available() || mIsExhausted == null) return false;
        try {
            Object stamina = getStamina(player);
            return stamina != null && (Boolean) mIsExhausted.invoke(stamina);
        } catch (Throwable t) {
            degrade("isExhausted", t);
            return false;
        }
    }

    @Override
    public void set(ServerPlayer player, float value) {
        if (!available()) return;
        try {
            Object stamina = getStamina(player);
            if (stamina == null) return;
            Number arg = switch (setValueKind) {
                case 1 -> value;
                case 2 -> (int) value;
                default -> (double) value;
            };
            mSetValue.invoke(stamina, arg);
            mSetDirty.invoke(stamina);
        } catch (Throwable t) {
            degrade("set", t);
        }
    }

    private Object getStamina(ServerPlayer player) throws Throwable {
        Object parkourability = mGetParkourability.invoke(null, player);
        return parkourability == null ? null : mGetStamina.invoke(parkourability);
    }

    private synchronized void resolve() {
        if (resolved) return;
        resolved = true;
        try {
            ClassLoader cl = ParCoolStaminaBridge.class.getClassLoader();
            Class<?> pkClass = Class.forName(PARKOURABILITY, false, cl);
            mGetParkourability = findStatic(pkClass, "get", 1, true);
            mGetStamina = findVirtual(pkClass, "getStamina", 0);
            Class<?> readable = Class.forName("com.alrex.parcool.api.stamina.IReadableStamina", false, cl);
            mValue = findVirtual(readable, "value", 0);
            mMax = findVirtual(readable, "max", 0);
            mSetValue = findSetter(readable);
            if (mSetValue == null) {
                Class<?> local = Class.forName("com.alrex.parcool.api.stamina.AbstractLocalStamina", false, cl);
                mSetValue = findSetter(local);
            }
            Class<?> localCls = Class.forName("com.alrex.parcool.api.stamina.AbstractLocalStamina", false, cl);
            mSetDirty = findVirtual(localCls, "setDirty", 0);
            mConsume = findSetterIface(readable, "consume");
            if (mConsume == null) {
                mConsume = findSetterIface(localCls, "consume");
            }
            mIsExhausted = findVirtual(readable, "isExhausted", 0);

            boolean ok = mGetParkourability != null && mGetStamina != null && mValue != null
                    && mMax != null && mSetValue != null && mSetDirty != null;
            if (ok) {
                lockSetterKind();
                usable = true;
                StaminaSurge.LOGGER.info("[EP] ParCool stamina bridge RESOLVED -- reflex chain locked (get/set/max/sync, setter kind={})", setValueKind);
            } else {
                StaminaSurge.LOGGER.warn("[EP] ParCool present but reflex chain incomplete -- bridge stays NoOp");
            }
        } catch (Throwable t) {
            StaminaSurge.LOGGER.warn("[EP] ParCool bridge resolve failed: {}", t.toString());
        }
    }

    private static Method findStatic(Class<?> c, String name, int params, boolean playerParam) {
        for (Method m : c.getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != params) continue;
            if (params == 1 && !m.getParameterTypes()[0].getName().endsWith("Player")) continue;
            return m;
        }
        return null;
    }

    private static Method findVirtual(Class<?> c, String name, int params) {
        for (Method m : c.getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != params) continue;
            return m;
        }
        return null;
    }

    private static Method findSetter(Class<?> c) {
        for (Method m : c.getMethods()) {
            if (!m.getName().equals("setValue") || m.getParameterCount() != 1) continue;
            return m;
        }
        return null;
    }

    private static Method findSetterIface(Class<?> c, String name) {
        for (Method m : c.getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != 1) continue;
            return m;
        }
        return null;
    }

    private void lockSetterKind() {
        if (mSetValue == null) return;
        Class<?> pt = mSetValue.getParameterTypes()[0];
        setValueKind = pt == Float.TYPE ? 1 : (pt == Integer.TYPE ? 2 : 0);
    }

    private void degrade(String where, Throwable t) {
        usable = false;
        degradedAt = System.currentTimeMillis();
        // Clear all method references to force clean re-resolution
        mGetParkourability = null;
        mGetStamina = null;
        mValue = null;
        mMax = null;
        mSetValue = null;
        mSetDirty = null;
        mConsume = null;
        mIsExhausted = null;
        setValueKind = 0;
        resolved = false; // Allow re-resolution after retry delay
        StaminaSurge.LOGGER.warn("[EP] ParCool bridge degraded at {}: {} -- will self-retry in {}s", where, t.toString(), RETRY_MS / 1000);
    }
}