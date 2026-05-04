#version 150

uniform sampler2D DiffuseSampler;
uniform float Multiplier;   // ズレ量（強さ）
uniform float Count;    // 分割数（粗さ）
uniform vec2 InSize;

in vec2 texCoord;
out vec4 fragColor;

void main()
{
    vec2 texel = 1.0 / InSize;

    vec3 col = vec3(0.0);
    float total = 0.0;


//    for (int i = 0; i < int(Count); i++) {
//        float angle = 6.28318 * (float(i) / Count);

//        vec2 offset = vec2(cos(angle), sin(angle)) * Multiplier * texel;

//        col += texture(DiffuseSampler, texCoord + offset).rgb;
//        total += 1.0;
//    }

//    col /= total;




vec2 dirs[6] = vec2[](
    vec2(1,0), vec2(-1,0),
    vec2(0.5,0.866), vec2(-0.5,0.866),
    vec2(0.5,-0.866), vec2(-0.5,-0.866)
);

for (int i = 0; i < 6; i++) {
    col += texture(DiffuseSampler, texCoord + dirs[i] * Multiplier * texel).rgb;
}
col /= 6.0;

    fragColor = vec4(col, 1.0);
}