#version 150

uniform sampler2D DiffuseSampler;

uniform float Multiplier;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

void main()
{
    float distance = pow(distance(texCoord.st, vec2(0.5)), 3.0);

    vec4 rValue = texture(DiffuseSampler, texCoord.st + vec2(Multiplier * distance, 0.0));
    vec4 gValue = texture(DiffuseSampler, texCoord.st);
    vec4 bValue = texture(DiffuseSampler, texCoord.st - vec2(Multiplier * distance, 0.0));

    fragColor = vec4(rValue.r, gValue.g, bValue.b, 1.0);
}
