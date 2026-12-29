#version 150

in vec2 uv;
uniform vec2 Canvas;
uniform vec2 Pointer;
uniform float Clock;
uniform float Opacity;
uniform vec3 Accent;
uniform vec2 Effects;
out vec4 fragColor;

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
    vec2 aspect = vec2(Canvas.x / Canvas.y, 1.0);
    vec2 aim = (Pointer - 0.5) * aspect;
    float t = Clock;
    vec2 fx = Effects;
    vec3 accent = Accent;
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
    fragColor = vec4(color, strength * shimmer * Opacity);
}
