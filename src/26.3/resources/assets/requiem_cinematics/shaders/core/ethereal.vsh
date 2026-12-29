#version 330
#extension GL_ARB_separate_shader_objects : require

// Match the vanilla GUI shader bindings without shader include callbacks.
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    mat4 TextureMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
};
layout(std140) uniform Projection {
    mat4 ProjMat;
};

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV2;

layout(location = 0) out vec2 uv;
layout(location = 1) flat out vec4 tint;
layout(location = 2) flat out vec2 scene;
layout(location = 3) flat out vec2 pointer;
layout(location = 4) flat out vec2 effects;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    // Each four-unit UV tile carries the same local quad and pointer coordinates.
    vec2 tile = floor(UV0 * 0.25);
    vec2 local = UV0 - 4.0 * tile;
    uv = step(vec2(1.5), local);
    pointer = local - 2.0 * uv;
    effects = vec2(mod(tile.x, 64.0) / 63.0, floor(tile.x / 64.0));
    tint = Color;
    scene = vec2(tile.y * 600.0 + float(UV2.x) / 40.0, float(UV2.y) / 1024.0);
}
