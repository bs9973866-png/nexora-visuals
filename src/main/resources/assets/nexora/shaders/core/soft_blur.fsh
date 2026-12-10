#version 150

uniform sampler2D InSampler;
uniform vec2 OutSize;
uniform float Radius;
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 px = 1.0 / max(OutSize, vec2(1.0));
    float r = clamp(Radius, 0.5, 12.0);
    vec4 sum = vec4(0.0);
    float weight = 0.0;
    for (int x = -6; x <= 6; ++x) {
        for (int y = -6; y <= 6; ++y) {
            vec2 offset = vec2(x, y) * px * r;
            float w = exp(-float(x*x + y*y) / 18.0);
            sum += texture(InSampler, texCoord + offset) * w;
            weight += w;
        }
    }
    fragColor = sum / max(weight, 0.0001);
}
