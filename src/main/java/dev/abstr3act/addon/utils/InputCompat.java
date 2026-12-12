package dev.abstr3act.addon.utils;

import net.minecraft.client.input.Input;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import dev.abstr3act.addon.mixin.accessor.InputAccessor;

/** Compatibility helpers for the immutable PlayerInput model introduced in newer Minecraft versions. */
public final class InputCompat {
    private InputCompat() {}

    public static void setForward(Input input, float value) {
        Vec2f movement = input.getMovementInput();
        ((InputAccessor) (Object) input).setMovementVector(new Vec2f(movement.x, value));
    }

    public static void setSideways(Input input, float value) {
        Vec2f movement = input.getMovementInput();
        ((InputAccessor) (Object) input).setMovementVector(new Vec2f(value, movement.y));
    }

    public static boolean isForward(Input input) { return input.playerInput.forward(); }
    public static boolean isBackward(Input input) { return input.playerInput.backward(); }
    public static boolean isLeft(Input input) { return input.playerInput.left(); }
    public static boolean isRight(Input input) { return input.playerInput.right(); }

    private static void update(Input input, PlayerInput value) {
        input.playerInput = value;
        input.tick();
    }

    public static void setForward(Input input, boolean value) {
        PlayerInput p = input.playerInput;
        update(input, new PlayerInput(value, p.backward(), p.left(), p.right(), p.jump(), p.sneak(), p.sprint()));
    }

    public static void setBackward(Input input, boolean value) {
        PlayerInput p = input.playerInput;
        update(input, new PlayerInput(p.forward(), value, p.left(), p.right(), p.jump(), p.sneak(), p.sprint()));
    }

    public static void setLeft(Input input, boolean value) {
        PlayerInput p = input.playerInput;
        update(input, new PlayerInput(p.forward(), p.backward(), value, p.right(), p.jump(), p.sneak(), p.sprint()));
    }

    public static void setRight(Input input, boolean value) {
        PlayerInput p = input.playerInput;
        update(input, new PlayerInput(p.forward(), p.backward(), p.left(), value, p.jump(), p.sneak(), p.sprint()));
    }
}
