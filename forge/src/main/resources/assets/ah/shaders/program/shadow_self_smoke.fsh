#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

const float TAU = 6.28318530718; // 2 * PI for a seamless 1.0-second loop

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(
            mix(hash(i + vec2(0.0, 0.0)), hash(i + vec2(1.0, 0.0)), u.x),
            mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x),
            u.y
    );
}

float fbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 4; i++) {
        value += amplitude * noise(p);
        p *= 2.0;
        amplitude *= 0.5;
    }
    return value;
}

void main() {
    vec4 sceneColor = texture(DiffuseSampler, texCoord);

    //Center UVs and adjust for screen aspect ratio
    vec2 centeredUV = texCoord * 2.0 - 1.0;
    float aspect = OutSize.x / OutSize.y;
    vec2 aspectUV = vec2(centeredUV.x * aspect, centeredUV.y);
    float dist = length(centeredUV);

    //Phase angle
    float loopPhase = Time * TAU;

    //Swirling distortion
    float angle = atan(aspectUV.y, aspectUV.x);
    float swirl = sin(angle * 3.0 + loopPhase - dist * 4.5) * 0.04;

    //Orbital smoke drift
    vec2 drift1 = vec2(cos(loopPhase), sin(loopPhase)) * 0.08;
    vec2 drift2 = vec2(sin(loopPhase), -cos(loopPhase)) * 0.06;

    //Layer two opposing noise octaves for continuous churning smoke
    float n1 = fbm(aspectUV * 3.0 + vec2(swirl) + drift1);
    float n2 = fbm(aspectUV * 4.5 - vec2(swirl * 0.7) + drift2);
    float smokePattern = (n1 + n2) * 0.5;

    //Mid-range Vignette (starts halfway out from the center)
    float vignette = smoothstep(0.50, 1.25, dist);
    vec3 vignetteTint = vec3(0.04, 0.01, 0.08);
    vec3 darkenedScene = mix(sceneColor.rgb, sceneColor.rgb * vignetteTint, vignette * 0.85);


    //Mid-range Border Mask (brings the swirling tendrils slightly closer inward)
    float borderMask = smoothstep(0.50, 1.02, dist + (smokePattern * 0.50 - 0.15));

    //Darker Black & Deep Purple gradient
    vec3 blackSmoke  = vec3(0.005, 0.002, 0.01);
    vec3 purpleSmoke = vec3(0.11, 0.015, 0.22);

    //Keep the purple veins visible in the outer border
    float colorMix = smoothstep(0.35, 0.72, smokePattern) * (1.0 - smoothstep(0.90, 1.48, dist));


    vec3 smokeColor = mix(blackSmoke, purpleSmoke, colorMix);

    //Blend the purple-black smoke over the vignetted game screen
    vec3 finalColor = mix(darkenedScene, smokeColor, clamp(borderMask, 0.0, 1.0));

    fragColor = vec4(finalColor, sceneColor.a);
}
