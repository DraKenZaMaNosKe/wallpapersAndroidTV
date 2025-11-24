// Earth Shield Fragment Shader
precision mediump float;

uniform sampler2D u_Texture;
uniform vec3 u_Color;
uniform float u_Alpha;
uniform float u_Time;
uniform float u_Health;

// Impact system (16 impacts max)
uniform vec3 u_ImpactPos[16];
uniform float u_ImpactIntensity[16];

varying vec2 v_TexCoord;
varying vec3 v_Position;

void main() {
    // Base shield is invisible (alpha = 0)
    vec4 baseColor = vec4(0.0, 0.0, 0.0, 0.0);

    // Calculate impact effects
    float totalImpact = 0.0;
    vec3 impactGlow = vec3(0.0);

    for (int i = 0; i < 16; i++) {
        if (u_ImpactIntensity[i] > 0.01) {
            // Distance from impact point on sphere surface
            float dist = distance(normalize(v_Position), u_ImpactPos[i]);

            // Ripple effect - concentric waves
            float ripple = sin(dist * 30.0 - u_Time * 10.0) * 0.5 + 0.5;
            ripple *= exp(-dist * 5.0);  // Fade with distance

            // Add to total impact
            float impact = u_ImpactIntensity[i] * ripple;
            totalImpact += impact;

            // Red/orange volcanic glow
            impactGlow += vec3(1.0, 0.4, 0.1) * impact;
        }
    }

    // Only show shield where there's impact
    if (totalImpact > 0.01) {
        // Volcanic crack effect
        float alpha = min(totalImpact * 2.0, 0.9);
        gl_FragColor = vec4(impactGlow, alpha);
    } else {
        // Completely invisible when no impacts
        discard;
    }
}
