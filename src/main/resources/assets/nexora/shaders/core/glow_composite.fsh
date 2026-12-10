#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D SceneSampler;
uniform sampler2D BloomSampler;
layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 SceneSamplerSize;
    vec2 BloomSamplerSize;
};
layout(std140) uniform GlowConfig { float Intensity; };
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 scene = texture(SceneSampler, texCoord);
    vec3 bloom = texture(BloomSampler, texCoord).rgb;
    fragColor = vec4(scene.rgb + bloom * max(Intensity, 0.0), scene.a);
}
