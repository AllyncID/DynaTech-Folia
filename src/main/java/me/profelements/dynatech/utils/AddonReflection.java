package me.profelements.dynatech.utils;

import java.lang.reflect.Method;

import javax.annotation.Nullable;

import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;

public final class AddonReflection {

    private AddonReflection() {
    }

    @Nullable
    public static Class<?> loadClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException ignored) {
            return null;
        }
    }

    @Nullable
    public static Object getStaticFieldValue(String className, String fieldName) {
        Class<?> type = loadClass(className);

        if (type == null) {
            return null;
        }

        return getStaticFieldValue(type, fieldName);
    }

    @Nullable
    public static Object getStaticFieldValue(Class<?> type, String fieldName) {
        try {
            return type.getField(fieldName).get(null);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    @Nullable
    public static RecipeType getRecipeType(String className, String fieldName) {
        Object value = getStaticFieldValue(className, fieldName);
        return value instanceof RecipeType recipeType ? recipeType : null;
    }

    public static boolean isInstance(@Nullable Object value, String className) {
        Class<?> type = loadClass(className);
        return type != null && value != null && type.isInstance(value);
    }

    @Nullable
    public static Object invokeMethod(@Nullable Object target, String methodName) {
        return invokeMethod(target, methodName, new Class<?>[0]);
    }

    @Nullable
    public static Object invokeMethod(@Nullable Object target, String methodName, Class<?>[] parameterTypes,
            Object... args) {
        if (target == null) {
            return null;
        }

        try {
            Method method = target.getClass().getMethod(methodName, parameterTypes);
            return method.invoke(target, args);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    @Nullable
    public static Integer invokeInt(@Nullable Object target, String methodName) {
        Object value = invokeMethod(target, methodName);
        return value instanceof Number number ? number.intValue() : null;
    }

    @Nullable
    public static Float invokeFloat(@Nullable Object target, String methodName) {
        Object value = invokeMethod(target, methodName);
        return value instanceof Number number ? number.floatValue() : null;
    }
}
