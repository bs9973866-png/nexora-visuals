#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;
layout(std140) uniform SamplerInfo { vec2 OutSize; vec2 InSize; };
layout(std140) uniform BloomConfig { float Threshold; };
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 scene = texture(InSampler, texCoord);
    float luminance = dot(scene.rgb, vec3(0.2126, 0.7152, 0.0722));
    float contribution = clamp((luminance - Threshold) / max(luminance, 0.0001), 0.0, 1.0);
    fragColor = vec4(scene.rgb * contribution, scene.a * contribution);
}
