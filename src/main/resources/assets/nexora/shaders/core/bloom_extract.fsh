#version 150

uniform sampler2D InSampler;
uniform float Threshold;
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 color = texture(InSampler, texCoord);
    float luminance = dot(color.rgb, vec3(0.2126, 0.7152, 0.0722));
    float contribution = max(luminance - Threshold, 0.0) / max(luminance, 0.0001);
    fragColor = vec4(color.rgb * contribution, color.a * contribution);
}
