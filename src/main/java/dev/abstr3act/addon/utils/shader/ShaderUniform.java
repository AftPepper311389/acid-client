package dev.abstr3act.addon.utils.shader;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.abstr3act.addon.mixin.accessor.IPostEffectPass;
import net.minecraft.client.gl.PostEffectPass;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ShaderUniform {
    private final Supplier<List<PostEffectPass>> passes;
    private final String name;

    public ShaderUniform(Supplier<List<PostEffectPass>> passes, String name) {
        this.passes = passes;
        this.name = name;
    }

    public void set(float value1) {
        this.update(builder -> builder.putFloat(value1));
    }

    public void set(float value1, float value2) {
        this.update(builder -> builder.putVec2(value1, value2));
    }

    public void set(float value1, float value2, float value3) {
        this.update(builder -> builder.putVec3(value1, value2, value3));
    }

    public void setAndFlip(float value1, float value2, float value3, float value4) {
        this.set(value1, value2, value3, value4);
    }

    public void setForDataType(float value1, float value2, float value3, float value4) {
        this.set(value1, value2, value3, value4);
    }

    public void setForDataType(int value1, int value2, int value3, int value4) {
        this.update(builder -> builder.putIVec4(value1, value2, value3, value4));
    }

    public void set(int value) {
        this.update(builder -> builder.putInt(value));
    }

    public void set(int value1, int value2) {
        this.update(builder -> builder.putIVec2(value1, value2));
    }

    public void set(int value1, int value2, int value3) {
        this.update(builder -> builder.putIVec3(value1, value2, value3));
    }

    public void set(int value1, int value2, int value3, int value4) {
        this.setForDataType(value1, value2, value3, value4);
    }

    public void set(float[] values) {
        this.update(builder -> writeFloats(builder, values));
    }

    public void set(Vector3f vector) {
        this.set(vector.x(), vector.y(), vector.z());
    }

    public void set(Vector4f vector) {
        this.set(vector.x(), vector.y(), vector.z(), vector.w());
    }

    public void set(float value1, float value2, float value3, float value4) {
        this.update(builder -> builder.putVec4(value1, value2, value3, value4));
    }

    public void set(float value1, float value2, float value3, float value4,
                    float value5, float value6) {
        this.set(new float[]{value1, value2, value3, value4, value5, value6});
    }

    public void set(float value1, float value2, float value3, float value4,
                    float value5, float value6, float value7, float value8) {
        this.set(new float[]{value1, value2, value3, value4, value5, value6, value7, value8});
    }

    public void set(float value1, float value2, float value3, float value4, float value5,
                    float value6, float value7, float value8, float value9) {
        this.set(new float[]{value1, value2, value3, value4, value5, value6, value7, value8, value9});
    }

    public void set(float value1, float value2, float value3, float value4, float value5,
                    float value6, float value7, float value8, float value9, float value10,
                    float value11, float value12) {
        this.set(new float[]{value1, value2, value3, value4, value5, value6,
            value7, value8, value9, value10, value11, value12});
    }

    public void set(float value1, float value2, float value3, float value4, float value5,
                    float value6, float value7, float value8, float value9, float value10,
                    float value11, float value12, float value13, float value14, float value15,
                    float value16) {
        this.set(new float[]{value1, value2, value3, value4, value5, value6, value7, value8,
            value9, value10, value11, value12, value13, value14, value15, value16});
    }

    public void set(Matrix4f matrix4f) {
        this.update(builder -> builder.putMat4f(matrix4f));
    }

    public void set(Matrix3f matrix3f) {
        float[] values = new float[9];
        matrix3f.get(values);
        this.update(builder -> writeMatrix3(builder, values));
    }

    private void update(UniformWriter writer) {
        boolean updated = false;
        for (PostEffectPass pass : this.passes.get()) {
            Map<String, GpuBuffer> buffers = ((IPostEffectPass) pass).getUniformBuffers();
            GpuBuffer previous = buffers.get(this.name);
            if (previous == null) continue;

            if (previous.size() > Integer.MAX_VALUE) {
                throw new IllegalStateException("Uniform buffer is too large: " + this.name);
            }

            GpuBuffer replacement;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                Std140Builder builder = Std140Builder.onStack(stack, (int) previous.size());
                writer.write(builder);
                ByteBuffer data = builder.get();
                replacement = RenderSystem.getDevice().createBuffer(
                    () -> "acid post-effect uniform " + this.name,
                    GpuBuffer.USAGE_UNIFORM,
                    data
                );
            }

            buffers.put(this.name, replacement);
            previous.close();
            updated = true;
        }

        if (!updated) {
            throw new IllegalStateException("Post-effect uniform is not declared: " + this.name);
        }
    }

    private static void writeFloats(Std140Builder builder, float[] values) {
        switch (values.length) {
            case 1 -> builder.putFloat(values[0]);
            case 2 -> builder.putVec2(values[0], values[1]);
            case 3 -> builder.putVec3(values[0], values[1], values[2]);
            case 4 -> builder.putVec4(values[0], values[1], values[2], values[3]);
            case 6 -> {
                builder.putVec3(values[0], values[1], values[2]);
                builder.putVec3(values[3], values[4], values[5]);
            }
            case 8 -> {
                builder.putVec4(values[0], values[1], values[2], values[3]);
                builder.putVec4(values[4], values[5], values[6], values[7]);
            }
            case 9 -> writeMatrix3(builder, values);
            case 12 -> {
                for (int i = 0; i < values.length; i += 4) {
                    builder.putVec4(values[i], values[i + 1], values[i + 2], values[i + 3]);
                }
            }
            case 16 -> builder.putMat4f(new Matrix4f().set(values));
            default -> throw new IllegalArgumentException("Unsupported uniform value count: " + values.length);
        }
    }

    private static void writeMatrix3(Std140Builder builder, float[] values) {
        builder.putVec3(values[0], values[1], values[2]);
        builder.putVec3(values[3], values[4], values[5]);
        builder.putVec3(values[6], values[7], values[8]);
    }

    @FunctionalInterface
    private interface UniformWriter {
        void write(Std140Builder builder);
    }
}
