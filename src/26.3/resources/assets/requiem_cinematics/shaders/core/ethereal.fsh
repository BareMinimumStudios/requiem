#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec2 uv;
layout(location = 1) flat in vec4 tint;
layout(location = 2) flat in vec2 scene;
layout(location = 3) flat in vec2 pointer;
layout(location = 0) out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f *= f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + 1.0), f.x), f.y);
}

void main() {
    vec2 aspect = vec2(scene.y, 1.0);
    vec2 p = (uv - 0.5) * aspect;
    vec2 pointerOffset = (pointer - 0.5) * aspect;
    vec2 drift = vec2(scene.x * 0.018, -scene.x * 0.011);
    vec2 q = (p - pointerOffset * 0.035) * vec2(3.2, 5.0) + drift;
    float cloud = 0.57 * noise(q) + 0.28 * noise(q * 2.17 + 5.3)
                + 0.15 * noise(q * 4.38 - drift * 0.8);
    float arc = p.y + 0.28 * p.x + 0.14 * sin(2.9 * p.x + 0.4);
    float ribbon = exp(-14.0 * pow(abs(arc + 0.25 * (cloud - 0.5)), 2.0));
    float filament = pow(max(0.0, 1.0 - 2.1 * abs(arc - 0.16)), 5.0);
    float shimmer = 0.88 + 0.12 * sin(1.55 * scene.x + 12.0 * cloud + p.x * 5.0);
    float strength = (0.27 * ribbon * smoothstep(0.27, 0.83, cloud) + 0.07 * filament) * shimmer;
    vec3 color = mix(vec3(0.16, 0.36, 0.52), tint.rgb, smoothstep(0.16, 0.86, cloud));
    fragColor = vec4(color, strength * tint.a);
}
