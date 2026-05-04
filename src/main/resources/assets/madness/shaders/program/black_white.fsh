#version 150

uniform sampler2D DiffuseSampler;
uniform float Multiplier; // 0.0〜1.0

in vec2 texCoord;

out vec4 fragColor;

void main()
{
    vec4 color = texture(DiffuseSampler, texCoord);

    float gray = dot(color.rgb, vec3(0.299, 0.587, 0.114));
//    float gray = dot(color.rgb, vec3(0.1, 0.2, 0.05));

    // 元色とモノクロをブレンド
    vec3 result = mix(color.rgb, vec3(gray), Multiplier);

    fragColor = vec4(result, 1.0);
}