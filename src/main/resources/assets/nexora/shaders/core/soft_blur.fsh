#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;
layout(std140) uniform SamplerInfo { vec2 OutSize; vec2 InSize; };
layout(std140) uniform BlurConfig { vec2 BlurDir; float Radius; };
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 stepSize = BlurDir / max(InSize, vec2(1.0));
    float radius = clamp(Radius, 1.0, 8.0);
    vec4 sum = vec4(0.0);
    float total = 0.0;
    for (float i = -8.0; i <= 8.0; i += 1.0) {
        if (abs(i) > radius) continue;
        float weight = exp(-(i * i) / max(2.0 * radius * radius * 0.35, 0.001));
        sum += texture(InSampler, texCoord + stepSize * i) * weight;
        total += weight;
    }
    fragColor = sum / max(total, 0.0001);
}
