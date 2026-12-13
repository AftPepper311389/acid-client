package dev.abstr3act.addon.utils.render.shaders.satin.impl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.abstr3act.addon.mixin.accessor.IPostEffectPass;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.*;
import dev.abstr3act.addon.utils.shader.ShaderUniform;
import net.minecraft.client.gl.PostEffectPass;
import org.lwjgl.system.MemoryStack;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class ManagedUniform
    extends ManagedUniformBase
    implements Uniform1i,
    Uniform2i,
    Uniform3i,
    Uniform4i,
    Uniform1f,
    Uniform2f,
    Uniform3f,
    Uniform4f,
    UniformMat4 {
    private static final ShaderUniform[] NO_TARGETS = new ShaderUniform[0];
    private final int count;
    private ShaderUniform[] targets = NO_TARGETS;
    private int i0;
    private int i1;
    private int i2;
    private int i3;
    private float f0;
    private float f1;
    private float f2;
    private float f3;
    private boolean firstUpload = true;
    private boolean integerValue;
    private boolean coreTarget;
    private GpuBuffer gpuBuffer;
    private Consumer<ShaderUniform> currentEffectUpdate;
    private UniformWriter currentWriter;

    public ManagedUniform(String name, int count) {
        super(name);
        this.count = count;
    }

    @Override
    public boolean findUniformTargets(List<PostEffectPass> shaders) {
        this.closeGpuBuffer();
        this.coreTarget = false;
        List<ShaderUniform> list = new ArrayList<>();

        for (PostEffectPass shader : shaders) {
            Map<String, GpuBuffer> uniforms = ((IPostEffectPass) shader).getUniformBuffers();
            GpuBuffer uniform = uniforms.get(this.name);
            if (uniform != null) {
                long expectedSize = getStd140Size(this.count);
                if (uniform.size() != expectedSize) {
                    throw new IllegalStateException("Mismatched uniform size for " + this.name
                        + ", expected " + expectedSize + " bytes but JSON definition declares " + uniform.size());
                }

                list.add(new ShaderUniform(() -> List.of(shader), this.name));
            }
        }

        if (list.size() > 0) {
            this.targets = list.toArray(new ShaderUniform[0]);
            this.syncCurrentValues();
            return true;
        } else {
            this.targets = NO_TARGETS;
            return false;
        }
    }

    @Override
    public boolean findUniformTarget(ResettableManagedCoreShader shader) {
        if (shader.getProgram() != null
            && shader.getProgram().getUniforms().stream().anyMatch(uniform -> uniform.name().equals(this.name + "Block"))) {
            this.targets = NO_TARGETS;
            this.coreTarget = true;
            this.uploadCurrentCoreValue();
            return true;
        } else {
            this.coreTarget = false;
            this.targets = NO_TARGETS;
            this.closeGpuBuffer();
            return false;
        }
    }

    private void syncCurrentValues() {
        if (this.currentEffectUpdate != null) {
            for (ShaderUniform target : this.targets) this.currentEffectUpdate.accept(target);
        }
    }

    @Override
    public void set(int value) {
        ShaderUniform[] targets = this.targets;
        int nbTargets = targets.length;
        if ((nbTargets > 0 || this.coreTarget) && (this.firstUpload || !this.integerValue || this.i0 != value)) {
            this.apply(target -> target.set(value), builder -> builder.putInt(value));
            this.i0 = value;
            this.integerValue = true;
            this.firstUpload = false;
        }
    }

    @Override
    public void set(int value0, int value1) {
        ShaderUniform[] targets = this.targets;
        int nbTargets = targets.length;
        if ((nbTargets > 0 || this.coreTarget) && (this.firstUpload || !this.integerValue || this.i0 != value0 || this.i1 != value1)) {
            this.apply(target -> target.set(value0, value1), builder -> builder.putIVec2(value0, value1));
            this.i0 = value0;
            this.i1 = value1;
            this.integerValue = true;
            this.firstUpload = false;
        }
    }

    @Override
    public void set(int value0, int value1, int value2) {
        ShaderUniform[] targets = this.targets;
        int nbTargets = targets.length;
        if ((nbTargets > 0 || this.coreTarget) && (this.firstUpload || !this.integerValue || this.i0 != value0 || this.i1 != value1 || this.i2 != value2)) {
            this.apply(target -> target.set(value0, value1, value2), builder -> builder.putIVec3(value0, value1, value2));
            this.i0 = value0;
            this.i1 = value1;
            this.i2 = value2;
            this.integerValue = true;
            this.firstUpload = false;
        }
    }

    @Override
    public void set(int value0, int value1, int value2, int value3) {
        ShaderUniform[] targets = this.targets;
        int nbTargets = targets.length;
        if ((nbTargets > 0 || this.coreTarget) && (this.firstUpload || !this.integerValue || this.i0 != value0 || this.i1 != value1 || this.i2 != value2 || this.i3 != value3)) {
            this.apply(target -> target.set(value0, value1, value2, value3),
                builder -> builder.putIVec4(value0, value1, value2, value3));
            this.i0 = value0;
            this.i1 = value1;
            this.i2 = value2;
            this.i3 = value3;
            this.integerValue = true;
            this.firstUpload = false;
        }
    }

    @Override
    public void set(float value) {
        ShaderUniform[] targets = this.targets;
        int nbTargets = targets.length;
        if ((nbTargets > 0 || this.coreTarget) && (this.firstUpload || this.integerValue || this.f0 != value)) {
            this.apply(target -> target.set(value), builder -> builder.putFloat(value));
            this.f0 = value;
            this.integerValue = false;
            this.firstUpload = false;
        }
    }

    @Override
    public void set(float value0, float value1) {
        ShaderUniform[] targets = this.targets;
        int nbTargets = targets.length;
        if ((nbTargets > 0 || this.coreTarget) && (this.firstUpload || this.integerValue || this.f0 != value0 || this.f1 != value1)) {
            this.apply(target -> target.set(value0, value1), builder -> builder.putVec2(value0, value1));
            this.f0 = value0;
            this.f1 = value1;
            this.integerValue = false;
            this.firstUpload = false;
        }
    }

    @Override
    public void set(Vector2f value) {
        this.set(value.x(), value.y());
    }

    @Override
    public void set(float value0, float value1, float value2) {
        ShaderUniform[] targets = this.targets;
        int nbTargets = targets.length;
        if ((nbTargets > 0 || this.coreTarget) && (this.firstUpload || this.integerValue || this.f0 != value0 || this.f1 != value1 || this.f2 != value2)) {
            this.apply(target -> target.set(value0, value1, value2), builder -> builder.putVec3(value0, value1, value2));
            this.f0 = value0;
            this.f1 = value1;
            this.f2 = value2;
            this.integerValue = false;
            this.firstUpload = false;
        }
    }

    @Override
    public void set(Vector3f value) {
        this.set(value.x(), value.y(), value.z());
    }

    @Override
    public void set(float value0, float value1, float value2, float value3) {
        ShaderUniform[] targets = this.targets;
        int nbTargets = targets.length;
        if ((nbTargets > 0 || this.coreTarget) && (this.firstUpload || this.integerValue || this.f0 != value0 || this.f1 != value1 || this.f2 != value2 || this.f3 != value3)) {
            this.apply(target -> target.set(value0, value1, value2, value3),
                builder -> builder.putVec4(value0, value1, value2, value3));
            this.f0 = value0;
            this.f1 = value1;
            this.f2 = value2;
            this.f3 = value3;
            this.integerValue = false;
            this.firstUpload = false;
        }
    }

    @Override
    public void set(Vector4f value) {
        this.set(value.x(), value.y(), value.z(), value.w());
    }

    @Override
    public void set(Matrix4f value) {
        Matrix4f copy = new Matrix4f(value);
        this.apply(target -> target.set(copy), builder -> builder.putMat4f(copy));
    }

    @Override
    public void setFromArray(float[] values) {
        if (this.count != values.length) {
            throw new IllegalArgumentException("Mismatched values size, expected " + this.count + " but got " + values.length);
        } else {
            ShaderUniform[] targets = this.targets;
            int nbTargets = targets.length;
            if (nbTargets > 0 || this.coreTarget) {
                float[] copy = values.clone();
                this.apply(target -> target.set(copy), builder -> writeFloats(builder, copy));
                this.integerValue = false;
                this.firstUpload = false;
            }
        }
    }

    public GpuBuffer getGpuBuffer() {
        return this.gpuBuffer;
    }

    public String getBlockName() {
        return this.name + "Block";
    }

    private void apply(Consumer<ShaderUniform> effectUpdate, UniformWriter writer) {
        this.currentEffectUpdate = effectUpdate;
        this.currentWriter = writer;
        for (ShaderUniform target : this.targets) effectUpdate.accept(target);
        this.uploadCurrentCoreValue();
    }

    private void uploadCurrentCoreValue() {
        if (!this.coreTarget || this.currentWriter == null) return;

        GpuBuffer replacement;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            Std140Builder builder = Std140Builder.onStack(stack, getStd140Size(this.count));
            this.currentWriter.write(builder);
            ByteBuffer data = builder.get();
            replacement = RenderSystem.getDevice().createBuffer(
                () -> "acid managed uniform " + this.name,
                GpuBuffer.USAGE_UNIFORM,
                data
            );
        }

        if (this.gpuBuffer != null) this.gpuBuffer.close();
        this.gpuBuffer = replacement;
    }

    private static int getStd140Size(int count) {
        return switch (count) {
            case 1 -> 4;
            case 2 -> 8;
            case 3, 4 -> 16;
            case 6, 8 -> 32;
            case 9, 12 -> 48;
            case 16 -> 64;
            default -> throw new IllegalArgumentException("Unsupported uniform component count: " + count);
        };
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
            case 9 -> {
                builder.putVec3(values[0], values[1], values[2]);
                builder.putVec3(values[3], values[4], values[5]);
                builder.putVec3(values[6], values[7], values[8]);
            }
            case 12 -> {
                for (int i = 0; i < values.length; i += 4) {
                    builder.putVec4(values[i], values[i + 1], values[i + 2], values[i + 3]);
                }
            }
            case 16 -> builder.putMat4f(new Matrix4f().set(values));
            default -> throw new IllegalArgumentException("Unsupported uniform component count: " + values.length);
        }
    }

    @Override
    public void close() {
        this.targets = NO_TARGETS;
        this.coreTarget = false;
        this.closeGpuBuffer();
    }

    private void closeGpuBuffer() {
        if (this.gpuBuffer != null) {
            this.gpuBuffer.close();
            this.gpuBuffer = null;
        }
    }

    @FunctionalInterface
    private interface UniformWriter {
        void write(Std140Builder builder);
    }
}
