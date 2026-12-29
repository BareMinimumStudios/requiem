#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec2 uv;
layout(location = 1) flat in vec4 tint;
layout(location = 2) flat in vec2 scene;
layout(location = 3) flat in vec2 pointer;
layout(location = 4) flat in vec2 effects;
layout(location = 0) out vec4 fragColor;

// Integer lattice coordinates give both neighboring cells exactly the same corner value.
float hash(ivec2 cell) {
    uvec2 key = uvec2(cell);
    uint value = key.x * 0x9e3779b9u + key.y * 0x85ebca6bu;
    value = (value ^ (value >> 16)) * 0x7feb352du;
    value = (value ^ (value >> 15)) * 0x846ca68bu;
    return float((value ^ (value >> 16)) >> 8) * (1.0 / 16777216.0);
}

float noise(vec2 p) {
    ivec2 i = ivec2(floor(p));
    vec2 f = fract(p);
    f *= f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + ivec2(1, 0)), f.x),
               mix(hash(i + ivec2(0, 1)), hash(i + ivec2(1, 1)), f.x), f.y);
}

void main() {
    vec2 aspect = vec2(scene.y, 1.0);
    vec2 aim = (pointer - 0.5) * aspect;
    float t = scene.x;
    vec2 fx = effects;
    vec3 accent = tint.rgb;
    vec2 p = (uv - 0.5) * aspect;
    vec2 drift = vec2(0.014, -0.009) * t;
    vec2 q = (p - aim * 0.035) * vec2(3.2, 5.0) + drift;
    float cloud = 0.62 * noise(q) + 0.38 * noise(q * 2.17 + 5.3);
    float farCloud = 0.5;
    if (fx.y > 0.5) {
        cloud = mix(cloud, noise(q * 4.38 - drift * 0.8), 0.15);
        farCloud = noise((p - aim * 0.012) * 3.8 - drift * 0.38 + 13.7);
    }
    float arc = p.y + 0.28 * p.x + 0.14 * sin(2.9 * p.x + 0.4);
    float offset = arc + 0.25 * (cloud - 0.5);
    float ribbon = exp(-14.0 * offset * offset);
    float mist = ribbon * smoothstep(0.23, 0.84, cloud);
    float fold = arc - 0.14 + 0.065 * sin(4.3 * p.x + t * 0.12) + 0.09 * (farCloud - 0.5);
    float curtain = exp(-abs(fold) * 13.0) * (0.3 + 0.7 * cloud);
    float shimmer = 0.94 + 0.045 * sin(0.32 * t + 2.5 * cloud + p.x * 1.8);
    float strength = 0.30 * mist + 0.065 * farCloud * farCloud + 0.18 * fx.x * curtain;
    vec3 color = mix(vec3(0.13, 0.31, 0.52), accent, smoothstep(0.08, 0.81, cloud));
    color = mix(color, accent.bgr * vec3(0.76, 0.67, 1.0) + vec3(0.0, 0.08, 0.34), fx.x * curtain * 0.65);
    fragColor = vec4(color, strength * shimmer * tint.a);
}
