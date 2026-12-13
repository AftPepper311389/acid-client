#version 330
layout(std140) uniform SamplerInfo { vec2 OutSize; vec2 InSize; };
#define oneTexel (1.0 / InSize)

uniform sampler2D DiffuseSampler;
in vec2 texCoord;
layout(std140) uniform color { vec4 color; };
layout(std140) uniform outlinecolor { vec4 outlinecolor; };
out vec4 fragColor;
layout(std140) uniform quality { int quality; };
layout(std140) uniform lineWidth { int lineWidth; };
layout(std140) uniform alpha0 { float alpha0; };
void main() {
    vec4 centerCol = texture(DiffuseSampler, texCoord);

    if(centerCol.a != 0) {
        fragColor = color;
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
