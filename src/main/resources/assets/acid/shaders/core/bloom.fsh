#version 330

uniform sampler2D InputSampler;
layout(std140) uniform InputResolutionBlock { vec2 InputResolution; };
layout(std140) uniform QualityBlock { float Quality; };
layout(std140) uniform BrightnessBlock { float Brightness; };
layout(std140) uniform color1Block { vec4 color1; };
layout(std140) uniform uSizeBlock { vec2 uSize; };
layout(std140) uniform uLocationBlock { vec2 uLocation; };
layout(std140) uniform radiusBlock { float radius; };

out vec4 fragColor;

float roundedBoxSDF(vec2 center, vec2 size, float cornerRadius) {
    return length(max(abs(center) - size + cornerRadius, 0.0)) - cornerRadius;
}

void main() {
    vec2 uv = gl_FragCoord.xy / InputResolution;
    vec2 blurStep = Quality / InputResolution;
    vec4 sum = vec4(0.0);

    for (int n = -4; n <= 4; ++n) {
        vec2 offset = vec2(float(n) * blurStep.x, 0.0);
        sum += texture(InputSampler, uv + offset);
    }

    vec4 finalSum = vec4(0.0);
    for (int n = -4; n <= 4; ++n) {
        vec2 offset = vec2(0.0, float(n) * blurStep.y);
        finalSum += texture(InputSampler, uv + offset);
    }

    sum /= 9.0;
    finalSum /= 9.0;

    vec4 source = texture(InputSampler, uv) - ((sum + finalSum) * radius * color1 * Brightness);
    float distance = roundedBoxSDF(gl_FragCoord.xy - uLocation - uSize / 2.0, uSize / 2.0, radius);
    float alpha = 1.0 - smoothstep(0.0, 1.0, distance);
    fragColor = vec4(source.rgb, source.a * alpha);
}
