#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D SceneSampler;
uniform sampler2D BlurredSampler;
uniform sampler2D BloomSampler;
layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 SceneSamplerSize;
    vec2 BlurredSamplerSize;
    vec2 BloomSamplerSize;
};
layout(std140) uniform GlowConfig {
    float Intensity;
    float BlurStrength;
};
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 scene = texture(SceneSampler, texCoord);
    vec3 blurred = texture(BlurredSampler, texCoord).rgb;
    vec3 bloom = texture(BloomSampler, texCoord).rgb;
    vec3 base = mix(scene.rgb, blurred, clamp(BlurStrength, 0.0, 1.0));
    fragColor = vec4(base + bloom * max(Intensity, 0.0), scene.a);
}