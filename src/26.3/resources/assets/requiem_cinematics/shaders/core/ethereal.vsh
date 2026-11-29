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

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    uv = step(vec2(1.5), UV0);
    pointer = UV0 - 2.0 * uv;
    tint = Color;
    scene = vec2(float(UV2.x) * 0.5, float(UV2.y) / 1024.0);
}
