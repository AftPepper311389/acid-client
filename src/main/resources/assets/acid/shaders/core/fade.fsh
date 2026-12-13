#version 330
layout(std140) uniform SamplerInfo { vec2 OutSize; vec2 InSize; };
#define oneTexel (1.0 / InSize)

in vec2 texCoord;
out vec4 fragColor;

uniform sampler2D DiffuseSampler;
layout(std140) uniform primaryColor { vec4 primaryColor; };
layout(std140) uniform secondaryColor { vec4 secondaryColor; };
layout(std140) uniform time { float time; };
layout(std140) uniform outlinecolor { vec4 outlinecolor; };
layout(std140) uniform alpha0 { float alpha0; };
layout(std140) uniform fillAlpha { float fillAlpha; };
layout(std140) uniform quality { int quality; };
layout(std140) uniform lineWidth { int lineWidth; };
vec3 wave(vec2 pos)
{
    return mix(primaryColor.rgb, secondaryColor.rgb, sin((distance(vec2(0), pos) - time * 60.0) / 60.) * 0.5 + 0.5);
}

void main()
{
    vec4 centerCol = texture(DiffuseSampler, texCoord);

    if (centerCol.a != 0) {
        fragColor = vec4(wave(gl_FragCoord.xy), fillAlpha);
    } else {
        float alphaOutline = 0;
        vec3 colorFinal = vec3(-1);
        for (int x = -quality; x < quality; x++) {
            for (int y = -quality; y < quality; y++) {
                vec2 offset = vec2(x, y);
                vec2 coord = texCoord + offset * oneTexel;
                vec4 t = texture(DiffuseSampler, coord);
                if (t.a != 0){
                    if (alpha0 == -1.0) {
                        if (colorFinal[0] == -1) {
                            colorFinal = outlinecolor.rgb;
                        }
                        alphaOutline += outlinecolor.a * 255.0 > 0 ? max(0, (lineWidth - distance(vec2(x, y), vec2(0))) / (outlinecolor.a * 255.0)) : 1;
                    }
                    else {
                        fragColor = vec4(outlinecolor.rgb, alpha0);
                        return;
                    }
                }
            }
        }
        fragColor = vec4(colorFinal, alphaOutline);
    }
}
