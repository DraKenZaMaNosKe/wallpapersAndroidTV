#ifdef GL_ES
precision mediump float;
#endif

// Fragment Shader - Fondo Estrellado Procedural para TV
// Optimizado para pantallas grandes

varying vec2 v_TexCoord;

uniform float u_Time;
uniform vec2 u_Resolution;
uniform float u_AspectRatio;
uniform sampler2D u_Texture;

// Funciones de ruido
float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);

    float a = hash(i);
    float b = hash(i + vec2(1.0, 0.0));
    float c = hash(i + vec2(0.0, 1.0));
    float d = hash(i + vec2(1.0, 1.0));

    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

// Estrella con glow suave
float drawStar(vec2 uv, vec2 pos, float size, float brightness, float phase) {
    float dist = length(uv - pos);
    float star = 0.0;

    if (dist < size) {
        star = (1.0 - (dist / size)) * brightness;
    }

    float glowSize = size * 2.5;
    if (dist < glowSize) {
        float glow = (1.0 - (dist / glowSize)) * brightness * 0.3;
        star += glow;
    }

    float twinkle = 0.7 + sin(u_Time * (1.0 + phase) + phase * 6.28) * 0.3;
    star *= twinkle;

    return star;
}

// Destello de partícula
float drawSparkle(vec2 uv, vec2 pos, float size, float brightness) {
    float dist = length(uv - pos);
    float core = max(0.0, 1.0 - (dist / size)) * brightness;

    vec2 delta = uv - pos;
    float crossGlow = 0.0;

    float horizDist = abs(delta.y);
    if (horizDist < size * 0.3) {
        crossGlow += (1.0 - horizDist / (size * 0.3)) * brightness * 0.5;
    }

    float vertDist = abs(delta.x);
    if (vertDist < size * 0.3) {
        crossGlow += (1.0 - vertDist / (size * 0.3)) * brightness * 0.5;
    }

    return core + crossGlow;
}

// Estrella mágica con cambio de color
vec3 drawMagicalStar(vec2 uv, vec2 pos, float time) {
    float dist = length(uv - pos);
    vec3 magicColor = vec3(0.0);

    float colorPhase = time * 0.8;
    vec3 colorRosa = vec3(1.0, 0.0, 0.5);
    vec3 colorPurpura = vec3(0.8, 0.0, 1.0);
    vec3 colorAzul = vec3(0.0, 0.5, 1.0);

    vec3 colorCore;
    float phase = mod(colorPhase, 6.28);

    if (phase < 2.09) {
        float t = phase / 2.09;
        colorCore = mix(colorRosa, colorPurpura, t);
    } else if (phase < 4.18) {
        float t = (phase - 2.09) / 2.09;
        colorCore = mix(colorPurpura, colorAzul, t);
    } else {
        float t = (phase - 4.18) / 2.10;
        colorCore = mix(colorAzul, colorRosa, t);
    }

    float pulse1 = sin(time * 0.8) * 0.5 + 0.5;
    float pulse2 = sin(time * 1.2) * 0.5 + 0.5;
    float breathe = mix(pulse1, pulse2, 0.5);
    breathe = 0.75 + breathe * 0.25;

    float coreSize = 0.012 * breathe;
    if (dist < coreSize) {
        float coreIntensity = 1.0 - (dist / coreSize);
        coreIntensity = pow(coreIntensity, 0.8);
        float coreBrightness = 0.9 + breathe * 0.3;
        magicColor += colorCore * coreIntensity * coreBrightness;
    }

    float haloSize = 0.035 * breathe;
    if (dist < haloSize) {
        float glowIntensity = 1.0 - (dist / haloSize);
        glowIntensity = pow(glowIntensity, 2.5);
        float haloBrightness = 0.3 + breathe * 0.15;
        magicColor += colorCore * glowIntensity * haloBrightness;
    }

    return magicColor;
}

// Núcleo galáctico
vec3 drawGalacticCore(vec2 uv, vec2 pos, float time, float seed) {
    float dist = length(uv - pos);
    vec3 coreColor = vec3(0.0);

    float colorPhase = time * 0.8;
    vec3 color1, color2, color3;

    if (seed < 0.25) {
        color1 = vec3(0.0, 1.0, 0.3);
        color2 = vec3(1.0, 1.0, 0.0);
        color3 = vec3(1.0, 0.5, 0.0);
    } else if (seed < 0.5) {
        color1 = vec3(1.0, 0.0, 0.2);
        color2 = vec3(1.0, 0.6, 0.0);
        color3 = vec3(1.0, 1.0, 0.2);
    } else if (seed < 0.75) {
        color1 = vec3(0.0, 0.3, 1.0);
        color2 = vec3(0.0, 1.0, 1.0);
        color3 = vec3(0.2, 1.0, 0.5);
    } else {
        color1 = vec3(0.3, 1.0, 0.5);
        color2 = vec3(0.0, 1.0, 0.8);
        color3 = vec3(0.2, 0.6, 1.0);
    }

    vec3 galaxyColor;
    float phase = mod(colorPhase + seed * 2.0, 6.28);

    if (phase < 2.09) {
        galaxyColor = mix(color1, color2, phase / 2.09);
    } else if (phase < 4.18) {
        galaxyColor = mix(color2, color3, (phase - 2.09) / 2.09);
    } else {
        galaxyColor = mix(color3, color1, (phase - 4.18) / 2.10);
    }

    float pulseSpeed = 0.6 + seed * 0.5;
    float pulse = sin(time * pulseSpeed + seed * 6.28) * 0.15 + 0.85;

    float coreSize = 0.006;
    if (dist < coreSize) {
        float coreIntensity = (1.0 - dist / coreSize) * pulse;
        coreIntensity = pow(coreIntensity, 0.8);
        coreColor += galaxyColor * coreIntensity * 1.5;
    }

    float haloSize = 0.015;
    if (dist < haloSize) {
        float haloIntensity = (1.0 - dist / haloSize) * pulse;
        haloIntensity = pow(haloIntensity, 1.5);
        coreColor += galaxyColor * haloIntensity * 0.7;
    }

    float glowSize = 0.04;
    if (dist < glowSize) {
        float glowIntensity = (1.0 - dist / glowSize) * pulse;
        glowIntensity = pow(glowIntensity, 2.5);
        coreColor += galaxyColor * glowIntensity * 0.3;
    }

    return coreColor;
}

void main() {
    // Parallax sutil para profundidad
    vec2 parallaxOffset = vec2(
        sin(u_Time * 0.003) * 0.002,
        cos(u_Time * 0.004) * 0.002
    );

    vec2 uv = v_TexCoord + parallaxOffset;
    vec3 color = vec3(0.0);

    // Estrella fugaz 1
    float shootingTime1 = mod(u_Time, 18.0);
    if (shootingTime1 < 2.5) {
        float progress1 = shootingTime1 / 2.5;
        vec2 starPos1 = vec2(progress1 * 1.3 - 0.15, 0.15 + progress1 * 0.7);
        float fade1 = smoothstep(0.0, 0.15, progress1) * smoothstep(1.0, 0.85, progress1);

        vec3 starColor1 = mix(vec3(0.3, 0.8, 1.0), vec3(1.0, 0.9, 0.4), progress1);
        float starCore = drawStar(uv, starPos1, 0.015, 1.0, 0.0) * fade1;
        color += starColor1 * starCore * 1.5;

        for (int i = 1; i < 6; i++) {
            float trailOffset = float(i) * 0.035;
            vec2 trailPos = starPos1 - vec2(trailOffset * 1.5, trailOffset * 0.9);
            float sparkle = drawSparkle(uv, trailPos, 0.012, 0.6) * fade1;
            float particleFade = (1.0 - float(i) * 0.15);
            vec3 trailColor = mix(vec3(0.4, 0.9, 1.0), vec3(0.8, 0.3, 1.0), float(i) / 6.0);
            color += trailColor * sparkle * particleFade;
        }
    }

    // Estrella fugaz 2
    float shootingTime2 = mod(u_Time + 9.0, 15.0);
    if (shootingTime2 < 2.2) {
        float progress2 = shootingTime2 / 2.2;
        vec2 starPos2 = vec2(1.15 - progress2 * 1.3, 0.25 + progress2 * 0.6);
        float fade2 = smoothstep(0.0, 0.12, progress2) * smoothstep(1.0, 0.88, progress2);

        vec3 starColor2 = mix(vec3(0.9, 0.4, 1.0), vec3(0.3, 0.7, 1.0), progress2);
        float starCore2 = drawStar(uv, starPos2, 0.013, 0.95, 0.0) * fade2;
        color += starColor2 * starCore2 * 1.4;
    }

    // Fondo de textura
    vec3 backgroundTexture = texture2D(u_Texture, v_TexCoord).rgb;

    // Estrellas parpadeantes procedurales
    vec3 twinklingStars = vec3(0.0);
    float gridSize = 25.0;
    vec2 gridCoord = v_TexCoord * gridSize;
    vec2 gridCell = floor(gridCoord);

    for (float y = -1.0; y <= 1.0; y += 1.0) {
        for (float x = -1.0; x <= 1.0; x += 1.0) {
            vec2 neighborCell = gridCell + vec2(x, y);
            float cellHash = hash(neighborCell);

            if (cellHash > 0.55) {
                vec2 starPosInCell = vec2(
                    hash(neighborCell + vec2(123.0, 0.0)),
                    hash(neighborCell + vec2(0.0, 456.0))
                );
                vec2 starPos = (neighborCell + starPosInCell) / gridSize;

                float dist = length((v_TexCoord - starPos) * u_Resolution / max(u_Resolution.x, u_Resolution.y));
                float starSize = 0.0012 + hash(neighborCell + vec2(789.0, 0.0)) * 0.0018;

                float starSeed = cellHash;
                float frequency = 0.8 + starSeed * 1.5;
                float twinkle1 = sin(u_Time * frequency + starSeed * 6.28) * 0.5 + 0.5;
                float twinkle2 = sin(u_Time * frequency * 1.3 + starSeed * 3.14) * 0.5 + 0.5;
                float twinkleAmount = mix(twinkle1, twinkle2, 0.4) * 0.6 + noise(neighborCell + u_Time * 0.15) * 0.4;
                twinkleAmount = pow(twinkleAmount, 1.5);
                float brightness = 0.5 + twinkleAmount * 1.0;

                if (dist < starSize * 3.0) {
                    float core = smoothstep(starSize * 1.5, 0.0, dist);
                    float glow = smoothstep(starSize * 3.0, starSize * 0.5, dist);
                    float intensity = core * 1.0 + glow * 0.3;
                    intensity *= brightness;

                    vec3 starColor;
                    if (starSeed < 0.33) {
                        starColor = vec3(0.9, 0.95, 1.0);
                    } else if (starSeed < 0.66) {
                        starColor = vec3(1.0, 1.0, 0.95);
                    } else {
                        starColor = vec3(1.0, 0.95, 0.9);
                    }
                    twinklingStars += starColor * intensity;
                }
            }
        }
    }

    // Núcleos galácticos
    vec3 galacticCores = vec3(0.0);
    galacticCores += drawGalacticCore(v_TexCoord, vec2(0.15, 0.75), u_Time, 0.1);
    galacticCores += drawMagicalStar(v_TexCoord, vec2(0.85, 0.25), u_Time);
    galacticCores += drawGalacticCore(v_TexCoord, vec2(0.5, 0.5), u_Time, 0.5);
    galacticCores += drawGalacticCore(v_TexCoord, vec2(0.25, 0.35), u_Time, 0.7);
    galacticCores += drawGalacticCore(v_TexCoord, vec2(0.75, 0.65), u_Time, 0.3);

    // Combinar todo
    vec3 finalColor = backgroundTexture + twinklingStars + color + galacticCores;

    // Vignette para profundidad
    vec2 centerUv = v_TexCoord - 0.5;
    float distFromCenter = length(centerUv);
    float vignette = 1.0 - smoothstep(0.35, 0.85, distFromCenter);
    vignette = mix(0.88, 1.0, vignette);
    finalColor *= vignette;

    gl_FragColor = vec4(finalColor, 1.0);
}
